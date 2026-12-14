package br.com.vereda.controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import br.com.vereda.Endereco;
import br.com.vereda.Livro;
import br.com.vereda.Usuario;
import br.com.vereda.repository.EnderecoRepository;
import br.com.vereda.repository.LivroRepository;
import br.com.vereda.repository.UsuarioRepository;

@SpringBootTest // Sobe o Spring Boot para testes de integração
@AutoConfigureMockMvc // Configura o MockMvc
@Transactional // Faz rollback ao final para limpar o teste banco de dados
class PedidoControllerTest {

        @Autowired // Injeta as classes reais para teste
        private MockMvc mockMvc; // Simular rquisições HTTP

        @Autowired
        private UsuarioRepository usuarioRepository;

        @Autowired
        private EnderecoRepository enderecoRepository;

        @Autowired
        private LivroRepository livroRepository;

        @Test // O caminho funciona de ponta a ponta?
        @DisplayName("POST /pedidos deve devolver 201 e baixar o estoque no banco")
        void deveCriarPedido() throws Exception {

                // Arrange: grava dados de verdade no banco
                Usuario usuario = usuarioRepository.save(
                                new Usuario("Teste", "teste.integracao@email.com", "teste_integracao", "senha123"));
                Endereco endereco = enderecoRepository.save(
                                new Endereco(usuario, "Rua A", "10", "Centro", "Brasília", "DF", "70000000"));
                Livro livro = livroRepository.save(
                                new Livro("Dom Casmurro", "Machado de Assis", "Romance", "Clássico",
                                                null, new BigDecimal("50.00"), 5));

                // cria o JSON da requisição
                // O controller não recebe objeto, só JSON. Depois monta um PedidoRequestDTO
                // Envia-se um JSON ao invés de um um PedidoRequestDTO porque um erro de
                // digitação seria ignorado, por não haver conversão
                String json = """
                                {
                                  "usuarioId": %d,
                                  "enderecoId": %d,
                                  "itens": [ { "livroId": %d, "quantidade": 2 } ]
                                }
                                """.formatted(usuario.getId(), endereco.getId(), livro.getId()); // Preenche os lugares
                                                                                                 // de %

                // Act + Assert: faz a requisição e confere a resposta
                mockMvc.perform(post("/pedidos") // Método (Post)+ Endereço(/pedidos)
                                .contentType(MediaType.APPLICATION_JSON) // Informa que o corpo da requisição é JSON
                                .content(json)) // Contéudo do JSON é o que foi criado acima
                                .andExpect(status().isCreated()) // Verifica o número do status
                                .andExpect(jsonPath("$.status").value("PENDENTE")) // Verifica o texto do status($ é
                                                                                   // todo o JSON de resposta)
                                .andExpect(jsonPath("$.valor_total").value(100.0)); // Verifica o valor total do pedido
                // campos à esquera é o recebido do JSON de resposta, à direita é o valor
                // esperado

                // Assert: confere o banco
                Livro livroNoBanco = livroRepository.findById(livro.getId()).orElseThrow();
                assertEquals(3, livroNoBanco.getQuantidade_estoque());
        }

        @Test // O que só a camada HTT faz?
        @DisplayName("POST /pedidos deve devolver 400 (erro de Bad Request) e o banco inalterado quando uma lista vazia for enviada")
        void deveRetornar400QuandoListaVaziaForEnviada() throws Exception {

                // Arrange: grava dados de verdade no banco
                Usuario usuario = usuarioRepository.save(
                                new Usuario("Teste", "teste.integracao@email.com", "teste_integracao", "senha123"));
                Endereco endereco = enderecoRepository.save(
                                new Endereco(usuario, "Rua A", "10", "Centro", "Brasília", "DF", "70000000"));
                Livro livro = livroRepository.save(
                                new Livro("Dom Casmurro", "Machado de Assis", "Romance", "Clássico",
                                                null, new BigDecimal("50.00"), 5));

                // cria o JSON da requisição
                // O controller não recebe objeto, só JSON. Depois monta um PedidoRequestDTO
                // Envia-se um JSON ao invés de um um PedidoRequestDTO porque um erro de
                // digitação seria ignorado, por não haver conversão
                String json = """
                                {
                                  "usuarioId": %d,
                                  "enderecoId": %d,
                                  "itens": []
                                }
                                """.formatted(usuario.getId(), endereco.getId()); // Preenche os lugares de %

                // Act + Assert: faz a requisição e confere a resposta
                mockMvc.perform(post("/pedidos") // Método (Post)+ Endereço(/pedidos)
                                .contentType(MediaType.APPLICATION_JSON) // Informa que o corpo da requisição é JSON
                                .content(json)) // Contéudo do JSON é o que foi criado acima
                                .andExpect(status().isBadRequest()); // Verifica o número do status
                // campos à esquera é o recebido do JSON de resposta, à direita é o valor
                // esperado

                // Assert: confere o banco
                Livro livroNoBanco = livroRepository.findById(livro.getId()).orElseThrow();
                assertEquals(5, livroNoBanco.getQuantidade_estoque());
        }

