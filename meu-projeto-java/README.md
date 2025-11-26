# Sistema de Gerenciamento de Biblioteca

Sistema completo de gerenciamento de biblioteca desenvolvido em Java com MySQL, implementando todas as funcionalidades solicitadas: CRUD completo, views, stored procedures, triggers de auditoria e interface de usuário.

## Funcionalidades Implementadas

### ✅ Modelagem
- Modelo Entidade-Relacionamento (MER) completo
- Modelo lógico relacional com todas as tabelas
- Relacionamentos entre entidades

### ✅ Banco de Dados
- **Tabelas**: LIVRO, USUARIO, FUNCIONARIO, EMPRESTIMO, AUDITORIA, COMPRA
- Dados de exemplo em todas as tabelas
- **Views**: Livros disponíveis, Histórico de empréstimos, Empréstimos vencidos
- **Stored Procedures**: RegistrarEmprestimo, RegistrarDevolucao
- **Triggers**: Auditoria completa de todas as operações

### ✅ CRUD SQL
- Comandos INSERT, UPDATE, DELETE, SELECT para todas as entidades
- Validações de integridade referencial

### ✅ Interface de Consulta
- **Interface gráfica (Swing)** para funcionários, com login seguro, cartões de resumo, tabelas responsivas de livros/empréstimos/usuários/funcionários e ações rápidas (cadastrar, excluir, registrar empréstimos e devoluções).
- **Portal dedicado para usuários finais** com cadastro, login, consulta de empréstimos/multas e histórico de compras

## Estrutura do Projeto

```
src/main/java/
├── br/com/JAVA_TESTE2/SwingMain.java     # Portal administrativo via Swing (entrada padrão)
├── br/com/JAVA_TESTE2/Main.java          # Portal via console (legado/opcional)
├── com/exemplo/
│   ├── dao/                              # Data Access Objects
│   │   ├── LivroDAO.java
│   │   ├── UsuarioDAO.java
│   │   ├── FuncionarioDAO.java
│   │   └── EmprestimoDAO.java
│   ├── model/                            # Classes de modelo
│   │   ├── Livro.java
│   │   ├── Usuario.java
│   │   ├── Funcionario.java
│   │   ├── Emprestimo.java
│   │   └── Auditoria.java
│   ├── service/                          # Camada de serviço
│   │   └── BibliotecaService.java
│   ├── ui/                               # Interface de usuário
│   │   ├── BibliotecaUI.java             # Console
│   │   └── swing/                        # Interface gráfica
│   │       ├── BibliotecaFrame.java
│   │       ├── EmprestimosPanel.java
│   │       ├── LivroFormDialog.java
│   │       ├── LivrosPanel.java
│   │       ├── LoginDialog.java
│   │       └── UIUtils.java
│   └── util/                             # Utilitários
│       ├── DatabaseConnection.java
│       └── Util.java
database_scripts.sql                      # Scripts SQL completos
MODELO_ENTIDADE_RELACIONAMENTO.md         # Documentação da modelagem
```

## Pré-requisitos

- **Java 8+**
- **Maven 3.6+**
- **MySQL 8.0+** com banco de dados `blioteca` já criado
- **MySQL Connector/J**

## Instalação e Configuração

### 1. Verificar Banco de Dados

Certifique-se de que o banco de dados `blioteca` já existe no MySQL:

```sql
-- Verificar se o banco existe
SHOW DATABASES;

-- Se não existir, criar:
CREATE DATABASE blioteca;
```

### 2. Configurar Conexão (Opcional)

Se necessário, altere as configurações em `DatabaseConnection.java`:
```java
private static final String URL = "jdbc:mysql://localhost:3306/blioteca";
private static final String USER = "root";  // Altere se necessário
private static final String PASSWORD = "";  // Altere se necessário
```

**Nota**: O sistema irá configurar automaticamente todas as tabelas, views, procedures e triggers na primeira execução!

### 3. Compilar e Executar

**Opção 1: Usando script automático (Recomendado)**
```bash
# Execute o script run.bat (Windows) – inicia diretamente a interface gráfica
run.bat
```

**Opção 2: Manualmente**
```bash
# Compilar o projeto
mvn clean compile

# Executar interface gráfica (padrão)
mvn exec:java -Dexec.mainClass=br.com.JAVA_TESTE2.SwingMain

# (Opcional) Executar modo console legado
mvn exec:java -Dexec.mainClass=br.com.JAVA_TESTE2.Main
```

**Importante**: Certifique-se de executar os comandos Maven dentro do diretório `meu-projeto-java` onde está localizado o arquivo `pom.xml`.

**Primeira execução**: O sistema irá detectar que o banco `blioteca` não tem as tabelas necessárias e irá criá-las automaticamente junto com dados de exemplo.

## Portais Disponíveis

- **Portal do Funcionário (GUI)** – interface Swing moderna com login, dashboard, gestão visual de livros, empréstimos, usuários e funcionários.
- **Portal do Funcionário (Console – legado)** – mantido para quem preferir o modo textual.
- **Portal do Usuário** – permite criar conta, realizar login usando email ou CPF e visualizar empréstimos, multas em atraso e livros comprados.

