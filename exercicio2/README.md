# Exercício 2 – Registro de Pedidos Online

## Descrição
Banco de dados para uma loja virtual que registra **clientes**, **produtos** e **pedidos**.
O destaque é a tabela `ItensPedido`, que implementa o relacionamento **Muitos-para-Muitos**
entre pedidos e produtos: um pedido pode conter múltiplos produtos, e um produto pode
aparecer em múltiplos pedidos.

## Estrutura de Tabelas

```
Clientes (id PK, nome, email UNIQUE, endereco)
    │ 1
    │ N
Pedidos (id PK, cliente_id FK, data_pedido, status)
    │ 1
    │ N
ItensPedido (pedido_id FK + produto_id FK [PK composta], quantidade, preco_unitario)
    │ N
    │ 1
Produtos (id PK, nome, preco, estoque)
```

## Conceito-chave: Tabela de Junção
`ItensPedido` resolve o relacionamento N:N entre `Pedidos` e `Produtos`.
Sua chave primária é **composta**: `(pedido_id, produto_id)`.
O campo `preco_unitario` é armazenado na junção — não no produto —
para preservar o preço histórico da venda, independente de alterações futuras.

## Pré-requisitos

| Ferramenta | Versão mínima |
|------------|--------------|
| Java JDK   | 17           |
| Maven      | 3.8+         |
| MySQL / MariaDB | 8.0+  |

## Como Configurar

### 1. Banco de Dados
```sql
source caminho/para/sql/schema.sql
```

### 2. Credenciais
Edite `src/main/java/com/loja/DatabaseConnection.java`:
```java
private static final String USUARIO = "root";
private static final String SENHA   = "sua_senha";
```

### 3. IntelliJ IDEA
**File > Open** → selecione a pasta `exercicio2` → aguarde o Maven baixar dependências.

## Como Executar
Abra `Main.java` e clique em ▶, ou via terminal:
```bash
mvn compile exec:java -Dexec.mainClass="com.loja.Main"
```

## Como Adicionar um Novo Produto
```sql
INSERT INTO Produtos (nome, preco, estoque)
VALUES ('Webcam HD Logitech', 259.90, 25);
```

## Como Registrar um Novo Pedido
```sql
-- 1. Crie o pedido para o cliente (id=2)
INSERT INTO Pedidos (cliente_id, status) VALUES (2, 'PENDENTE');

-- 2. Adicione os itens (pedido recém criado tem id=5)
INSERT INTO ItensPedido (pedido_id, produto_id, quantidade, preco_unitario)
VALUES (5, 1, 1, 3599.90),
       (5, 2, 1,  129.90);
```

## Consulta Principal
```sql
SELECT c.nome, p.id, p.status, pr.nome, ip.quantidade,
       (ip.quantidade * ip.preco_unitario) AS subtotal
FROM Clientes c
    INNER JOIN Pedidos     p  ON c.id          = p.cliente_id
    INNER JOIN ItensPedido ip ON p.id          = ip.pedido_id
    INNER JOIN Produtos    pr ON ip.produto_id = pr.id
WHERE c.id = 1;
```
