CREATE TABLE livros_concluidos(

    usuario_id BIGINT NOT NULL,
    livro_id BIGINT NOT NULL,
    PRIMARY KEY(usuario_id, livro_id),
    FOREIGN KEY(usuario_id) REFERENCES usuarios(id) ON DELETE CASCADE,
    FOREIGN KEY(livro_id) REFERENCES livros(id),
    data_conclusao TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP

);

CREATE TABLE perguntas(

    id BIGINT PRIMARY KEY GENERATED ALWAYS AS IDENTITY,
    livro_id BIGINT NOT NULL,
    enunciado VARCHAR(255) NOT NULL,
    alternativa_a VARCHAR(100) NOT NULL,
    alternativa_b VARCHAR(100) NOT NULL,
    alternativa_c VARCHAR(100) NOT NULL,
    alternativa_d VARCHAR(100) NOT NULL,
    resposta_correta CHAR(1) NOT NULL CHECK(resposta_correta IN ('A', 'B', 'C', 'D')),
    FOREIGN KEY(livro_id) REFERENCES livros(id) ON DELETE CASCADE

);

CREATE TABLE tentativas_quiz(

    id BIGINT PRIMARY KEY GENERATED ALWAYS AS IDENTITY,
    livro_id BIGINT NOT NULL,
    usuario_id BIGINT NOT NULL,
    iniciada_em TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    finalizada_em TIMESTAMP,
    acertos SMALLINT DEFAULT 0 CHECK(acertos >= 0 AND acertos <=5),
    aprovada BOOLEAN  DEFAULT NULL,
    FOREIGN KEY(livro_id) REFERENCES livros(id) ON DELETE CASCADE,
    FOREIGN KEY(usuario_id) REFERENCES usuarios(id) ON DELETE CASCADE

);

CREATE TABLE tentativas_perguntas(

    tentativa_id BIGINT NOT NULL,
    pergunta_id BIGINT NOT NULL,
    PRIMARY KEY(tentativa_id, pergunta_id),
    resposta CHAR(1) CHECK(resposta IN ('A', 'B', 'C', 'D')),
    FOREIGN KEY(tentativa_id) REFERENCES tentativas_quiz(id) ON DELETE CASCADE,
    FOREIGN KEY(pergunta_id) REFERENCES perguntas(id) ON DELETE CASCADE

);

CREATE TABLE movimentacoes_carteira(

    id BIGINT PRIMARY KEY GENERATED ALWAYS AS IDENTITY,
    usuario_id BIGINT NOT NULL,
    tipo VARCHAR(20) NOT NULL CHECK(tipo IN ('CREDITO', 'DEBITO', 'ESTORNO')),
    valor NUMERIC(10, 2) NOT NULL CHECK(valor > 0),
    data_movimentacao TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    livro_id BIGINT,
    pedido_id BIGINT,
    UNIQUE(livro_id, usuario_id),
    FOREIGN KEY(usuario_id) REFERENCES usuarios(id) ON DELETE CASCADE,
    FOREIGN KEY(livro_id) REFERENCES livros(id),
    FOREIGN KEY(pedido_id) REFERENCES pedidos(id)
   
);

ALTER TABLE usuarios ADD COLUMN saldo NUMERIC(10, 2) NOT NULL DEFAULT 0 CHECK(saldo >= 0);




