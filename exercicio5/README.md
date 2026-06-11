# Exercício 5 – Gerenciamento de Cursos e Alunos

## Descrição
Plataforma educacional para gerenciar **alunos**, **cursos** e **matrículas**.
A tabela `Matriculas` é o coração do sistema: resolve o relacionamento
**Muitos-para-Muitos** entre alunos e cursos, mantendo também o histórico
de data de matrícula e status.

## Estrutura de Tabelas

```
Alunos (id PK, nome, email UNIQUE)
    │ N
    │
Matriculas (aluno_id FK + curso_id FK [PK composta], data_matricula, status)
    │
    │ N
Cursos (id PK, titulo, descricao, instrutor)
```

## Integridade Referencial
- A chave primária composta `(aluno_id, curso_id)` em `Matriculas` garante
  que **um aluno não pode se matricular duas vezes no mesmo curso**.
- `ON DELETE CASCADE` em ambas as FKs: excluir um aluno ou curso apaga
  automaticamente suas matrículas.
- `email UNIQUE` em `Alunos` evita registros duplicados.

## Status de Matrícula
| Status    | Significado                    |
|-----------|-------------------------------|
| ATIVA     | Cursando atualmente           |
| CONCLUIDA | Aluno finalizou o curso       |
| CANCELADA | Matrícula cancelada           |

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
**File > Open** → pasta `exercicio5`.

## Como Executar
Clique em ▶ em `Main.java`.

## Como Matricular um Aluno em um Curso
```sql
-- Verifique IDs disponíveis:
SELECT id, nome FROM Alunos;
SELECT id, titulo FROM Cursos;

-- Matricule:
INSERT INTO Matriculas (aluno_id, curso_id, data_matricula, status)
VALUES (3, 4, CURRENT_DATE, 'ATIVA');
```

## Consultas Principais

### Cursos de um aluno
```sql
SELECT c.titulo, c.instrutor, m.data_matricula, m.status
FROM Matriculas m
    INNER JOIN Alunos a ON m.aluno_id = a.id
    INNER JOIN Cursos c ON m.curso_id = c.id
WHERE a.id = 1;
```

### Alunos de um curso
```sql
SELECT a.nome, a.email, m.data_matricula, m.status
FROM Matriculas m
    INNER JOIN Cursos  c ON m.curso_id = c.id
    INNER JOIN Alunos  a ON m.aluno_id = a.id
WHERE c.id = 1
ORDER BY a.nome;
```
