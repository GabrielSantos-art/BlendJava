-- ============================================================
-- Exercício 5: Gerenciamento de Cursos e Alunos
-- Banco de Dados: MySQL / MariaDB
-- ============================================================

CREATE DATABASE IF NOT EXISTS plataforma_cursos
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE plataforma_cursos;

-- ============================================================
-- TABELA: Alunos
-- Cada aluno se cadastra na plataforma com nome e e-mail único.
-- ============================================================
CREATE TABLE Alunos (
    id    INT          NOT NULL AUTO_INCREMENT,
    nome  VARCHAR(150) NOT NULL,
    email VARCHAR(200) NOT NULL UNIQUE,
    PRIMARY KEY (id)
);

-- ============================================================
-- TABELA: Cursos
-- Catálogo de cursos disponíveis na plataforma.
-- ============================================================
CREATE TABLE Cursos (
    id        INT          NOT NULL AUTO_INCREMENT,
    titulo    VARCHAR(200) NOT NULL,
    descricao TEXT,
    instrutor VARCHAR(150) NOT NULL,
    PRIMARY KEY (id)
);

-- ============================================================
-- TABELA: Matriculas (Tabela de Junção Alunos <-> Cursos)
-- Resolve o relacionamento Muitos-para-Muitos.
-- Um aluno pode se matricular em vários cursos.
-- Um curso pode ter vários alunos.
-- status: 'ATIVA', 'CONCLUIDA', 'CANCELADA'
-- ============================================================
CREATE TABLE Matriculas (
    aluno_id        INT         NOT NULL,
    curso_id        INT         NOT NULL,
    data_matricula  DATE        NOT NULL DEFAULT (CURRENT_DATE),
    status          VARCHAR(20) NOT NULL DEFAULT 'ATIVA',
    PRIMARY KEY (aluno_id, curso_id),   -- Chave primária composta (um aluno, um curso = única matrícula)
    CONSTRAINT fk_matricula_aluno
        FOREIGN KEY (aluno_id) REFERENCES Alunos(id)
            ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_matricula_curso
        FOREIGN KEY (curso_id) REFERENCES Cursos(id)
            ON DELETE CASCADE ON UPDATE CASCADE
);

-- ============================================================
-- INSERÇÃO DE DADOS: Alunos
-- ============================================================
INSERT INTO Alunos (nome, email) VALUES
    ('Rafael Andrade',  'rafael.a@email.com'),
    ('Juliana Costa',   'juliana.c@email.com'),
    ('Marcos Pereira',  'marcos.p@email.com'),
    ('Fernanda Lima',   'fernanda.l@email.com'),
    ('Thiago Barros',   'thiago.b@email.com');

-- ============================================================
-- INSERÇÃO DE DADOS: Cursos
-- ============================================================
INSERT INTO Cursos (titulo, descricao, instrutor) VALUES
    ('Java do Zero ao Avançado',
     'Aprenda Java desde os fundamentos até programação orientada a objetos e coleções.',
     'Prof. Carlos Mendes'),
    ('Banco de Dados com MySQL',
     'Domine SQL, modelagem relacional, índices e performance.',
     'Profa. Ana Lima'),
    ('Desenvolvimento Web com HTML e CSS',
     'Crie sites modernos e responsivos do zero.',
     'Prof. Bruno Gomes'),
    ('Python para Data Science',
     'Análise de dados, pandas, matplotlib e machine learning introdutório.',
     'Profa. Diana Rocha'),
    ('Git e GitHub na Prática',
     'Controle de versão e colaboração em projetos de software.',
     'Prof. Eduardo Faria');

-- ============================================================
-- INSERÇÃO DE DADOS: Matrículas
-- ============================================================
INSERT INTO Matriculas (aluno_id, curso_id, data_matricula, status) VALUES
    -- Rafael: Java, BD, Git
    (1, 1, '2024-01-10', 'ATIVA'),
    (1, 2, '2024-01-10', 'ATIVA'),
    (1, 5, '2024-02-01', 'CONCLUIDA'),
    -- Juliana: BD, Web, Python
    (2, 2, '2024-01-15', 'ATIVA'),
    (2, 3, '2024-01-15', 'ATIVA'),
    (2, 4, '2024-02-10', 'ATIVA'),
    -- Marcos: Java, Git
    (3, 1, '2024-01-20', 'ATIVA'),
    (3, 5, '2024-01-20', 'CONCLUIDA'),
    -- Fernanda: Python, Web, Java
    (4, 4, '2024-02-01', 'ATIVA'),
    (4, 3, '2024-02-01', 'CANCELADA'),
    (4, 1, '2024-02-15', 'ATIVA'),
    -- Thiago: todos os cursos
    (5, 1, '2024-01-05', 'CONCLUIDA'),
    (5, 2, '2024-01-05', 'CONCLUIDA'),
    (5, 3, '2024-01-05', 'ATIVA'),
    (5, 4, '2024-01-05', 'ATIVA'),
    (5, 5, '2024-01-05', 'CONCLUIDA');

-- ============================================================
-- CONSULTA 1: Todos os cursos em que um aluno está matriculado
-- ============================================================
SELECT
    a.nome              AS aluno,
    c.titulo            AS curso,
    c.instrutor,
    m.data_matricula,
    m.status
FROM Matriculas m
    INNER JOIN Alunos  a ON m.aluno_id = a.id
    INNER JOIN Cursos  c ON m.curso_id = c.id
WHERE a.id = 1   -- Rafael Andrade
ORDER BY m.data_matricula;

-- ============================================================
-- CONSULTA 2: Todos os alunos matriculados em um curso específico
-- ============================================================
SELECT
    c.titulo            AS curso,
    a.nome              AS aluno,
    a.email,
    m.data_matricula,
    m.status
FROM Matriculas m
    INNER JOIN Cursos  c ON m.curso_id = c.id
    INNER JOIN Alunos  a ON m.aluno_id = a.id
WHERE c.id = 1   -- Java do Zero ao Avançado
ORDER BY a.nome;
