package br.com.vereda;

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
@Table(name = "perguntas")
public class Pergunta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "livro_id", nullable = false)
    private Livro livro;

    @Column(nullable = false, length = 255)
    private String enunciado;

    @Column(nullable = false, length = 100)
    private String alternativa_a;

    @Column(nullable = false, length = 100)
    private String alternativa_b;

    @Column(nullable = false, length = 100)
    private String alternativa_c;

    @Column(nullable = false, length = 100)
    private String alternativa_d;

    @Column(nullable = false)
    private char resposta_correta;

    public Pergunta() {
    }
    
    public Pergunta(Livro livro, String enunciado, String alternativa_a, String alternativa_b, String alternativa_c, String alternativa_d, char resposta_correta) {
        this.livro = livro;
        this.enunciado = enunciado;
        this.alternativa_a = alternativa_a;
        this.alternativa_b = alternativa_b;
        this.alternativa_c = alternativa_c;
        this.alternativa_d = alternativa_d;
        this.resposta_correta = resposta_correta;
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


    public String getEnunciado() {
        return enunciado;
    }


    public void setEnunciado(String enunciado) {
        this.enunciado = enunciado;
    }


    public String getAlternativa_a() {
        return alternativa_a;
    }


    public void setAlternativa_a(String alternativa_a) {
        this.alternativa_a = alternativa_a;
    }


    public String getAlternativa_b() {
        return alternativa_b;
    }


    public void setAlternativa_b(String alternativa_b) {
        this.alternativa_b = alternativa_b;
    }


    public String getAlternativa_c() {
        return alternativa_c;
    }


    public void setAlternativa_c(String alternativa_c) {
        this.alternativa_c = alternativa_c;
    }


    public String getAlternativa_d() {
        return alternativa_d;
    }


    public void setAlternativa_d(String alternativa_d) {
        this.alternativa_d = alternativa_d;
    }


    public char getResposta_correta() {
        return resposta_correta;
    }


    public void setResposta_correta(char resposta_correta) {
        this.resposta_correta = resposta_correta;
    }


    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Pergunta pergunta))
            return false;
        return Objects.equals(id, pergunta.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    

    
    
}
