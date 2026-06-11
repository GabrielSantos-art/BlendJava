-- ============================================================
-- Exercício 3: Gerenciamento de Projetos e Tarefas
-- Banco de Dados: MySQL / MariaDB
-- ============================================================

CREATE DATABASE IF NOT EXISTS gerenciamento_projetos
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE gerenciamento_projetos;

-- ============================================================
-- TABELA: Usuarios
-- Membros da equipe que podem ser responsáveis por tarefas.
-- ============================================================
CREATE TABLE Usuarios (
    id    INT          NOT NULL AUTO_INCREMENT,
    nome  VARCHAR(150) NOT NULL,
    email VARCHAR(200) NOT NULL UNIQUE,
    PRIMARY KEY (id)
);

-- ============================================================
-- TABELA: Projetos
-- Cada projeto tem um período definido (data_inicio e data_fim).
-- data_fim pode ser NULL se o prazo ainda não foi definido.
-- ============================================================
CREATE TABLE Projetos (
    id          INT          NOT NULL AUTO_INCREMENT,
    nome        VARCHAR(200) NOT NULL,
    descricao   TEXT,
    data_inicio DATE         NOT NULL,
    data_fim    DATE,                       -- NULL = prazo não definido
    PRIMARY KEY (id),
    CHECK (data_fim IS NULL OR data_fim > data_inicio)
);

-- ============================================================
-- TABELA: Tarefas
-- Cada tarefa pertence a um projeto e é atribuída a um usuário.
-- status: 'PENDENTE', 'EM_ANDAMENTO', 'CONCLUIDA', 'BLOQUEADA'
-- ============================================================
CREATE TABLE Tarefas (
    id              INT          NOT NULL AUTO_INCREMENT,
    projeto_id      INT          NOT NULL,
    usuario_id      INT          NOT NULL,
    descricao       VARCHAR(500) NOT NULL,
    status          VARCHAR(20)  NOT NULL DEFAULT 'PENDENTE',
    data_vencimento DATE         NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_tarefa_projeto
        FOREIGN KEY (projeto_id) REFERENCES Projetos(id)
            ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_tarefa_usuario
        FOREIGN KEY (usuario_id) REFERENCES Usuarios(id)
            ON DELETE RESTRICT ON UPDATE CASCADE
);

-- ============================================================
-- INSERÇÃO DE DADOS: Usuários
-- ============================================================
INSERT INTO Usuarios (nome, email) VALUES
    ('Alice Ferreira',  'alice@empresa.com'),
    ('Bruno Santos',    'bruno@empresa.com'),
    ('Carlos Oliveira', 'carlos@empresa.com'),
    ('Diana Moreira',   'diana@empresa.com');

-- ============================================================
-- INSERÇÃO DE DADOS: Projetos
-- ============================================================
INSERT INTO Projetos (nome, descricao, data_inicio, data_fim) VALUES
    ('Redesign do Site',
     'Atualização completa da interface do site corporativo.',
     '2024-01-15', '2024-06-30'),
    ('App Mobile v2.0',
     'Segunda versão do aplicativo móvel com novas funcionalidades.',
     '2024-02-01', '2024-09-30'),
    ('Migração de Dados',
     'Migração do banco legado para a nova infraestrutura.',
     '2024-03-01', NULL);

-- ============================================================
-- INSERÇÃO DE DADOS: Tarefas
-- ============================================================
INSERT INTO Tarefas (projeto_id, usuario_id, descricao, status, data_vencimento) VALUES
    -- Tarefas do Projeto 1 (Redesign do Site)
    (1, 1, 'Criar wireframes da homepage',       'CONCLUIDA',    '2024-02-01'),
    (1, 2, 'Implementar novo layout em HTML/CSS', 'EM_ANDAMENTO', '2024-04-30'),
    (1, 3, 'Testes de usabilidade',               'PENDENTE',     '2024-05-30'),
    (1, 4, 'Revisar SEO e acessibilidade',        'PENDENTE',     '2024-06-15'),
    -- Tarefas do Projeto 2 (App Mobile)
    (2, 1, 'Definir arquitetura do app',          'CONCLUIDA',    '2024-02-15'),
    (2, 2, 'Desenvolver tela de login',           'EM_ANDAMENTO', '2024-03-31'),
    (2, 3, 'Integrar API de pagamentos',          'BLOQUEADA',    '2024-05-15'),
    -- Tarefas do Projeto 3 (Migração)
    (3, 4, 'Mapear tabelas do banco legado',      'CONCLUIDA',    '2024-03-20'),
    (3, 1, 'Escrever scripts de migração ETL',    'EM_ANDAMENTO', '2024-04-30'),
    (3, 2, 'Validar integridade pós-migração',    'PENDENTE',     '2024-05-31');

-- ============================================================
-- CONSULTA: Tarefas de um projeto específico com usuário e status
-- ============================================================
SELECT
    p.nome                      AS projeto,
    t.id                        AS tarefa_id,
    t.descricao                 AS tarefa,
    u.nome                      AS responsavel,
    u.email                     AS email_responsavel,
    t.status,
    t.data_vencimento
FROM Tarefas t
    INNER JOIN Projetos  p ON t.projeto_id = p.id
    INNER JOIN Usuarios  u ON t.usuario_id = u.id
WHERE p.id = 1   -- Filtra pelo projeto 'Redesign do Site'
ORDER BY t.data_vencimento;
