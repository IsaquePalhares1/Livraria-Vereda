package br.com.vereda.controllers;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.List;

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
import br.com.vereda.LivroConcluidoId;
import br.com.vereda.Usuario;
import br.com.vereda.dto.ItemPedidoRequestDTO;
import br.com.vereda.dto.PedidoRequestDTO;
import br.com.vereda.repository.EnderecoRepository;
import br.com.vereda.repository.LivroConcluidoRepository;
import br.com.vereda.repository.LivroRepository;
import br.com.vereda.repository.UsuarioRepository;
import br.com.vereda.services.PedidoService;

@SpringBootTest // Sobe o Spring Boot para testes de integração
@AutoConfigureMockMvc // Configura o MockMvc
@Transactional // Faz rollback ao final para limpar o teste banco de dados
class LivroConcluidoControllerTest {

        @Autowired // Injeta as classes reais para teste
        private MockMvc mockMvc; // Simular rquisições HTTP

        @Autowired
        private UsuarioRepository usuarioRepository;

        @Autowired
        private LivroRepository livroRepository;

        @Autowired
        private LivroConcluidoRepository livroConcluidoRepository;


        //Para coneguir informar que o usuário realizou a compra, precisa de um pedido e de um endereço para criar o pedido
        @Autowired 
        private EnderecoRepository enderecoRepository;

        @Autowired 
        private PedidoService pedidoService;

        @Test // O caminho funciona de ponta a ponta?
        @DisplayName("POST /livros-concluidos deve devolver 201 e concluir o livro")
        void deveConcluirLivro() throws Exception {

                // Arrange: grava dados de verdade no banco
                Usuario usuario = usuarioRepository.save(
                                new Usuario("Teste", "teste.integracao@email.com", "teste_integracao", "senha123"));
                
                Endereco endereco = enderecoRepository.save(
                                new Endereco(usuario, "Rua A", "10", "Centro", "Brasília", "DF", "70000000"));
                
                Livro livro = livroRepository.save(
                                new Livro("Dom Casmurro", "Machado de Assis", "Romance", "Clássico",null, new BigDecimal("50.00"), 5));
 
                // Arrange 2: o usuário COMPRA o livro (senão o service devolve 403)
                pedidoService.criarPedido(new PedidoRequestDTO(usuario.getId(), endereco.getId(),
                List.of(new ItemPedidoRequestDTO(livro.getId(), (short) 1))));

                // cria o JSON da requisição
                // O controller não recebe objeto, só JSON. Depois monta um
                // LivroConcluidoRequestDTO
                // Envia-se um JSON ao invés de um um PedidoRequestDTO porque um erro de
                // digitação seria ignorado, por não haver conversão
                String json = """
                                {
                                  "usuarioId": %d,
                                  "livroId": %d
                                }
                                """.formatted(usuario.getId(), livro.getId()); // Preenche os lugares de %

                // Act + Assert: faz a requisição e confere a resposta
                mockMvc.perform(post("/livros-concluidos") // Método (Post)+ Endereço(/livros-concluidos)
                                .contentType(MediaType.APPLICATION_JSON) // Informa que o corpo da requisição é JSON
                                .content(json)) // Contéudo do JSON é o que foi criado acima
                                .andExpect(status().isCreated()) // Verifica o número do status
                                .andExpect(jsonPath("$.livroId").value(livro.getId()))
                                .andExpect(jsonPath("$.data_conclusao").exists());   // data preenchida (valor exato é imprevisível)

                // campos à esquera é o recebido do JSON de resposta, à direita é o valor
                // esperado

                 // Assert: confere o banco — a chave é o PAR (usuário, livro)
                assertTrue(livroConcluidoRepository.existsById(
                new LivroConcluidoId(usuario.getId(), livro.getId())));
        }

        @Test // O que só a camada HTT faz?
        @DisplayName("POST /livros-concluidos deve devolver 400 (erro de Bad Request) se o JSON não conter livroId")
        void deveRetornar400QuandoLivroIdNaoForEnviado() throws Exception {

                 // Arrange: grava dados de verdade no banco
                Usuario usuario = usuarioRepository.save(
                                new Usuario("Teste", "teste.integracao@email.com", "teste_integracao", "senha123"));
                Livro livro = livroRepository.save(
                                new Livro("Dom Casmurro", "Machado de Assis", "Romance", "Clássico",null, new BigDecimal("50.00"), 5));

                // cria o JSON da requisição
                // O controller não recebe objeto, só JSON. Depois monta um
                // LivroConcluidoRequestDTO
                // Envia-se um JSON ao invés de um um PedidoRequestDTO porque um erro de
                // digitação seria ignorado, por não haver conversão
                String json = """
                                {
                                  "usuarioId": %d
                                }
                                """.formatted(usuario.getId()); // Preenche os lugares de %

                // Act + Assert: faz a requisição e confere a resposta
                mockMvc.perform(post("/livros-concluidos") // Método (Post)+ Endereço(/livros-concluidos)
                                .contentType(MediaType.APPLICATION_JSON) // Informa que o corpo da requisição é JSON
                                .content(json)) // Contéudo do JSON é o que foi criado acima
                                .andExpect(status().isBadRequest()); // Verifica o número do status
                // campos à esquera é o recebido do JSON de resposta, à direita é o valor
                // esperado

                // Assert: confere o banco
                assertFalse(livroConcluidoRepository.existsById(
                new LivroConcluidoId(usuario.getId(), livro.getId())));
               

        }

