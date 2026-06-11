# Exercício 4 – Sistema de Blog Simples

## Descrição
Banco de dados para um blog pessoal com **posts**, **categorias** e **comentários**.
Posts podem pertencer a múltiplas categorias (N:N via `PostCategorias`),
e leitores podem comentar em qualquer post.

## Estrutura de Tabelas

```
Posts (id PK, titulo, conteudo, data_publicacao)
  │  \
  │   └─── PostCategorias (post_id FK + categoria_id FK [PK composta])
  │                                        │
  │                               Categorias (id PK, nome UNIQUE)
  │
  └──── Comentarios (id PK, post_id FK, autor, conteudo, data_comentario)
```

## Pré-requisitos
| Ferramenta | Versão |
|------------|--------|
| Java JDK   | 17+    |
| Maven      | 3.8+   |
| MySQL      | 8.0+   |

## Como Configurar

### 1. Banco de Dados
```sql
source caminho/para/sql/schema.sql
```

### 2. Credenciais
Edite `DatabaseConnection.java` com usuário e senha do MySQL.

### 3. IntelliJ IDEA
**File > Open** → pasta `exercicio4`.

## Como Executar
Clique em ▶ em `Main.java`.

## Como Adicionar um Novo Post
```sql
-- 1. Insira o post
INSERT INTO Posts (titulo, conteudo)
VALUES ('Título do novo post', 'Conteúdo completo aqui...');

-- 2. Associe a categorias (exemplo: Tecnologia=1, Programação=2)
INSERT INTO PostCategorias (post_id, categoria_id)
VALUES (LAST_INSERT_ID(), 1),
       (LAST_INSERT_ID(), 2);
```

## Consulta Principal – Posts por Categoria com Contagem de Comentários
```sql
SELECT p.titulo, COUNT(c.id) AS total_comentarios
FROM Posts p
    INNER JOIN PostCategorias pc  ON p.id           = pc.post_id
    INNER JOIN Categorias     cat ON pc.categoria_id = cat.id
    LEFT  JOIN Comentarios    c   ON p.id            = c.post_id
WHERE cat.nome = 'Banco de Dados'
GROUP BY p.id, p.titulo, p.data_publicacao
ORDER BY p.data_publicacao DESC;
```

## Por que LEFT JOIN nos Comentários?
`LEFT JOIN` (em vez de `INNER JOIN`) garante que posts **sem nenhum comentário**
também apareçam na consulta, com `total_comentarios = 0`.
Com `INNER JOIN`, posts sem comentários seriam omitidos.

## Decisões de Projeto
- **`ON DELETE CASCADE` em Comentarios e PostCategorias**: excluir um post remove
  automaticamente seus comentários e associações de categoria.
- **`nome UNIQUE` em Categorias**: evita categorias duplicadas.
- **`COUNT(c.id)` com LEFT JOIN**: conta apenas IDs não nulos, retornando 0 para posts sem comentários.
