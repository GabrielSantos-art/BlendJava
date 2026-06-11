-- ============================================================
-- Exercício 2: Registro de Pedidos Online
-- Banco de Dados: MySQL / MariaDB
-- ============================================================

CREATE DATABASE IF NOT EXISTS loja_online
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE loja_online;

-- ============================================================
-- TABELA: Clientes
-- Armazena os clientes cadastrados na loja.
-- ============================================================
CREATE TABLE Clientes (
    id       INT          NOT NULL AUTO_INCREMENT,
    nome     VARCHAR(150) NOT NULL,
    email    VARCHAR(200) NOT NULL UNIQUE,
    endereco VARCHAR(300) NOT NULL,
    PRIMARY KEY (id)
);

-- ============================================================
-- TABELA: Produtos
-- Armazena o catálogo de produtos disponíveis.
-- preco usa DECIMAL(10,2) para precisão monetária.
-- ============================================================
CREATE TABLE Produtos (
    id      INT            NOT NULL AUTO_INCREMENT,
    nome    VARCHAR(200)   NOT NULL,
    preco   DECIMAL(10, 2) NOT NULL,
    estoque INT            NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    CHECK (preco   >= 0),   -- Preço não pode ser negativo
    CHECK (estoque >= 0)    -- Estoque não pode ser negativo
);

-- ============================================================
-- TABELA: Pedidos
-- Registra cada pedido realizado por um cliente.
-- status: 'PENDENTE', 'PROCESSANDO', 'ENVIADO', 'ENTREGUE', 'CANCELADO'
-- ============================================================
CREATE TABLE Pedidos (
    id           INT         NOT NULL AUTO_INCREMENT,
    cliente_id   INT         NOT NULL,
    data_pedido  DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    status       VARCHAR(20) NOT NULL DEFAULT 'PENDENTE',
    PRIMARY KEY (id),
    CONSTRAINT fk_pedido_cliente
        FOREIGN KEY (cliente_id) REFERENCES Clientes(id)
            ON DELETE RESTRICT ON UPDATE CASCADE
);

-- ============================================================
-- TABELA: ItensPedido (tabela de junção Muitos-para-Muitos)
-- Um pedido pode ter N produtos; um produto pode estar em N pedidos.
-- preco_unitario registra o preço no momento da compra,
-- independente de alterações futuras no produto.
-- ============================================================
CREATE TABLE ItensPedido (
    pedido_id      INT            NOT NULL,
    produto_id     INT            NOT NULL,
    quantidade     INT            NOT NULL,
    preco_unitario DECIMAL(10, 2) NOT NULL,
    PRIMARY KEY (pedido_id, produto_id),   -- Chave primária composta
    CONSTRAINT fk_item_pedido
        FOREIGN KEY (pedido_id)  REFERENCES Pedidos(id)  ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_item_produto
        FOREIGN KEY (produto_id) REFERENCES Produtos(id) ON DELETE RESTRICT ON UPDATE CASCADE,
    CHECK (quantidade >= 1)
);

-- ============================================================
-- INSERÇÃO DE DADOS: Clientes
-- ============================================================
INSERT INTO Clientes (nome, email, endereco) VALUES
    ('Ana Souza',    'ana.souza@email.com',  'Rua das Flores, 123 - São Paulo/SP'),
    ('Bruno Lima',   'bruno.lima@email.com', 'Av. Paulista, 456  - São Paulo/SP'),
    ('Carla Mendes', 'carla.m@email.com',    'Rua XV de Nov, 789 - Curitiba/PR'),
    ('Diego Costa',  'diego.c@email.com',    'Rua do Porto, 321  - Porto Alegre/RS');

-- ============================================================
-- INSERÇÃO DE DADOS: Produtos
-- ============================================================
INSERT INTO Produtos (nome, preco, estoque) VALUES
    ('Notebook Dell Inspiron', 3599.90, 15),
    ('Mouse sem fio Logitech', 129.90,  80),
    ('Teclado Mecânico HyperX', 349.00, 40),
    ('Monitor 24" LG',          999.00, 20),
    ('Headset Gamer JBL',       299.90, 35);

-- ============================================================
-- INSERÇÃO DE DADOS: Pedidos e Itens
-- ============================================================
-- Pedido 1: Ana compra Notebook + Mouse
INSERT INTO Pedidos (cliente_id, data_pedido, status) VALUES (1, '2024-03-10 09:00:00', 'ENTREGUE');
INSERT INTO ItensPedido (pedido_id, produto_id, quantidade, preco_unitario) VALUES
    (1, 1, 1, 3599.90),
    (1, 2, 2,  129.90);

-- Pedido 2: Bruno compra Monitor + Teclado + Mouse
INSERT INTO Pedidos (cliente_id, data_pedido, status) VALUES (2, '2024-03-12 14:30:00', 'ENVIADO');
INSERT INTO ItensPedido (pedido_id, produto_id, quantidade, preco_unitario) VALUES
    (2, 4, 1,  999.00),
    (2, 3, 1,  349.00),
    (2, 2, 1,  129.90);

-- Pedido 3: Ana compra Headset
INSERT INTO Pedidos (cliente_id, data_pedido, status) VALUES (1, '2024-03-20 11:15:00', 'PROCESSANDO');
INSERT INTO ItensPedido (pedido_id, produto_id, quantidade, preco_unitario) VALUES
    (3, 5, 1, 299.90);

-- Pedido 4: Carla compra Teclado + Headset
INSERT INTO Pedidos (cliente_id, data_pedido, status) VALUES (3, '2024-03-22 16:00:00', 'PENDENTE');
INSERT INTO ItensPedido (pedido_id, produto_id, quantidade, preco_unitario) VALUES
    (4, 3, 1, 349.00),
    (4, 5, 2, 299.90);

-- ============================================================
-- CONSULTA: Todos os pedidos de um cliente específico
-- Exibe pedidos, produtos, quantidades e valor total por pedido.
-- ============================================================
SELECT
    c.nome                                         AS cliente,
    p.id                                           AS pedido_id,
    p.data_pedido,
    p.status,
    pr.nome                                        AS produto,
    ip.quantidade,
    ip.preco_unitario,
    (ip.quantidade * ip.preco_unitario)            AS subtotal
FROM Clientes c
    INNER JOIN Pedidos     p  ON c.id         = p.cliente_id
    INNER JOIN ItensPedido ip ON p.id         = ip.pedido_id
    INNER JOIN Produtos    pr ON ip.produto_id = pr.id
WHERE c.id = 1   -- Filtra pelo cliente com ID 1 (Ana Souza)
ORDER BY p.id, pr.nome;
