package br.com.vereda.services;

import java.time.LocalDateTime;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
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
import org.springframework.transaction.annotation.Transactional;

@Service
public class LivroConcluidoService {


    private final LivroConcluidoRepository livroConcluidoRepository;
    private final UsuarioRepository usuarioRepository;
    private final LivroRepository livroRepository;
    private final ItemPedidoRepository itemPedidoRepository;

    LivroConcluidoService(LivroConcluidoRepository livroConcluidoRepository,
                          UsuarioRepository usuarioRepository,
                          LivroRepository livroRepository,
                          ItemPedidoRepository itemPedidoRepository)
                          {
                        
        this.livroConcluidoRepository = livroConcluidoRepository;
        this.usuarioRepository = usuarioRepository;
        this.livroRepository = livroRepository;
        this.itemPedidoRepository = itemPedidoRepository;
    }


    @Transactional
    public LivroConcluidoResponseDTO concluirLivro(LivroConcluidoRequestDTO requestDTO) {

        Usuario usuario = usuarioRepository.findById(requestDTO.usuarioId()).orElseThrow(() 
        -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário não encontrado"));


        Livro livro = livroRepository.findById(requestDTO.livroId()).orElseThrow(() 
        -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Livro não encontrado"));
        

        boolean itemPedidoExists = itemPedidoRepository.existsByPedido_Usuario_IdAndLivro_Id(usuario.getId(), livro.getId());
        if (!itemPedidoExists) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "O livro não foi comprado pelo usuário na loja");
        }

        boolean livroConcluidoExists = livroConcluidoRepository.existsById(new LivroConcluidoId(usuario.getId(), livro.getId()));
        if (livroConcluidoExists) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "O livro já foi marcado como concluído pelo usuário");
        }

        LocalDateTime data_conclusao = LocalDateTime.now();


        Livro_concluido livroConcluido = new Livro_concluido(usuario, livro, data_conclusao);
        

        livroConcluidoRepository.save(livroConcluido);
        return new LivroConcluidoResponseDTO(livroConcluido);


    }
}
