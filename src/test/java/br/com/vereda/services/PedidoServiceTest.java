package br.com.vereda.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

import br.com.vereda.Endereco;
import br.com.vereda.Livro;
import br.com.vereda.Pedido;
import br.com.vereda.Usuario;
import br.com.vereda.dto.ItemPedidoRequestDTO;
import br.com.vereda.dto.PedidoRequestDTO;
import br.com.vereda.dto.PedidoResponseDTO;
import br.com.vereda.repository.EnderecoRepository;
import br.com.vereda.repository.LivroRepository;
import br.com.vereda.repository.PedidoRepository;
import br.com.vereda.repository.UsuarioRepository;

public class PedidoServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private EnderecoRepository enderecoRepository;

    @Mock
    private LivroRepository livroRepository;

    @Mock
    private PedidoRepository pedidoRepository;

    @InjectMocks
    private PedidoService pedidoService;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    @DisplayName("Deve criar pedido com status PENDENTE, calcular o total e baixar o estoque")
    void deveCriarPedidoComSucesso() {

        // Arrange
        PedidoRequestDTO request = new PedidoRequestDTO(
                1L, 1L, List.of(new ItemPedidoRequestDTO(1L, (short) 2)));

        Usuario usuario = new Usuario("João", "joao@email.com", "joao123", "senha123");
        ReflectionTestUtils.setField(usuario, "id", 1L);

        Endereco endereco = new Endereco();
        endereco.setUsuario(usuario);

        // Estoque 5 e pedido de 2: deve sobrar 3. Preço 50 x 2 = 100.
        Livro livro = new Livro();
        livro.setQuantidade_estoque(5);
        livro.setPreco(new BigDecimal("50.00"));

        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(enderecoRepository.findById(1L)).thenReturn(Optional.of(endereco));
        when(livroRepository.findWithLockById(1L)).thenReturn(Optional.of(livro));

        // Act
        PedidoResponseDTO resposta = pedidoService.criarPedido(request);

        // Assert
        assertEquals("PENDENTE", resposta.status());
        assertEquals(new BigDecimal("100.00"), resposta.valor_total());
        assertEquals(1, resposta.itens().size());
        assertEquals(3, livro.getQuantidade_estoque());
        verify(pedidoRepository, times(1)).save(any(Pedido.class));
    }

    @Test
    @DisplayName("Deve lançar 404 se o usuário não existir")
    void deveLancar404QuandoUsuarioNaoExiste() {

        // Arrange
        PedidoRequestDTO request = new PedidoRequestDTO(
                1L, 1L, List.of(new ItemPedidoRequestDTO(1L, (short) 2)));

        when(usuarioRepository.findById(1L)).thenReturn(Optional.empty());

        // Act + Assert
        ResponseStatusException erro = assertThrows(ResponseStatusException.class,
                () -> pedidoService.criarPedido(request));

        assertEquals(404, erro.getStatusCode().value());
        verify(pedidoRepository, never()).save(any(Pedido.class));
    }

    @Test
    @DisplayName("Deve lançar 404 se o endereço não existir")
    void deveLancar404QuandoEnderecoNaoExiste() {

        // Arrange
        PedidoRequestDTO request = new PedidoRequestDTO(
                1L, 1L, List.of(new ItemPedidoRequestDTO(1L, (short) 2)));
        Usuario usuario = new Usuario("João", "joao@email.com", "joao123", "senha123");

        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(enderecoRepository.findById(1L)).thenReturn(Optional.empty());

        // Act + Assert
        ResponseStatusException erro = assertThrows(ResponseStatusException.class,
                () -> pedidoService.criarPedido(request));

        assertEquals(404, erro.getStatusCode().value());
        verify(pedidoRepository, never()).save(any(Pedido.class));
    }

    @Test
    @DisplayName("Deve lançar 400 se o endereço não pertencer ao usuário")
    void deveLancar400QuandoEnderecoNaoPertenceAoUsuario() {

        // Arrange
        PedidoRequestDTO request = new PedidoRequestDTO(
                1L, 1L, List.of(new ItemPedidoRequestDTO(1L, (short) 2)));

        Usuario joao = new Usuario("João", "joao@email.com", "joao123", "senha123");
        ReflectionTestUtils.setField(joao, "id", 1L);

        Usuario maria = new Usuario("Maria", "maria@email.com", "maria123", "senha123");
        ReflectionTestUtils.setField(maria, "id", 2L);

        // O João faz o pedido, mas o endereço é da Maria.
        Endereco enderecoDaMaria = new Endereco();
        enderecoDaMaria.setUsuario(maria);

        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(joao));
        when(enderecoRepository.findById(1L)).thenReturn(Optional.of(enderecoDaMaria));

        // Act + Assert
        ResponseStatusException erro = assertThrows(ResponseStatusException.class,
                () -> pedidoService.criarPedido(request));

        assertEquals(400, erro.getStatusCode().value());
        verify(pedidoRepository, never()).save(any(Pedido.class));
    }

    @Test
    @DisplayName("Deve lançar 404 se o livro não existir")
    void deveLancar404QuandoLivroNaoExistir() {

        // Arrange
        PedidoRequestDTO request = new PedidoRequestDTO(
                1L, 1L, List.of(new ItemPedidoRequestDTO(1L, (short) 2)));

        Usuario usuario = new Usuario("João", "joao@email.com", "joao123", "senha123");
        ReflectionTestUtils.setField(usuario, "id", 1L);

        Endereco endereco = new Endereco();
        endereco.setUsuario(usuario);

        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(enderecoRepository.findById(1L)).thenReturn(Optional.of(endereco));
        when(livroRepository.findWithLockById(1L)).thenReturn(Optional.empty());

        // Act + Assert
        ResponseStatusException erro = assertThrows(ResponseStatusException.class,
                () -> pedidoService.criarPedido(request));

        assertEquals(404, erro.getStatusCode().value());
        verify(pedidoRepository, never()).save(any(Pedido.class));
    }

    @Test
    @DisplayName("Deve lançar 400 se o estoque do livro for insuficiente")
    void deveLancar400QuandoEstoqueInsuficiente() {

        // Arrange
        PedidoRequestDTO request = new PedidoRequestDTO(
                1L, 1L, List.of(new ItemPedidoRequestDTO(1L, (short) 2)));

        Usuario usuario = new Usuario("João", "joao@email.com", "joao123", "senha123");
        ReflectionTestUtils.setField(usuario, "id", 1L);

        Endereco endereco = new Endereco();
        endereco.setUsuario(usuario);

        // Pedido de 2 com estoque 1: o if do estoque dá verdadeiro.
        Livro livro = new Livro();
        livro.setQuantidade_estoque(1);
        livro.setPreco(new BigDecimal("50.00"));

        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(enderecoRepository.findById(1L)).thenReturn(Optional.of(endereco));
        when(livroRepository.findWithLockById(1L)).thenReturn(Optional.of(livro));

        // Act + Assert
        ResponseStatusException erro = assertThrows(ResponseStatusException.class,
                () -> pedidoService.criarPedido(request));

        assertEquals(400, erro.getStatusCode().value());
        assertEquals(1, livro.getQuantidade_estoque());
        verify(pedidoRepository, never()).save(any(Pedido.class));
    }


    @Test
    @DisplayName("Deve criar pedido com sucesso, mesmo com livros repetidos na list de itens")
    void deveCriarPedidoComSucessoMesmoComLivrosRepetidos() {

        // Arrange
        PedidoRequestDTO request = new PedidoRequestDTO(
                1L, 1L, List.of(new ItemPedidoRequestDTO(1L, (short) 2), new ItemPedidoRequestDTO(1L, (short) 3) ));

        Usuario usuario = new Usuario("João", "joao@email.com", "joao123", "senha123");
        ReflectionTestUtils.setField(usuario, "id", 1L);

        Endereco endereco = new Endereco();
        endereco.setUsuario(usuario);

        // Estoque 5 e pedido de 2 + 3 = 5: deve sobrar 0. Preço 50 x 5= 250.
        Livro livro = new Livro();
        livro.setQuantidade_estoque(5);
        livro.setPreco(new BigDecimal("50.00"));

        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(enderecoRepository.findById(1L)).thenReturn(Optional.of(endereco));
        when(livroRepository.findWithLockById(1L)).thenReturn(Optional.of(livro));

        // Act
        PedidoResponseDTO resposta = pedidoService.criarPedido(request);

        // Assert
        assertEquals("PENDENTE", resposta.status());
        assertEquals(new BigDecimal("250.00"), resposta.valor_total());
        assertEquals(1, resposta.itens().size());
        assertEquals((short)5, resposta.itens().get(0).quantidade());
        assertEquals(0, livro.getQuantidade_estoque());
        verify(pedidoRepository, times(1)).save(any(Pedido.class));
    }
}
