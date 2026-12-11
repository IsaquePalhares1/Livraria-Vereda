package br.com.vereda;

import java.time.LocalDateTime;
import java.util.Objects;


import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;

@Entity
@Table(name = "livros_concluidos")
public class Livro_concluido {

    @EmbeddedId
    private LivroConcluidoId id = new LivroConcluidoId();
    
    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("usuario_id")
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("livro_id")
    @JoinColumn(name = "livro_id", nullable = false)
    private Livro livro;

    @Column(name = "data_conclusao", nullable = false)
    private LocalDateTime data_conclusao;

    public Livro_concluido(){

    }

    public Livro_concluido(Usuario usuario, Livro livro, LocalDateTime data_conclusao) {
        this.usuario = usuario;
        this.livro = livro;
        this.data_conclusao = data_conclusao;
    }

    public LivroConcluidoId getId() {
        return id;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public Livro getLivro() {
        return livro;
    }

    public void setLivro(Livro livro) {
        this.livro = livro;
    }

    public LocalDateTime getData_conclusao() {
        return data_conclusao;
    }

    public void setData_conclusao(LocalDateTime data_conclusao) {
        this.data_conclusao = data_conclusao;
    }


    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Livro_concluido livro_concluido))
            return false;
        return Objects.equals(id, livro_concluido.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
    

}
