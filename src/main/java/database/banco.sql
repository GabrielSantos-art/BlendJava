DROP DATABASE IF EXISTS eventos_db;

CREATE DATABASE eventos_db;
USE eventos_db;

CREATE TABLE participantes(
id INT PRIMARY KEY AUTO_INCREMENT,
nome VARCHAR(150) NOT NULL,
email VARCHAR(150) NOT NULL,
telefone VARCHAR(150) NOT NULL
);

CREATE TABLE inscricoes(
id_eventos INT PRIMARY KEY AUTO_INCREMENT,
data_inscricao TIMESTAMP,
status_pagamento ENUM('PENDENTE', 'EM ANDAMENTO', 'CONCLUIDO'),
id_participante INT,

FOREIGN KEY (id_participante) REFERENCES participantes (id)
);

CREATE TABLE eventos(
id_eventos INT PRIMARY KEY AUTO_INCREMENT,
nome VARCHAR(150) NOT NULL,
data_evento TIMESTAMP,
lugar VARCHAR(150),
descricao VARCHAR(150)
);

INSERT INTO participantes(nome, email, telefone) VALUES ('Italo', 'italo@email', 31982789980);
INSERT INTO eventos(nome, lugar, descricao) VALUES ('Hackaton', 'Belo Horizonte', 'Eventos para jovens que adoram programação');
INSERT INTO inscricoes(status_pagamento, id_participante) VALUES('PENDENTE', 1);