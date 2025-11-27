-- Active: 1761601596637@@127.0.0.1@3306@blioteca
-- Sistema de Gerenciamento de Biblioteca
-- Scripts SQL completos para criação do banco de dados 'biblioteca'
--DROP DATABASE IF EXISTS blioteca;

-- =====================================================
-- 1. CRIAÇÃO DO BANCO DE DADOS
-- =====================================================

--CREATE DATABASE IF NOT EXISTS blioteca;
USE blioteca;

-- =====================================================
-- 2. CRIAÇÃO DAS TABELAS
-- =====================================================

-- Tabela de Livros
CREATE TABLE IF NOT EXISTS LIVRO (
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
CREATE TABLE IF NOT EXISTS USUARIO (
    ID INT PRIMARY KEY AUTO_INCREMENT,
    NOME VARCHAR(255) NOT NULL,
    EMAIL VARCHAR(255) UNIQUE NOT NULL,
    CPF VARCHAR(14) UNIQUE NOT NULL,
    TELEFONE VARCHAR(20),
    SENHA_HASH VARCHAR(255) NOT NULL
);

ALTER TABLE USUARIO
    ADD COLUMN IF NOT EXISTS SENHA_HASH VARCHAR(255) NOT NULL DEFAULT MD5('biblioteca123');

-- Tabela de Funcionários
CREATE TABLE IF NOT EXISTS FUNCIONARIO (
    ID INT PRIMARY KEY AUTO_INCREMENT,
    NOME VARCHAR(255) NOT NULL,
    CARGO VARCHAR(100) NOT NULL,
    LOGIN VARCHAR(50) UNIQUE NOT NULL,
    SENHA VARCHAR(255) NOT NULL
);

-- Tabela de Empréstimos
CREATE TABLE IF NOT EXISTS EMPRESTIMO (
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

-- Tabela de Compras
CREATE TABLE IF NOT EXISTS COMPRA (
    ID INT PRIMARY KEY AUTO_INCREMENT,
    ID_USUARIO INT NOT NULL,
    ID_LIVRO INT NOT NULL,
    DATA_COMPRA DATE NOT NULL,
    VALOR DECIMAL(10,2) NOT NULL,
    STATUS ENUM('CONCLUIDA', 'CANCELADA') DEFAULT 'CONCLUIDA',
    FOREIGN KEY (ID_USUARIO) REFERENCES USUARIO(ID),
    FOREIGN KEY (ID_LIVRO) REFERENCES LIVRO(ID)
);

-- Tabela de Auditoria
CREATE TABLE IF NOT EXISTS AUDITORIA (
    ID INT PRIMARY KEY AUTO_INCREMENT,
    TABELA VARCHAR(50) NOT NULL,
    OPERACAO VARCHAR(10) NOT NULL,
    ID_REGISTRO INT NOT NULL,
    ID_FUNCIONARIO INT,
    DATA_HORA DATETIME DEFAULT CURRENT_TIMESTAMP,
    DETALHES TEXT,
    FOREIGN KEY (ID_FUNCIONARIO) REFERENCES FUNCIONARIO(ID)
);

-- =====================================================
-- 3. INSERÇÃO DE DADOS DE EXEMPLO
-- =====================================================

-- Funcionários (devem ser inseridos primeiro)
INSERT INTO FUNCIONARIO (NOME, CARGO, LOGIN, SENHA) VALUES
('João Silva', 'Bibliotecário Chefe', 'joao.admin', MD5('admin123')),
('Maria Santos', 'Bibliotecária', 'maria.bib', MD5('bib123')),
('Carlos Oliveira', 'Atendente', 'carlos.at', MD5('at123'));

-- Livros
INSERT INTO LIVRO (TITULO, AUTOR, EDITORA, GENERO, ANO, ISBN, QUANTIDADE_DISPONIVEL) VALUES
('Dom Casmurro', 'Machado de Assis', 'Editora Globo', 'Romance', 1899, '978-85-250-0500-0', 5),
('1984', 'George Orwell', 'Companhia das Letras', 'Distopia', 1949, '978-85-359-0277-4', 3),
('O Senhor dos Anéis', 'J.R.R. Tolkien', 'Martins Fontes', 'Fantasia', 1954, '978-85-336-0155-6', 2),
('Harry Potter e a Pedra Filosofal', 'J.K. Rowling', 'Rocco', 'Fantasia', 1997, '978-85-325-0010-0', 4),
('A Revolução dos Bichos', 'George Orwell', 'Companhia das Letras', 'Sátira', 1945, '978-85-359-0225-5', 3),
('Cem Anos de Solidão', 'Gabriel García Márquez', 'Record', 'Realismo Mágico', 1967, '978-85-01-00001-0', 2),
('O Pequeno Príncipe', 'Antoine de Saint-Exupéry', 'Agir', 'Infantil', 1943, '978-85-220-0001-0', 6),
('Orgulho e Preconceito', 'Jane Austen', 'Penguin Classics', 'Romance', 1813, '978-0-14-143951-8', 3),
('Crime e Castigo', 'Fiódor Dostoiévski', '34', 'Romance', 1866, '978-85-7326-254-0', 2),
('A Metamorfose', 'Franz Kafka', 'Companhia das Letras', 'Ficção', 1915, '978-85-359-0262-0', 4);

-- Usuários
INSERT INTO USUARIO (NOME, EMAIL, CPF, TELEFONE, SENHA_HASH) VALUES
('Ana Paula Rodrigues', 'ana.rodrigues@email.com', '123.456.789-00', '(11) 99999-0001', MD5('usuario123')),
('Bruno Costa Silva', 'bruno.costa@email.com', '234.567.890-11', '(11) 99999-0002', MD5('usuario123')),
('Carla Mendes', 'carla.mendes@email.com', '345.678.901-22', '(11) 99999-0003', MD5('usuario123')),
('Diego Fernandes', 'diego.fernandes@email.com', '456.789.012-33', '(11) 99999-0004', MD5('usuario123')),
('Elena Santos', 'elena.santos@email.com', '567.890.123-44', '(11) 99999-0005', MD5('usuario123')),
('Fernando Oliveira', 'fernando.oliveira@email.com', '678.901.234-55', '(11) 99999-0006', MD5('usuario123')),
('Gabriela Lima', 'gabriela.lima@email.com', '789.012.345-66', '(11) 99999-0007', MD5('usuario123')),
('Henrique Alves', 'henrique.alves@email.com', '890.123.456-77', '(11) 99999-0008', MD5('usuario123')),
('Isabela Pereira', 'isabela.pereira@email.com', '901.234.567-88', '(11) 99999-0009', MD5('usuario123')),
('João Carlos', 'joao.carlos@email.com', '012.345.678-99', '(11) 99999-0010', MD5('usuario123'));

-- Empréstimos
INSERT INTO EMPRESTIMO (ID_LIVRO, ID_USUARIO, ID_FUNCIONARIO, DATA_EMPRESTIMO, DATA_DEVOLUCAO, STATUS) VALUES
(1, 1, 1, '2024-11-01', '2024-11-15', 'DEVOLVIDO'),
(2, 2, 1, '2024-11-02', '2024-11-16', 'PENDENTE'),
(3, 3, 2, '2024-11-03', '2024-11-17', 'VENCIDO'),
(4, 4, 2, '2024-11-04', '2024-11-18', 'PENDENTE'),
(5, 5, 1, '2024-11-05', '2024-11-19', 'DEVOLVIDO'),
(6, 6, 2, '2024-11-06', '2024-11-20', 'PENDENTE'),
(7, 7, 1, '2024-11-07', '2024-11-21', 'PENDENTE'),
(8, 8, 2, '2024-11-08', '2024-11-22', 'DEVOLVIDO'),
(9, 9, 1, '2024-10-15', '2024-10-29', 'VENCIDO'),
(10, 10, 2, '2024-11-09', '2024-11-23', 'PENDENTE');

-- Compras
INSERT INTO COMPRA (ID_USUARIO, ID_LIVRO, DATA_COMPRA, VALOR, STATUS) VALUES
(1, 2, '2024-09-15', 49.90, 'CONCLUIDA'),
(2, 5, '2024-09-20', 39.50, 'CONCLUIDA'),
(3, 7, '2024-10-01', 59.90, 'CONCLUIDA'),
(4, 1, '2024-10-05', 44.90, 'CONCLUIDA'),
(5, 8, '2024-10-12', 54.90, 'CONCLUIDA');

-- =====================================================
-- 4. VIEWS
-- =====================================================

-- View: Livros disponíveis para empréstimo
CREATE OR REPLACE VIEW LIVROS_DISPONIVEIS AS
SELECT

    TITULO,
    AUTOR,
    EDITORA,
    GENERO,
    ANO,
    ISBN,
    QUANTIDADE_DISPONIVEL
FROM LIVRO
WHERE QUANTIDADE_DISPONIVEL > 0
ORDER BY TITULO;

-- View: Histórico de empréstimos por usuário
CREATE OR REPLACE VIEW HISTORICO_EMPRESTIMOS_USUARIO AS
SELECT
    E.ID AS ID_EMPRESTIMO,
    L.TITULO AS TITULO_LIVRO,
    L.AUTOR AS AUTOR_LIVRO,
    U.NOME AS NOME_USUARIO,
    U.EMAIL AS EMAIL_USUARIO,
    F.NOME AS FUNCIONARIO_REGISTROU,
    E.DATA_EMPRESTIMO,
    E.DATA_DEVOLUCAO,
    E.STATUS
FROM EMPRESTIMO E
JOIN LIVRO L ON E.ID_LIVRO = L.ID
JOIN USUARIO U ON E.ID_USUARIO = U.ID
JOIN FUNCIONARIO F ON E.ID_FUNCIONARIO = F.ID
ORDER BY U.NOME, E.DATA_EMPRESTIMO DESC;

-- View: Empréstimos vencidos
CREATE OR REPLACE VIEW EMPRESTIMOS_VENCIDOS AS
SELECT
    E.ID AS ID_EMPRESTIMO,
    L.TITULO AS TITULO_LIVRO,
    L.AUTOR AS AUTOR_LIVRO,
    U.NOME AS NOME_USUARIO,
    U.EMAIL AS EMAIL_USUARIO,
    U.TELEFONE,
    E.DATA_EMPRESTIMO,
    E.DATA_DEVOLUCAO,
    DATEDIFF(CURDATE(), E.DATA_DEVOLUCAO) AS DIAS_ATRASO,
    E.STATUS
FROM EMPRESTIMO E
JOIN LIVRO L ON E.ID_LIVRO = L.ID
JOIN USUARIO U ON E.ID_USUARIO = U.ID
WHERE E.STATUS = 'PENDENTE'
AND E.DATA_DEVOLUCAO < CURDATE()
ORDER BY E.DATA_DEVOLUCAO;

-- =====================================================
-- 5. STORED PROCEDURES
-- =====================================================

-- Procedure: Registrar Empréstimo
DELIMITER //
CREATE PROCEDURE RegistrarEmprestimo(
    IN p_id_livro INT,
    IN p_id_usuario INT,
    IN p_id_funcionario INT
)
BEGIN
    DECLARE v_qtd_disponivel INT;
    DECLARE v_data_devolucao DATE;

    -- Verificar se o livro está disponível
    SELECT QUANTIDADE_DISPONIVEL INTO v_qtd_disponivel
    FROM LIVRO
    WHERE ID = p_id_livro;

    IF v_qtd_disponivel > 0 THEN
        -- Calcular data de devolução (14 dias)
        SET v_data_devolucao = DATE_ADD(CURDATE(), INTERVAL 14 DAY);

        -- Inserir empréstimo
        INSERT INTO EMPRESTIMO (ID_LIVRO, ID_USUARIO, ID_FUNCIONARIO, DATA_EMPRESTIMO, DATA_DEVOLUCAO, STATUS)
        VALUES (p_id_livro, p_id_usuario, p_id_funcionario, CURDATE(), v_data_devolucao, 'PENDENTE');

        -- Atualizar quantidade disponível
        UPDATE LIVRO
        SET QUANTIDADE_DISPONIVEL = QUANTIDADE_DISPONIVEL - 1
        WHERE ID = p_id_livro;

        SELECT 'Empréstimo registrado com sucesso!' AS MENSAGEM;
    ELSE
        SELECT 'Livro não disponível para empréstimo!' AS MENSAGEM;
    END IF;
END //
DELIMITER ;

-- Procedure: Registrar Devolução
DELIMITER //
CREATE PROCEDURE RegistrarDevolucao(
    IN p_id_livro INT,
    IN p_id_usuario INT,
    IN p_id_funcionario INT
)
BEGIN
    DECLARE v_id_emprestimo INT;
    DECLARE v_status_atual VARCHAR(20);

    -- Encontrar empréstimo pendente
    SELECT ID, STATUS INTO v_id_emprestimo, v_status_atual
    FROM EMPRESTIMO
    WHERE ID_LIVRO = p_id_livro
    AND ID_USUARIO = p_id_usuario
    AND STATUS = 'PENDENTE'
    ORDER BY DATA_EMPRESTIMO DESC
    LIMIT 1;

    IF v_id_emprestimo IS NOT NULL THEN
        -- Atualizar empréstimo para devolvido
        UPDATE EMPRESTIMO
        SET STATUS = 'DEVOLVIDO',
            DATA_DEVOLUCAO = CURDATE()
        WHERE ID = v_id_emprestimo;

        -- Atualizar quantidade disponível
        UPDATE LIVRO
        SET QUANTIDADE_DISPONIVEL = QUANTIDADE_DISPONIVEL + 1
        WHERE ID = p_id_livro;

        SELECT 'Devolução registrada com sucesso!' AS MENSAGEM;
    ELSE
        SELECT 'Empréstimo pendente não encontrado!' AS MENSAGEM;
    END IF;
END //
DELIMITER ;

-- =====================================================
-- 6. TRIGGERS PARA AUDITORIA
-- =====================================================

-- Trigger para auditoria de empréstimos (INSERT)
DELIMITER //
CREATE TRIGGER trg_emprestimo_insert_auditoria
AFTER INSERT ON EMPRESTIMO
FOR EACH ROW
BEGIN
    INSERT INTO AUDITORIA (TABELA, OPERACAO, ID_REGISTRO, ID_FUNCIONARIO, DETALHES)
    VALUES (
        'EMPRESTIMO',
        'INSERT',
        NEW.ID,
        NEW.ID_FUNCIONARIO,
        CONCAT('Empréstimo registrado: Livro ID ', NEW.ID_LIVRO, ' para Usuário ID ', NEW.ID_USUARIO)
    );
END //
DELIMITER ;

-- Trigger para auditoria de empréstimos (UPDATE)
DELIMITER //
CREATE TRIGGER trg_emprestimo_update_auditoria
AFTER UPDATE ON EMPRESTIMO
FOR EACH ROW
BEGIN
    INSERT INTO AUDITORIA (TABELA, OPERACAO, ID_REGISTRO, ID_FUNCIONARIO, DETALHES)
    VALUES (
        'EMPRESTIMO',
        'UPDATE',
        NEW.ID,
        NULL, -- Pode ser adicionado posteriormente se necessário
        CONCAT('Empréstimo atualizado: Status mudou de ', OLD.STATUS, ' para ', NEW.STATUS)
    );
END //
DELIMITER ;

-- Trigger para auditoria de empréstimos (DELETE)
DELIMITER //
CREATE TRIGGER trg_emprestimo_delete_auditoria
AFTER DELETE ON EMPRESTIMO
FOR EACH ROW
BEGIN
    INSERT INTO AUDITORIA (TABELA, OPERACAO, ID_REGISTRO, ID_FUNCIONARIO, DETALHES)
    VALUES (
        'EMPRESTIMO',
        'DELETE',
        OLD.ID,
        NULL, -- Pode ser adicionado posteriormente se necessário
        CONCAT('Empréstimo removido: Livro ID ', OLD.ID_LIVRO, ' de Usuário ID ', OLD.ID_USUARIO)
    );
END //
DELIMITER ;

-- Trigger para auditoria de livros (INSERT)
DELIMITER //
CREATE TRIGGER trg_livro_insert_auditoria
AFTER INSERT ON LIVRO
FOR EACH ROW
BEGIN
    INSERT INTO AUDITORIA (TABELA, OPERACAO, ID_REGISTRO, ID_FUNCIONARIO, DETALHES)
    VALUES (
        'LIVRO',
        'INSERT',
        NEW.ID,
        NULL,
        CONCAT('Livro cadastrado: ', NEW.TITULO, ' - ', NEW.AUTOR)
    );
END //
DELIMITER ;

-- Trigger para auditoria de livros (UPDATE)
DELIMITER //
CREATE TRIGGER trg_livro_update_auditoria
AFTER UPDATE ON LIVRO
FOR EACH ROW
BEGIN
    INSERT INTO AUDITORIA (TABELA, OPERACAO, ID_REGISTRO, ID_FUNCIONARIO, DETALHES)
    VALUES (
        'LIVRO',
        'UPDATE',
        NEW.ID,
        NULL,
        CONCAT('Livro atualizado: ', NEW.TITULO, ' - Quantidade mudou de ', OLD.QUANTIDADE_DISPONIVEL, ' para ', NEW.QUANTIDADE_DISPONIVEL)
    );
END //
DELIMITER ;

-- Trigger para auditoria de usuários (INSERT)
DELIMITER //
CREATE TRIGGER trg_usuario_insert_auditoria
AFTER INSERT ON USUARIO
FOR EACH ROW
BEGIN
    INSERT INTO AUDITORIA (TABELA, OPERACAO, ID_REGISTRO, ID_FUNCIONARIO, DETALHES)
    VALUES (
        'USUARIO',
        'INSERT',
        NEW.ID,
        NULL,
        CONCAT('Usuário cadastrado: ', NEW.NOME, ' - ', NEW.EMAIL)
    );
END //
DELIMITER ;
SELECT 'Banco de dados criado com sucesso!' AS STATUS;

-- =====================================================
-- 7. CONSULTAS CRUD DE EXEMPLO
-- =====================================================

-- LIVROS
-- Inserir livro
-- INSERT INTO LIVRO (TITULO, AUTOR, EDITORA, GENERO, ANO, ISBN, QUANTIDADE_DISPONIVEL)
-- VALUES ('Novo Livro', 'Autor Exemplo', 'Editora X', 'Ficção', 2024, '978-85-123-4567-8', 1);

-- Atualizar livro
-- UPDATE LIVRO SET QUANTIDADE_DISPONIVEL = 2 WHERE ID = 1;

-- Excluir livro
-- DELETE FROM LIVRO WHERE ID = 1;

-- Consultar livros
-- SELECT * FROM LIVRO WHERE GENERO = 'Fantasia';

-- USUÁRIOS
-- Inserir usuário
-- INSERT INTO USUARIO (NOME, EMAIL, CPF, TELEFONE)
-- VALUES ('Novo Usuário', 'novo@email.com', '111.222.333-44', '(11) 99999-9999');

-- Atualizar usuário
-- UPDATE USUARIO SET TELEFONE = '(11) 88888-8888' WHERE ID = 1;

-- Excluir usuário
-- DELETE FROM USUARIO WHERE ID = 1;

-- Consultar usuários
-- SELECT * FROM USUARIO WHERE NOME LIKE '%Silva%';

-- FUNCIONÁRIOS
-- Inserir funcionário
-- INSERT INTO FUNCIONARIO (NOME, CARGO, LOGIN, SENHA)
-- VALUES ('Novo Funcionário', 'Auxiliar', 'novo.func', MD5('senha123'));

-- Atualizar funcionário
-- UPDATE FUNCIONARIO SET CARGO = 'Bibliotecário' WHERE ID = 1;

-- Excluir funcionário
-- DELETE FROM FUNCIONARIO WHERE ID = 1;

-- Consultar funcionários
-- SELECT * FROM FUNCIONARIO;

-- EMPRÉSTIMOS
-- Inserir empréstimo (usar procedure)
-- CALL RegistrarEmprestimo(1, 1, 1);

-- Atualizar empréstimo
-- UPDATE EMPRESTIMO SET STATUS = 'DEVOLVIDO' WHERE ID = 1;

-- Excluir empréstimo
-- DELETE FROM EMPRESTIMO WHERE ID = 1;

-- Consultar empréstimos
-- SELECT * FROM EMPRESTIMO WHERE STATUS = 'PENDENTE';

-- =====================================================
-- 8. CONSULTAS DAS VIEWS
-- =====================================================

-- Livros disponíveis
-- SELECT * FROM LIVROS_DISPONIVEIS;

-- Histórico de empréstimos por usuário
-- SELECT * FROM HISTORICO_EMPRESTIMOS_USUARIO WHERE NOME_USUARIO = 'Ana Paula Rodrigues';

-- Empréstimos vencidos
-- SELECT * FROM EMPRESTIMOS_VENCIDOS;

SELECT 'Banco de dados criado com sucesso!' AS STATUS;
