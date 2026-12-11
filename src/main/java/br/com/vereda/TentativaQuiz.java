package br.com.vereda;

import java.time.LocalDateTime;
import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "tentativas_quiz")
public class TentativaQuiz {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "livro_id", nullable = false)
    private Livro livro;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Column(name = "iniciada_em", nullable = false)
    private LocalDateTime inicio;

    @Column(name = "finalizada_em")
    private LocalDateTime fim;

    @Column(name = "acertos")
    private Short acertos;
    
    @Column(name = "aprovada")
    private Boolean is_aprovado;

    public TentativaQuiz() {
    }

    public TentativaQuiz(Livro livro, Usuario usuario, LocalDateTime inicio) {
        this.livro = livro;
        this.usuario = usuario;
        this.inicio = inicio;
    }



    public Long getId() {
        return id;
    }



    public Livro getLivro() {
        return livro;
    }



    public void setLivro(Livro livro) {
        this.livro = livro;
    }



    public Usuario getUsuario() {
        return usuario;
    }



    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }



    public LocalDateTime getInicio() {
        return inicio;
    }



    public void setInicio(LocalDateTime inicio) {
        this.inicio = inicio;
    }



    public LocalDateTime getFim() {
        return fim;
    }



    public void setFim(LocalDateTime fim) {
        this.fim = fim;
    }



    public Short getAcertos() {
        return acertos;
    }



    public void setAcertos(Short acertos) {
        this.acertos = acertos;
    }



    public Boolean isIs_aprovado() {
        return is_aprovado;
    }



    public void setIs_aprovado(Boolean is_aprovado) {
        this.is_aprovado = is_aprovado;
    }


      @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof TentativaQuiz tentativaQuiz))
            return false;
        return Objects.equals(id, tentativaQuiz.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }


}
    


    


