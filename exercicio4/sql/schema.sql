-- ============================================================
-- Exercício 4: Sistema de Blog Simples
-- Banco de Dados: MySQL / MariaDB
-- ============================================================

CREATE DATABASE IF NOT EXISTS blog
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE blog;

-- ============================================================
-- TABELA: Posts
-- Armazena os artigos do blog.
-- conteudo usa TEXT para suportar textos longos.
-- ============================================================
CREATE TABLE Posts (
    id               INT          NOT NULL AUTO_INCREMENT,
    titulo           VARCHAR(300) NOT NULL,
    conteudo         TEXT         NOT NULL,
    data_publicacao  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id)
);

-- ============================================================
-- TABELA: Categorias
-- Tags para classificar os posts.
-- ============================================================
CREATE TABLE Categorias (
    id   INT          NOT NULL AUTO_INCREMENT,
    nome VARCHAR(100) NOT NULL UNIQUE,
    PRIMARY KEY (id)
);

-- ============================================================
-- TABELA: Comentarios
-- Leitores podem comentar em posts.
-- autor armazena o nome do comentarista (visitante, sem login).
-- ============================================================
CREATE TABLE Comentarios (
    id               INT      NOT NULL AUTO_INCREMENT,
    post_id          INT      NOT NULL,
    autor            VARCHAR(150) NOT NULL,
    conteudo         TEXT     NOT NULL,
    data_comentario  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_comentario_post
        FOREIGN KEY (post_id) REFERENCES Posts(id)
            ON DELETE CASCADE ON UPDATE CASCADE   -- Deleta comentários ao excluir o post
);

-- ============================================================
-- TABELA: PostCategorias (Muitos-para-Muitos: Post <-> Categoria)
-- Um post pode ter várias categorias; uma categoria pode ter vários posts.
-- Chave primária composta (post_id, categoria_id) evita duplicatas.
-- ============================================================
CREATE TABLE PostCategorias (
    post_id      INT NOT NULL,
    categoria_id INT NOT NULL,
    PRIMARY KEY (post_id, categoria_id),
    CONSTRAINT fk_pc_post
        FOREIGN KEY (post_id)      REFERENCES Posts(id)      ON DELETE CASCADE,
    CONSTRAINT fk_pc_categoria
        FOREIGN KEY (categoria_id) REFERENCES Categorias(id) ON DELETE CASCADE
);

-- ============================================================
-- INSERÇÃO DE DADOS: Categorias
-- ============================================================
INSERT INTO Categorias (nome) VALUES
    ('Tecnologia'),
    ('Programação'),
    ('Banco de Dados'),
    ('Carreira'),
    ('Inteligência Artificial');

-- ============================================================
-- INSERÇÃO DE DADOS: Posts
-- ============================================================
INSERT INTO Posts (titulo, conteudo, data_publicacao) VALUES
    ('O que é SQL e por que aprender?',
     'SQL (Structured Query Language) é a linguagem padrão para bancos de dados relacionais. Neste post exploramos suas origens e importância no mercado.',
     '2024-01-10 09:00:00'),
    ('Java e JDBC: conectando ao banco de dados',
     'Aprenda como usar JDBC para conectar aplicações Java a bancos de dados MySQL, incluindo boas práticas de segurança.',
     '2024-01-20 10:30:00'),
    ('Dicas para entrevistas de emprego em TI',
     'Confira as principais dicas para se sair bem em entrevistas técnicas e comportamentais na área de tecnologia.',
     '2024-02-05 14:00:00'),
    ('Introdução a Inteligência Artificial',
     'Uma visão geral sobre IA, machine learning e como essas tecnologias estão transformando o mercado de trabalho.',
     '2024-02-20 11:00:00'),
    ('Normalização de Banco de Dados: 1FN, 2FN e 3FN',
     'Entenda os fundamentos da normalização e como aplicar as três primeiras formas normais para evitar anomalias.',
     '2024-03-01 08:00:00');

-- ============================================================
-- INSERÇÃO DE DADOS: PostCategorias (associações N:N)
-- ============================================================
INSERT INTO PostCategorias (post_id, categoria_id) VALUES
    (1, 1), (1, 3),        -- Post 1: Tecnologia + Banco de Dados
    (2, 1), (2, 2), (2, 3),-- Post 2: Tecnologia + Programação + Banco de Dados
    (3, 1), (3, 4),        -- Post 3: Tecnologia + Carreira
    (4, 1), (4, 5),        -- Post 4: Tecnologia + IA
    (5, 3);                -- Post 5: Banco de Dados

-- ============================================================
-- INSERÇÃO DE DADOS: Comentários
-- ============================================================
INSERT INTO Comentarios (post_id, autor, conteudo, data_comentario) VALUES
    (1, 'João',    'Excelente introdução! Muito didático.',        '2024-01-11 10:00:00'),
    (1, 'Maria',   'Poderia falar mais sobre NoSQL também.',       '2024-01-12 14:30:00'),
    (2, 'Pedro',   'Me ajudou muito a entender o PreparedStatement.','2024-01-21 09:00:00'),
    (2, 'Ana',     'Tem como fazer um post sobre JPA/Hibernate?',  '2024-01-22 16:00:00'),
    (2, 'Lucas',   'Conteúdo ótimo, obrigado!',                   '2024-01-23 11:00:00'),
    (3, 'Carla',   'Essas dicas são ouro! Passei em 3 entrevistas.','2024-02-06 08:00:00'),
    (4, 'Felipe',  'IA é o futuro! Post muito completo.',          '2024-02-21 10:00:00'),
    (5, 'Beatriz', 'Finalmente entendi 2FN! Obrigada!',            '2024-03-02 09:00:00');

-- ============================================================
-- CONSULTA: Posts de uma categoria específica + contagem de comentários
-- Usa LEFT JOIN para incluir posts sem comentários (count = 0)
-- ============================================================
SELECT
    p.id                      AS post_id,
    p.titulo                  AS titulo,
    p.data_publicacao         AS publicado_em,
    COUNT(c.id)               AS total_comentarios
FROM Posts p
    INNER JOIN PostCategorias pc ON p.id = pc.post_id
    INNER JOIN Categorias     cat ON pc.categoria_id = cat.id
    LEFT  JOIN Comentarios    c   ON p.id = c.post_id   -- LEFT JOIN: inclui posts sem comentários
WHERE cat.nome = 'Banco de Dados'
GROUP BY p.id, p.titulo, p.data_publicacao
ORDER BY p.data_publicacao DESC;
