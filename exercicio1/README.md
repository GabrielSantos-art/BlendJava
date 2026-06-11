# Exercício 1 – Sistema de Gerenciamento de Livros

## Descrição
Banco de dados relacional para catalogar o acervo de uma pequena biblioteca.
O sistema registra **livros**, seus **autores** e as **editoras** responsáveis pela publicação,
com relacionamentos 1:N entre autores/editoras e livros.

## Estrutura de Tabelas

```
Autores (id PK, nome, nacionalidade)
    │ 1
    │ N
Livros (id PK, titulo, ano_publicacao, autor_id FK, editora_id FK)
    │ N
    │ 1
Editoras (id PK, nome, cidade)
```

## Pré-requisitos

| Ferramenta | Versão mínima |
|------------|--------------|
| Java JDK   | 17           |
| Maven      | 3.8+         |
| MySQL / MariaDB | 8.0+  |
| IntelliJ IDEA | Qualquer edição |

## Como Configurar o Ambiente

### 1. Banco de Dados
```sql
-- No MySQL Workbench ou terminal MySQL:
source caminho/para/sql/schema.sql
```
Ou execute cada bloco do arquivo `sql/schema.sql` manualmente.

### 2. Credenciais
Edite o arquivo `src/main/java/com/biblioteca/DatabaseConnection.java`
e altere as constantes:
```java
private static final String USUARIO = "root";       // seu usuário MySQL
private static final String SENHA   = "sua_senha";  // sua senha MySQL
```

### 3. Importar no IntelliJ IDEA
1. Abra o IntelliJ → **File > Open** → selecione a pasta `exercicio1`.
2. O IntelliJ detecta o `pom.xml` automaticamente e baixa as dependências.
3. Aguarde o download do driver MySQL (mysql-connector-j).

## Como Executar

### Via IntelliJ
- Abra `Main.java` e clique no botão ▶ ao lado do método `main`.

### Via Terminal (Maven)
```bash
mvn compile
mvn exec:java -Dexec.mainClass="com.biblioteca.Main"
```

## O que o Programa Faz
1. Conecta ao banco `biblioteca` via JDBC.
2. Lista **todos os livros** do acervo com autor e editora (JOIN triplo).
3. Busca livros de um autor específico usando `PreparedStatement`.

## Consulta Principal (SQL)
```sql
SELECT
    l.titulo, l.ano_publicacao,
    a.nome AS autor, a.nacionalidade,
    e.nome AS editora, e.cidade
FROM Livros l
    INNER JOIN Autores  a ON l.autor_id   = a.id
    INNER JOIN Editoras e ON l.editora_id = e.id
ORDER BY l.ano_publicacao;
```

## Como Adicionar um Novo Livro
```sql
-- 1. Verifique o ID do autor e da editora:
SELECT id, nome FROM Autores;
SELECT id, nome FROM Editoras;

-- 2. Insira o livro:
INSERT INTO Livros (titulo, ano_publicacao, autor_id, editora_id)
VALUES ('Novo Título', 2024, 1, 2);
```

## Decisões de Projeto
- **Chaves estrangeiras com `ON DELETE RESTRICT`**: impede a remoção de um autor
  ou editora enquanto existirem livros associados, protegendo a integridade referencial.
- **`PreparedStatement`**: toda consulta parametrizada usa `?` para evitar SQL Injection.
- **Singleton de conexão**: a classe `DatabaseConnection` mantém uma única conexão ativa,
  evitando o overhead de múltiplas conexões em operações sequenciais.