        @Test // O que só o banco faz?
        @DisplayName("POST /livros-concluidos deve devolver 403 (Acesso Negado) e o banco inalterado quando o usuária nção tiver comprado o livro na loja")
        void deveRetornar403QuandoLivroNaoForComprado() throws Exception {

                
                // Arrange: grava dados de verdade no banco
                Usuario usuario = usuarioRepository.save(
                                new Usuario("Teste", "teste.integracao@email.com", "teste_integracao", "senha123"));
                
                Livro livro = livroRepository.save(
                                new Livro("Dom Casmurro", "Machado de Assis", "Romance", "Clássico",null, new BigDecimal("50.00"), 5));
 
                

                // cria o JSON da requisição
                // O controller não recebe objeto, só JSON. Depois monta um
                // LivroConcluidoRequestDTO
                // Envia-se um JSON ao invés de um um PedidoRequestDTO porque um erro de
                // digitação seria ignorado, por não haver conversão
                String json = """
                                {
                                  "usuarioId": %d,
                                  "livroId": %d
                                }
                                """.formatted(usuario.getId(), livro.getId()); // Preenche os lugares de %

                // Act + Assert: faz a requisição e confere a resposta
                mockMvc.perform(post("/livros-concluidos") // Método (Post)+ Endereço(/livros-concluidos)
                                .contentType(MediaType.APPLICATION_JSON) // Informa que o corpo da requisição é JSON
                                .content(json)) // Contéudo do JSON é o que foi criado acima
                                .andExpect(status().isForbidden()) // Verifica o número do status
                                .andExpect(jsonPath("$.http").value(403))
                                .andExpect(jsonPath("$.mensagem").value("O livro não foi comprado pelo usuário na loja"));   // data preenchida (valor exato é imprevisível)

                // campos à esquera é o recebido do JSON de resposta, à direita é o valor
                // esperado

                 // Assert: confere o banco — a chave é o PAR (usuário, livro)
                assertFalse(livroConcluidoRepository.existsById(
                new LivroConcluidoId(usuario.getId(), livro.getId())));
        }


        @Test // Erro representativo
        @DisplayName("POST /livros-concluidos deve devolver 409 (erro de Conflito) e o banco inalterado quando o livro já tiver sido concluído pelo usuário")
        void deveRetornar409QuandoLivroJaTiverSidoConcluido() throws Exception {

                // Arrange: grava dados de verdade no banco
                Usuario usuario = usuarioRepository.save(
                                new Usuario("Teste", "teste.integracao@email.com", "teste_integracao", "senha123"));
                
                Endereco endereco = enderecoRepository.save(
                                new Endereco(usuario, "Rua A", "10", "Centro", "Brasília", "DF", "70000000"));
                
                Livro livro = livroRepository.save(
                                new Livro("Dom Casmurro", "Machado de Assis", "Romance", "Clássico",null, new BigDecimal("50.00"), 5));
 
                // Arrange 2: o usuário COMPRA o livro (senão o service devolve 403)
                pedidoService.criarPedido(new PedidoRequestDTO(usuario.getId(), endereco.getId(),
                List.of(new ItemPedidoRequestDTO(livro.getId(), (short) 1))));

                // cria o JSON da requisição
                // O controller não recebe objeto, só JSON. Depois monta um
                // LivroConcluidoRequestDTO
                // Envia-se um JSON ao invés de um um PedidoRequestDTO porque um erro de
                // digitação seria ignorado, por não haver conversão
                String json = """
                                {
                                  "usuarioId": %d,
                                  "livroId": %d
                                }
                                """.formatted(usuario.getId(), livro.getId()); // Preenche os lugares de %

                // Act + Assert: faz a requisição e confere a resposta
                mockMvc.perform(post("/livros-concluidos") // Método (Post)+ Endereço(/livros-concluidos)
                                .contentType(MediaType.APPLICATION_JSON) // Informa que o corpo da requisição é JSON
                                .content(json)) // Contéudo do JSON é o que foi criado acima
                                .andExpect(status().isCreated()) // Verifica o número do status
                                .andExpect(jsonPath("$.livroId").value(livro.getId()))
                                .andExpect(jsonPath("$.data_conclusao").exists());
                
                 mockMvc.perform(post("/livros-concluidos") // Método (Post)+ Endereço(/livros-concluidos)
                                .contentType(MediaType.APPLICATION_JSON) // Informa que o corpo da requisição é JSON
                                .content(json)) // Contéudo do JSON é o que foi criado acima
                                .andExpect(status().isConflict()) // Verifica o número do status
                                .andExpect(jsonPath("$.http").value(409))
                                .andExpect(jsonPath("$.mensagem").value("O livro já foi marcado como concluído pelo usuário"));   // data preenchida (valor exato é imprevisível)

                // campos à esquera é o recebido do JSON de resposta, à direita é o valor
                // esperado

                // Assert: confere o banco — a chave é o PAR (usuário, livro)
                assertTrue(livroConcluidoRepository.existsById(
                new LivroConcluidoId(usuario.getId(), livro.getId())));
        }
}
