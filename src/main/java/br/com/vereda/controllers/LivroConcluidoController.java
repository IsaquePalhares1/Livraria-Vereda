package br.com.vereda.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.vereda.dto.LivroConcluidoRequestDTO;
import br.com.vereda.dto.LivroConcluidoResponseDTO;
import br.com.vereda.services.LivroConcluidoService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/livros-concluidos")
public class LivroConcluidoController {

    private final LivroConcluidoService livroConcluidoService;

    public LivroConcluidoController(LivroConcluidoService livroConcluidoService) {
        this.livroConcluidoService = livroConcluidoService;
    }


    @PostMapping
    public ResponseEntity<LivroConcluidoResponseDTO> concluir(
            @RequestBody @Valid LivroConcluidoRequestDTO dados) {

        LivroConcluidoResponseDTO livroConcluido = livroConcluidoService.concluirLivro(dados);
        return ResponseEntity.status(201).body(livroConcluido);
    }

}
