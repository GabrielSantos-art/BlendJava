# Exercício 3 – Gerenciamento de Projetos e Tarefas

## Descrição
Sistema para organizar projetos e as tarefas associadas a cada um.
Permite saber quem está trabalhando em quê e o status de cada atividade.

## Estrutura de Tabelas

```
Usuarios (id PK, nome, email UNIQUE)
    │ 1
    │ N
Tarefas (id PK, projeto_id FK, usuario_id FK, descricao, status, data_vencimento)
    │ N
    │ 1
Projetos (id PK, nome, descricao, data_inicio, data_fim)
```

## Status Possíveis de uma Tarefa
| Status        | Significado                         |
|---------------|-------------------------------------|
| PENDENTE      | Ainda não iniciada                  |
| EM_ANDAMENTO  | Trabalho em curso                   |
| CONCLUIDA     | Finalizada                          |
| BLOQUEADA     | Impedida por alguma dependência     |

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
Edite `DatabaseConnection.java` com seu usuário e senha do MySQL.

### 3. IntelliJ IDEA
**File > Open** → pasta `exercicio3` → Maven baixa as dependências automaticamente.

## Como Executar
Clique em ▶ em `Main.java` ou:
```bash
mvn compile exec:java -Dexec.mainClass="com.projetos.Main"
```

## Como Criar um Novo Projeto
```sql
INSERT INTO Projetos (nome, descricao, data_inicio, data_fim)
VALUES ('Novo Projeto', 'Descrição aqui', '2024-05-01', '2024-12-31');
```

## Como Atribuir uma Tarefa
```sql
-- Primeiro verifique os IDs do projeto e do usuário
SELECT id, nome FROM Projetos;
SELECT id, nome FROM Usuarios;

-- Então insira a tarefa
INSERT INTO Tarefas (projeto_id, usuario_id, descricao, status, data_vencimento)
VALUES (2, 3, 'Implementar tela de cadastro', 'PENDENTE', '2024-06-15');
```

## Consulta Principal
```sql
SELECT p.nome AS projeto, t.descricao, u.nome AS responsavel,
       t.status, t.data_vencimento
FROM Tarefas t
    INNER JOIN Projetos p ON t.projeto_id = p.id
    INNER JOIN Usuarios u ON t.usuario_id = u.id
WHERE p.id = 1
ORDER BY t.data_vencimento;
```

## Decisões de Projeto
- **`ON DELETE CASCADE` em Tarefas**: ao excluir um projeto, todas as suas tarefas
  são removidas automaticamente (faz sentido, pois tarefas sem projeto são inúteis).
- **`ON DELETE RESTRICT` para Usuários**: impede remover um usuário que ainda tem
  tarefas atribuídas, evitando tarefas "órfãs".
- **`data_fim` nullable**: projetos sem prazo definido são representados com `NULL`.
- **CHECK constraint**: garante que `data_fim > data_inicio` quando definida.
