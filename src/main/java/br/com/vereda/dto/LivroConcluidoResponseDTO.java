package br.com.vereda.dto;

import java.time.LocalDateTime;

import br.com.vereda.Livro_concluido;

public record LivroConcluidoResponseDTO(

    Long usuarioId,
    Long livroId,
    LocalDateTime data_conclusao

) {

    public LivroConcluidoResponseDTO(Livro_concluido livroConcluido) {
        this(
            livroConcluido.getUsuario().getId(),
            livroConcluido.getLivro().getId(), 
            livroConcluido.getData_conclusao());
    }



}
