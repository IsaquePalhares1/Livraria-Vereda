package br.com.vereda.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

import br.com.vereda.Livro;
import br.com.vereda.LivroConcluidoId;
import br.com.vereda.Livro_concluido;
import br.com.vereda.Usuario;
import br.com.vereda.dto.LivroConcluidoRequestDTO;
import br.com.vereda.dto.LivroConcluidoResponseDTO;

import br.com.vereda.repository.ItemPedidoRepository;
import br.com.vereda.repository.LivroConcluidoRepository;
import br.com.vereda.repository.LivroRepository;

import br.com.vereda.repository.UsuarioRepository;

public class ConcluirLivroServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private LivroRepository livroRepository;

    @Mock
    private ItemPedidoRepository itemPedidoRepository;

    @Mock
    private LivroConcluidoRepository livroConcluidoRepository;

    @InjectMocks
    private LivroConcluidoService livroConcluidoService;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }


    @Test
    @DisplayName("Deve concluir livro com data atual")
    void deveConcluirLivroComSucesso() {

        // Arrange
        LivroConcluidoRequestDTO request = new LivroConcluidoRequestDTO(1L, 1L);

        Usuario usuario = new Usuario();
        ReflectionTestUtils.setField(usuario, "id", 1L);

        Livro livro = new Livro();
        ReflectionTestUtils.setField(livro, "id", 1L);

        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(livroRepository.findById(1L)).thenReturn(Optional.of(livro));
        when(itemPedidoRepository.existsByPedido_Usuario_IdAndLivro_Id(1L, 1L)).thenReturn(true);
        when(livroConcluidoRepository.existsById(new LivroConcluidoId(usuario.getId(), livro.getId()))).thenReturn(false);

        // Act
        LivroConcluidoResponseDTO resposta = livroConcluidoService.concluirLivro(request);

        // Assert
        assertNotNull(resposta.data_conclusao());
        assertEquals(1L, resposta.livroId()); 
        assertEquals(1L, resposta.usuarioId());
        verify(livroConcluidoRepository, times(1)).save(any(Livro_concluido.class));
    }


    @Test
    @DisplayName("Deve lançar 404 se o usuário não existir")
    void deveLancar404QuandoUsuarioNaoExiste() {


        // Arrange
        LivroConcluidoRequestDTO request = new LivroConcluidoRequestDTO(1L, 1L);

        Usuario usuario = new Usuario();
        ReflectionTestUtils.setField(usuario, "id", 1L);

        Livro livro = new Livro();
        ReflectionTestUtils.setField(livro, "id", 1L);

        when(usuarioRepository.findById(1L)).thenReturn(Optional.empty());

        // Act + Assert
        ResponseStatusException erro = assertThrows(ResponseStatusException.class,
                () -> livroConcluidoService.concluirLivro(request));

        assertEquals(404, erro.getStatusCode().value());
        verify(livroConcluidoRepository, never()).save(any(Livro_concluido.class));
    }


    @Test
    @DisplayName("Deve lançar 404 se o livro não existir")
    void deveLancar404QuandoLivroNaoExistir() {

        // Arrange
        LivroConcluidoRequestDTO request = new LivroConcluidoRequestDTO(1L, 1L);

        Usuario usuario = new Usuario();
        ReflectionTestUtils.setField(usuario, "id", 1L);

        Livro livro = new Livro();
        ReflectionTestUtils.setField(livro, "id", 1L);

        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(livroRepository.findById(1L)).thenReturn(Optional.empty());

        // Act + Assert
        ResponseStatusException erro = assertThrows(ResponseStatusException.class,
                () -> livroConcluidoService.concluirLivro(request));

        assertEquals(404, erro.getStatusCode().value());
        verify(livroConcluidoRepository, never()).save(any(Livro_concluido.class));
    }


    @Test
    @DisplayName("Deve lançar 403 se o usuário não comprou o livro na loja")
    void deveLancar403QuandoUsuarioNaoComprouLivro() {

        // Arrange
        LivroConcluidoRequestDTO request = new LivroConcluidoRequestDTO(1L, 1L);

        Usuario usuario = new Usuario();
        ReflectionTestUtils.setField(usuario, "id", 1L);

        Livro livro = new Livro();
        ReflectionTestUtils.setField(livro, "id", 1L);

        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(livroRepository.findById(1L)).thenReturn(Optional.of(livro));
        when(itemPedidoRepository.existsByPedido_Usuario_IdAndLivro_Id(1L, 1L)).thenReturn(false);
        // Act + Assert
        ResponseStatusException erro = assertThrows(ResponseStatusException.class,
                () -> livroConcluidoService.concluirLivro(request));

        assertEquals(403, erro.getStatusCode().value());
        verify(livroConcluidoRepository, never()).save(any(Livro_concluido.class));
    }


    @Test
    @DisplayName("Deve lançar 409 se o livro já foi marcado como concluído pelo usuário")
    void deveLancar409SeLivroJaFoiMarcadoComoConcluido() {

        // Arrange
        LivroConcluidoRequestDTO request = new LivroConcluidoRequestDTO(1L, 1L);

        Usuario usuario = new Usuario();
        ReflectionTestUtils.setField(usuario, "id", 1L);

        Livro livro = new Livro();
        ReflectionTestUtils.setField(livro, "id", 1L);

        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(livroRepository.findById(1L)).thenReturn(Optional.of(livro));
        when(itemPedidoRepository.existsByPedido_Usuario_IdAndLivro_Id(1L, 1L)).thenReturn(true);
        when(livroConcluidoRepository.existsById(new LivroConcluidoId(usuario.getId(), livro.getId()))).thenReturn(true);

        ResponseStatusException erro = assertThrows(ResponseStatusException.class,
                () -> livroConcluidoService.concluirLivro(request));

        assertEquals(409, erro.getStatusCode().value());
        verify(livroConcluidoRepository, never()).save(any(Livro_concluido.class));
    }

}

    
       
    

