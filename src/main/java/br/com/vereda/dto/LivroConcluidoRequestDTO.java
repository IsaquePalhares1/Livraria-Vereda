package br.com.vereda.dto;

import jakarta.validation.constraints.NotNull;

public record LivroConcluidoRequestDTO(

    @NotNull Long usuarioId,
    @NotNull Long livroId
) {

    

}
