package br.com.vereda;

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
@Table(name = "tentativas_perguntas")
public class Tentativa_pergunta {

    @EmbeddedId
    private TentativaPerguntaId id = new TentativaPerguntaId();
    
    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("tentativa_id")
    @JoinColumn(name = "tentativa_id", nullable = false)
    private TentativaQuiz tentativa;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("pergunta_id")
    @JoinColumn(name = "pergunta_id", nullable = false)
    private Pergunta pergunta;

    @Column(name = "resposta", length = 1)
    private Character resposta;

    public Tentativa_pergunta() {
    }

    public Tentativa_pergunta(TentativaQuiz tentativa, Pergunta pergunta) {
        this.tentativa = tentativa;
        this.pergunta = pergunta;
    }

    public TentativaPerguntaId getId() {
        return id;
    }

    public TentativaQuiz getTentativa() {
        return tentativa;
    }

    public void setTentativa(TentativaQuiz tentativa) {
        this.tentativa = tentativa;
    }

    public Pergunta getPergunta() {
        return pergunta;
    }

    public void setPergunta(Pergunta pergunta) {
        this.pergunta = pergunta;
    }

    public Character getResposta() {
        return resposta;
    }

    public void setResposta(Character resposta) {
        this.resposta = resposta;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Tentativa_pergunta tentativa_pergunta))
            return false;
        return Objects.equals(id, tentativa_pergunta.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    







}
