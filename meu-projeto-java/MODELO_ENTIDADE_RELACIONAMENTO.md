# Sistema de Gerenciamento de Biblioteca

## Modelo Entidade-Relacionamento (MER)

### Entidades Principais:

1. **LIVRO**
   - ID (PK) - Identificador único do livro
   - Título - Título do livro
   - Autor - Autor do livro
   - Editora - Editora do livro
   - Gênero - Gênero literário
   - Ano - Ano de publicação
   - ISBN - Código ISBN único
   - Quantidade_Disponivel - Quantidade de exemplares disponíveis

2. **USUARIO**
   - ID (PK) - Identificador único do usuário
   - Nome - Nome completo do usuário
   - Email - Endereço de email
   - CPF - CPF do usuário
   - Telefone - Número de telefone

3. **FUNCIONARIO**
   - ID (PK) - Identificador único do funcionário
   - Nome - Nome completo do funcionário
   - Cargo - Cargo/função do funcionário
   - Login - Nome de usuário para login
   - Senha - Senha de acesso

4. **EMPRESTIMO**
   - ID (PK) - Identificador único do empréstimo
   - ID_Livro (FK) - Referência ao livro emprestado
   - ID_Usuario (FK) - Referência ao usuário que pegou emprestado
   - ID_Funcionario (FK) - Referência ao funcionário que registrou
   - Data_Emprestimo - Data em que o empréstimo foi realizado
   - Data_Devolucao - Data prevista para devolução
   - Status - Status do empréstimo (PENDENTE, DEVOLVIDO, VENCIDO)

5. **AUDITORIA**
   - ID (PK) - Identificador único da auditoria
   - Tabela - Nome da tabela afetada
   - Operacao - Tipo de operação (INSERT, UPDATE, DELETE)
   - ID_Registro - ID do registro afetado
   - ID_Funcionario (FK) - Funcionário que realizou a operação
   - Data_Hora - Data e hora da operação
   - Detalhes - Informações adicionais sobre a operação

### Relacionamentos:

1. **USUARIO - EMPRESTIMO** (1:N)
   - Um usuário pode ter vários empréstimos
   - Um empréstimo pertence a apenas um usuário

2. **LIVRO - EMPRESTIMO** (1:N)
   - Um livro pode ser emprestado várias vezes
   - Um empréstimo refere-se a apenas um livro

3. **FUNCIONARIO - EMPRESTIMO** (1:N)
   - Um funcionário pode registrar vários empréstimos
   - Um empréstimo é registrado por apenas um funcionário

4. **FUNCIONARIO - AUDITORIA** (1:N)
   - Um funcionário pode realizar várias operações auditadas
   - Uma operação de auditoria é realizada por apenas um funcionário

## Modelo Lógico Relacional

### Tabelas:

```sql
-- Tabela de Livros
CREATE TABLE LIVRO (
    ID INT PRIMARY KEY AUTO_INCREMENT,
    TITULO VARCHAR(255) NOT NULL,
    AUTOR VARCHAR(255) NOT NULL,
    EDITORA VARCHAR(255),
    GENERO VARCHAR(100),
    ANO INT,
    ISBN VARCHAR(20) UNIQUE,
    QUANTIDADE_DISPONIVEL INT DEFAULT 0
);

-- Tabela de Usuários
CREATE TABLE USUARIO (
    ID INT PRIMARY KEY AUTO_INCREMENT,
    NOME VARCHAR(255) NOT NULL,
    EMAIL VARCHAR(255) UNIQUE NOT NULL,
    CPF VARCHAR(14) UNIQUE NOT NULL,
    TELEFONE VARCHAR(20)
);

-- Tabela de Funcionários
CREATE TABLE FUNCIONARIO (
    ID INT PRIMARY KEY AUTO_INCREMENT,
    NOME VARCHAR(255) NOT NULL,
    CARGO VARCHAR(100) NOT NULL,
    LOGIN VARCHAR(50) UNIQUE NOT NULL,
    SENHA VARCHAR(255) NOT NULL
);

-- Tabela de Empréstimos
CREATE TABLE EMPRESTIMO (
    ID INT PRIMARY KEY AUTO_INCREMENT,
    ID_LIVRO INT NOT NULL,
    ID_USUARIO INT NOT NULL,
    ID_FUNCIONARIO INT NOT NULL,
    DATA_EMPRESTIMO DATE NOT NULL,
    DATA_DEVOLUCAO DATE,
    STATUS ENUM('PENDENTE', 'DEVOLVIDO', 'VENCIDO') DEFAULT 'PENDENTE',
    FOREIGN KEY (ID_LIVRO) REFERENCES LIVRO(ID),
    FOREIGN KEY (ID_USUARIO) REFERENCES USUARIO(ID),
    FOREIGN KEY (ID_FUNCIONARIO) REFERENCES FUNCIONARIO(ID)
);

-- Tabela de Auditoria
CREATE TABLE AUDITORIA (
    ID INT PRIMARY KEY AUTO_INCREMENT,
    TABELA VARCHAR(50) NOT NULL,
    OPERACAO VARCHAR(10) NOT NULL,
    ID_REGISTRO INT NOT NULL,
    ID_FUNCIONARIO INT,
    DATA_HORA DATETIME DEFAULT CURRENT_TIMESTAMP,
    DETALHES TEXT,
    FOREIGN KEY (ID_FUNCIONARIO) REFERENCES FUNCIONARIO(ID)
);
```

## Diagrama Entidade-Relacionamento (Texto)

```
┌─────────────┐       ┌─────────────┐
│   USUARIO   │       │  FUNCIONARIO│
├─────────────┤       ├─────────────┤
│ ID (PK)     │       │ ID (PK)     │
│ NOME        │       │ NOME        │
│ EMAIL       │       │ CARGO       │
│ CPF         │       │ LOGIN       │
│ TELEFONE    │       │ SENHA       │
└─────────────┘       └─────────────┘
       │                       │
       │ 1                     │ 1
       │                       │
       ▼                       ▼
┌─────────────┐       ┌─────────────┐
│ EMPRESTIMO  │◄──────┤  AUDITORIA  │
├─────────────┤       ├─────────────┤
│ ID (PK)     │       │ ID (PK)     │
│ ID_LIVRO(FK)│       │ TABELA      │
│ ID_USUARIO(FK│      │ OPERACAO    │
│ ID_FUNCIONARIO(FK)  │ ID_REGISTRO │
│ DATA_EMPRESTIMO     │ ID_FUNCIONARIO(FK)
│ DATA_DEVOLUCAO      │ DATA_HORA   │
│ STATUS              │ DETALHES    │
└─────────────┘       └─────────────┘
       ▲
       │ N
       │
┌─────────────┐
│    LIVRO    │
├─────────────┤
│ ID (PK)     │
│ TITULO      │
│ AUTOR       │
│ EDITORA     │
│ GENERO      │
│ ANO         │
│ ISBN        │
│ QTD_DISPONIVEL│
└─────────────┘
```