### Funcionários de Acesso

O sistema inclui funcionários pré-cadastrados automaticamente:

| Login | Senha | Cargo |
|-------|-------|-------|
| joao.admin | admin123 | Bibliotecário Chefe |
| maria.bib | bib123 | Bibliotecária |
| carlos.at | at123 | Atendente |

## Funcionalidades Automáticas

### Configuração do Banco de Dados
- ✅ **Detecção automática**: Verifica se as tabelas existem
- ✅ **Criação automática**: Cria tabelas, views, procedures e triggers
- ✅ **Dados de exemplo**: Insere funcionários, livros e usuários de teste
- ✅ **Segurança**: Usa `IF NOT EXISTS` e `INSERT IGNORE` para evitar conflitos
- ✅ **Migrações simples**: adiciona coluna `SENHA_HASH` a `USUARIO` e cria a tabela `COMPRA` automaticamente, mesmo em bancos antigos

### Funcionalidades do Sistema

## Funcionalidades do Sistema

### 📚 Gerenciamento de Livros
- ✅ Cadastrar livros
- ✅ Listar todos os livros
- ✅ Buscar por título
- ✅ Listar livros disponíveis
- ✅ Atualizar informações
- ✅ Excluir livros

### 👥 Gerenciamento de Usuários
- ✅ Cadastrar usuários
- ✅ Listar usuários
- ✅ Buscar por nome
- ✅ Atualizar dados
- ✅ Excluir usuários
- ✅ Portal de autoatendimento com cadastro/login e consulta de empréstimos/compras

### 📖 Gerenciamento de Empréstimos
- ✅ Registrar empréstimo (usando procedure)
- ✅ Registrar devolução (usando procedure)
- ✅ Listar empréstimos pendentes
- ✅ Listar empréstimos vencidos
- ✅ Histórico por usuário

### 📊 Relatórios
- ✅ Relatório geral da biblioteca
- ✅ Empréstimos vencidos
- ✅ Histórico de empréstimos

### 🔐 Auditoria
- ✅ Todas as operações são auditadas automaticamente
- ✅ Triggers registram INSERT, UPDATE, DELETE
- ✅ Histórico completo com data, hora e funcionário

## Arquitetura

### Camadas Implementadas

1. **UI (Interface)**: `BibliotecaUI` - Menus e interação com usuário
2. **Service (Negócio)**: `BibliotecaService` - Regras de negócio e validações
3. **DAO (Dados)**: `*_DAO` - Acesso ao banco de dados
4. **Model**: Classes de entidade
5. **Util**: Conexão BD e utilitários

### Validações Implementadas

- ✅ ISBN único
- ✅ Email válido e único
- ✅ CPF válido e único
- ✅ Login único
- ✅ Quantidade não negativa
- ✅ Integridade referencial
- ✅ Empréstimos só para livros disponíveis

## Scripts SQL Disponíveis

O sistema usa automaticamente o arquivo `setup_biblioteca.sql` para configurar o banco de dados `blioteca` existente. Este arquivo contém:

### Tabelas
- `LIVRO` - Cadastro de livros
- `USUARIO` - Cadastro de usuários
- `FUNCIONARIO` - Cadastro de funcionários
- `EMPRESTIMO` - Controle de empréstimos
- `AUDITORIA` - Log de operações

### Views
- `LIVROS_DISPONIVEIS` - Livros disponíveis para empréstimo
- `HISTORICO_EMPRESTIMOS_USUARIO` - Histórico completo por usuário
- `EMPRESTIMOS_VENCIDOS` - Empréstimos com data de devolução vencida

### Procedures
- `RegistrarEmprestimo(ID_LIVRO, ID_USUARIO)` - Registra empréstimo
- `RegistrarDevolucao(ID_LIVRO, ID_USUARIO)` - Registra devolução

### Triggers
- Auditoria automática para todas as operações em todas as tabelas

## Próximos Passos e Melhorias

1. **Portal do Usuário em GUI**: levar a nova experiência visual também para os leitores.
2. **API REST**: Criar endpoints REST para integração
3. **Relatórios Avançados**: PDF, gráficos, estatísticas
4. **Notificações**: Alertas para empréstimos vencidos
5. **Backup**: Sistema de backup automático
6. **Testes**: Cobertura completa com JUnit

## Análise de Escalabilidade e Manutenibilidade

### Pontos Fortes
- ✅ Arquitetura em camadas bem definida
- ✅ Separação clara de responsabilidades
- ✅ DAO pattern para acesso a dados
- ✅ Service layer com validações
- ✅ Conexão singleton com banco
- ✅ Código organizado e documentado

### Possíveis Melhorias
- Implementar cache para consultas frequentes
- Adicionar connection pooling
- Criar sistema de logs mais robusto
- Implementar paginação para grandes listas
- Adicionar configuração externa (properties)

## Suporte

Para dúvidas ou problemas, consulte:
1. Os comentários no código
2. A documentação da modelagem (MODELO_ENTIDADE_RELACIONAMENTO.md)
3. Os scripts SQL de exemplo

---

**Desenvolvido com ❤️ para demonstrar boas práticas de desenvolvimento Java.**