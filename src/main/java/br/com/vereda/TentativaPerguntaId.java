package br.com.vereda;

import java.io.Serializable;
import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class TentativaPerguntaId implements Serializable {

   @Column(name = "tentativa_id")
   private Long tentativa_id; 

   @Column(name = "pergunta_id")
   private Long pergunta_id;

   public TentativaPerguntaId(){

   }

   public TentativaPerguntaId(Long tentativa_id, Long pergunta_id) {
      this.tentativa_id = tentativa_id;
      this.pergunta_id = pergunta_id;
   }

   public Long getTentativa_id() {
    return tentativa_id;
   }

   public void setTentativa_id(Long tentativa_id) {
    this.tentativa_id = tentativa_id;
   }

   public Long getPergunta_id() {
    return pergunta_id;
   }

   public void setPergunta_id(Long pergunta_id) {
    this.pergunta_id = pergunta_id;
   }


    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof TentativaPerguntaId tentativaPerguntaId))
            return false;
        return Objects.equals(tentativa_id, tentativaPerguntaId.tentativa_id)
                && Objects.equals(pergunta_id, tentativaPerguntaId.pergunta_id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(tentativa_id, pergunta_id);
    }

   

}
