-- ============================================================
-- Exercício 1: Sistema de Gerenciamento de Livros
-- Banco de Dados: MySQL / MariaDB
-- ============================================================

-- Criação do banco de dados
CREATE DATABASE IF NOT EXISTS biblioteca
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE biblioteca;

-- ============================================================
-- TABELA: Autores
-- Armazena informações sobre os autores dos livros.
-- Um autor pode ter vários livros (1:N com Livros).
-- ============================================================
CREATE TABLE Autores (
    id            INT          NOT NULL AUTO_INCREMENT,
    nome          VARCHAR(150) NOT NULL,
    nacionalidade VARCHAR(100) NOT NULL,
    PRIMARY KEY (id)
);

-- ============================================================
-- TABELA: Editoras
-- Armazena informações sobre as editoras.
-- Uma editora pode publicar vários livros (1:N com Livros).
-- ============================================================
CREATE TABLE Editoras (
    id     INT          NOT NULL AUTO_INCREMENT,
    nome   VARCHAR(150) NOT NULL,
    cidade VARCHAR(100) NOT NULL,
    PRIMARY KEY (id)
);

-- ============================================================
-- TABELA: Livros
-- Armazena os livros do acervo.
-- Cada livro pertence a UM autor e a UMA editora (N:1).
-- autor_id  -> FK referenciando Autores(id)
-- editora_id -> FK referenciando Editoras(id)
-- ============================================================
CREATE TABLE Livros (
    id              INT          NOT NULL AUTO_INCREMENT,
    titulo          VARCHAR(255) NOT NULL,
    ano_publicacao  INT          NOT NULL,
    autor_id        INT          NOT NULL,
    editora_id      INT          NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_livro_autor
        FOREIGN KEY (autor_id)   REFERENCES Autores(id)  ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_livro_editora
        FOREIGN KEY (editora_id) REFERENCES Editoras(id) ON DELETE RESTRICT ON UPDATE CASCADE
);

-- ============================================================
-- INSERÇÃO DE DADOS: Autores (mínimo 5)
-- ============================================================
INSERT INTO Autores (nome, nacionalidade) VALUES
    ('Machado de Assis',  'Brasileira'),
    ('Clarice Lispector', 'Brasileira'),
    ('J.R.R. Tolkien',    'Britânica'),
    ('George Orwell',     'Britânica'),
    ('Gabriel García Márquez', 'Colombiana'),
    ('Fiódor Dostoiévski', 'Russa');

-- ============================================================
-- INSERÇÃO DE DADOS: Editoras (mínimo 3)
-- ============================================================
INSERT INTO Editoras (nome, cidade) VALUES
    ('Companhia das Letras', 'São Paulo'),
    ('Record',               'Rio de Janeiro'),
    ('HarperCollins',        'Nova York');

-- ============================================================
-- INSERÇÃO DE DADOS: Livros (mínimo 10)
-- ============================================================
INSERT INTO Livros (titulo, ano_publicacao, autor_id, editora_id) VALUES
    ('Dom Casmurro',                  1899, 1, 2),
    ('Memórias Póstumas de Brás Cubas',1881, 1, 2),
    ('A Hora da Estrela',             1977, 2, 1),
    ('Perto do Coração Selvagem',     1943, 2, 1),
    ('O Senhor dos Anéis',            1954, 3, 3),
    ('O Hobbit',                      1937, 3, 3),
    ('1984',                          1949, 4, 3),
    ('A Revolução dos Bichos',        1945, 4, 2),
    ('Cem Anos de Solidão',           1967, 5, 1),
    ('Crime e Castigo',               1866, 6, 2);

-- ============================================================
-- CONSULTA: Listar todos os livros com autor e editora
-- Usa JOIN para combinar as três tabelas.
-- ============================================================
SELECT
    l.id                AS livro_id,
    l.titulo            AS titulo,
    l.ano_publicacao    AS ano,
    a.nome              AS autor,
    a.nacionalidade     AS nacionalidade_autor,
    e.nome              AS editora,
    e.cidade            AS cidade_editora
FROM Livros l
    INNER JOIN Autores  a ON l.autor_id   = a.id
    INNER JOIN Editoras e ON l.editora_id = e.id
ORDER BY l.ano_publicacao;
