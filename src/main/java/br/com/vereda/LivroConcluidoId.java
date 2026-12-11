package br.com.vereda;

import java.io.Serializable;
import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;


@Embeddable
public class LivroConcluidoId implements Serializable {

    @Column(name = "usuario_id")
    private Long usuario_id;

    @Column(name = "livro_id")
    private Long livro_id;

    public LivroConcluidoId() {
    }


    public LivroConcluidoId(Long usuario_id, Long livro_id) {
        this.usuario_id = usuario_id;
        this.livro_id = livro_id;
    }

    public Long getUsuario_id() {
        return usuario_id;
    }

    public void setUsuario_id(Long usuario_id) {
        this.usuario_id = usuario_id;
    }

    public Long getLivro_id() {
        return livro_id;
    }

    public void setLivro_id(Long livro_id) {
        this.livro_id = livro_id;
    }

     @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof LivroConcluidoId livroConcluidoId))
            return false;
        return Objects.equals(usuario_id, livroConcluidoId.usuario_id)
                && Objects.equals(livro_id, livroConcluidoId.livro_id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(usuario_id, livro_id);
    }

   


}