        @Test // O que só o banco faz?
        @DisplayName("POST /pedidos deve devolver 400 (erro de Bad Request) e o banco inalterado quando estoque for insuficiente")
        void deveRetornar400QuandoEstoqueForInsuficiente() throws Exception {

                // Arrange: grava dados de verdade no banco
                Usuario usuario = usuarioRepository.save(
                                new Usuario("Teste", "teste.integracao@email.com", "teste_integracao", "senha123"));
                Endereco endereco = enderecoRepository.save(
                                new Endereco(usuario, "Rua A", "10", "Centro", "Brasília", "DF", "70000000"));
                Livro livro = livroRepository.save(
                                new Livro("Dom Casmurro", "Machado de Assis", "Romance", "Clássico",
                                                null, new BigDecimal("50.00"), 5));

                // cria o JSON da requisição
                // O controller não recebe objeto, só JSON. Depois monta um PedidoRequestDTO
                // Envia-se um JSON ao invés de um um PedidoRequestDTO porque um erro de
                // digitação seria ignorado, por não haver conversão
                String json = """
                                {
                                  "usuarioId": %d,
                                  "enderecoId": %d,
                                  "itens": [{ "livroId": %d, "quantidade": 10 }]
                                }
                                """.formatted(usuario.getId(), endereco.getId(), livro.getId()); // Preenche os lugares
                                                                                                 // de %

                // Act + Assert: faz a requisição e confere a resposta
                mockMvc.perform(post("/pedidos") // Método (Post)+ Endereço(/pedidos)
                                .contentType(MediaType.APPLICATION_JSON) // Informa que o corpo da requisição é JSON
                                .content(json)) // Contéudo do JSON é o que foi criado acima
                                .andExpect(status().isBadRequest()); // Verifica o número do status
                // campos à esquera é o recebido do JSON de resposta, à direita é o valor
                // esperado

                // Assert: confere o banco
                Livro livroNoBanco = livroRepository.findById(livro.getId()).orElseThrow();
                assertEquals(5, livroNoBanco.getQuantidade_estoque());
        }

        @Test // Erro representativo
        @DisplayName("POST /pedidos deve devolver 404 (erro de Not Found) e o banco inalterado quando o Id do livro não existir")
        void deveRetornar404QuandoOIdDoLivroNaoExistir() throws Exception {

                // Arrange: grava dados de verdade no banco
                Usuario usuario = usuarioRepository.save(
                                new Usuario("Teste", "teste.integracao@email.com", "teste_integracao", "senha123"));
                Endereco endereco = enderecoRepository.save(
                                new Endereco(usuario, "Rua A", "10", "Centro", "Brasília", "DF", "70000000"));

                // cria o JSON da requisição
                // O controller não recebe objeto, só JSON. Depois monta um PedidoRequestDTO
                // Envia-se um JSON ao invés de um um PedidoRequestDTO porque um erro de
                // digitação seria ignorado, por não haver conversão
                String json = """
                                {
                                  "usuarioId": %d,
                                  "enderecoId": %d,
                                  "itens": [{ "livroId": -2, "quantidade": 1 }]
                                }
                                """.formatted(usuario.getId(), endereco.getId()); // Preenche os lugares de %

                // Act + Assert: faz a requisição e confere a resposta
                mockMvc.perform(post("/pedidos") // Método (Post)+ Endereço(/pedidos)
                                .contentType(MediaType.APPLICATION_JSON) // Informa que o corpo da requisição é JSON
                                .content(json)) // Contéudo do JSON é o que foi criado acima
                                .andExpect(jsonPath("$.http").value(404)) // Verifica o numero do status no texto do
                                                                          // JSON
                                .andExpect(status().isNotFound()) // Verifica o número do status
                                .andExpect(jsonPath("$.mensagem").value("Livro não encontrado")); // Verifica o texto do
                                                                                                  // status($ é todo o
                                                                                                  // JSON de resposta)
                // campos à esquera é o recebido do JSON de resposta, à direita é o valor
                // esperado
        }
}
