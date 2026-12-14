package br.com.vereda.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.vereda.LivroConcluidoId;
import br.com.vereda.Livro_concluido;

public interface LivroConcluidoRepository extends JpaRepository <Livro_concluido, LivroConcluidoId> {

}
