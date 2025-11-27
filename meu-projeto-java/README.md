# Sistema de Gerenciamento de Biblioteca

Sistema completo de gerenciamento de biblioteca desenvolvido em Java com MySQL, implementando todas as funcionalidades solicitadas: CRUD completo, views, stored procedures, triggers de auditoria e interface de usuário.

## Funcionalidades Implementadas

### Modelagem

O sistema conta com um modelo entidade-relacionamento completo, incluindo modelo lógico relacional com todas as tabelas e relacionamentos entre entidades devidamente especificados.

### Banco de Dados

O banco de dados implementa as seguintes tabelas: LIVRO, USUARIO, FUNCIONARIO, EMPRESTIMO, AUDITORIA e COMPRA. Todas as tabelas contêm dados de exemplo para facilitar os testes. Foram criadas três views principais: livros disponíveis, histórico de empréstimos e empréstimos vencidos. Também foram implementadas stored procedures para registrar empréstimos e devoluções, além de triggers que realizam auditoria completa de todas as operações críticas do sistema.

### CRUD SQL

Foram implementados todos os comandos necessários para manipulação de dados (INSERT, UPDATE, DELETE, SELECT) para todas as entidades do sistema, com validações de integridade referencial implementadas.

### Interface de Consulta

A aplicação oferece uma interface gráfica desenvolvida em Swing para funcionários, com login seguro, cartões de resumo, tabelas responsivas para visualização de livros, empréstimos, usuários e funcionários, além de ações rápidas para cadastrar, excluir, registrar empréstimos e devoluções. Existe também um portal dedicado para usuários finais com funcionalidades de cadastro, login, consulta de empréstimos, multas e histórico de compras.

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

O sistema requer Java 8 ou superior, Maven 3.6 ou superior, MySQL 8.0 ou superior com banco de dados "blioteca" já criado, além do MySQL Connector/J.

## Instalação e Configuração

### 1. Verificar Banco de Dados

Certifique-se de que o banco de dados "blioteca" já existe no MySQL. Caso não exista, você pode criá-lo executando o comando CREATE DATABASE blioteca no MySQL.

### 2. Configurar Conexão (Opcional)

Se necessário, altere as configurações de conexão no arquivo DatabaseConnection.java, especificamente a URL, usuário e senha. Por padrão, o sistema utiliza localhost na porta 3306, usuário root e senha vazia.

O sistema irá configurar automaticamente todas as tabelas, views, procedures e triggers na primeira execução.

### 3. Compilar e Executar

**Opção 1: Usando script automático (Recomendado)**

Execute o arquivo run.bat no Windows, que inicia diretamente a interface gráfica do sistema.

**Opção 2: Manualmente**

Compile o projeto com o comando "mvn clean compile" e execute a interface gráfica com "mvn exec:java -Dexec.mainClass=br.com.JAVA_TESTE2.SwingMain". Opcionalmente, é possível executar o modo console legado com "mvn exec:java -Dexec.mainClass=br.com.JAVA_TESTE2.Main".

Certifique-se de executar os comandos Maven dentro do diretório "meu-projeto-java" onde está localizado o arquivo pom.xml.

Na primeira execução, o sistema irá detectar que o banco "blioteca" não tem as tabelas necessárias e irá criá-las automaticamente junto com dados de exemplo.

## Portais Disponíveis

O sistema oferece três portais distintos: Portal do Funcionário em modo GUI (interface Swing moderna com login, dashboard e gestão visual de todas as entidades), Portal do Funcionário em modo Console (mantido como alternativa textual para quem preferir esse tipo de interação) e Portal do Usuário (permite aos leitores criar conta, realizar login usando email ou CPF e visualizar suas informações pessoais, empréstimos, multas e histórico de compras).

### Funcionários de Acesso

O sistema inclui funcionários pré-cadastrados automaticamente para facilitar o teste:

- Login: joao.admin | Senha: admin123 | Cargo: Bibliotecário Chefe
- Login: maria.bib | Senha: bib123 | Cargo: Bibliotecária
- Login: carlos.at | Senha: at123 | Cargo: Atendente

## Funcionalidades Automáticas

### Configuração do Banco de Dados

O sistema implementa detecção automática que verifica se as tabelas existem, criação automática de tabelas, views, procedures e triggers, inserção de dados de exemplo incluindo funcionários, livros e usuários de teste, além de utilizar mecanismos de segurança como IF NOT EXISTS e INSERT IGNORE para evitar conflitos. O sistema também realiza migrações simples, adicionando a coluna SENHA_HASH na tabela USUARIO e criando a tabela COMPRA automaticamente, mesmo em bancos de dados antigos.

## Funcionalidades do Sistema

### Gerenciamento de Livros

O módulo de gerenciamento de livros permite cadastrar novos livros no acervo, listar todos os livros cadastrados, buscar livros por título, listar apenas livros disponíveis para empréstimo, atualizar informações dos livros existentes e excluir livros do sistema quando necessário.

### Gerenciamento de Usuários

O módulo de gerenciamento de usuários oferece funcionalidades para cadastrar novos usuários, listar todos os usuários registrados, buscar usuários por nome, atualizar dados cadastrais, excluir usuários do sistema e ainda proporciona um portal de autoatendimento onde os próprios usuários podem se cadastrar, fazer login e consultar seus empréstimos e compras.

### Gerenciamento de Empréstimos

O sistema permite registrar novos empréstimos utilizando stored procedure dedicada, registrar devoluções também via procedure, listar empréstimos pendentes, listar empréstimos vencidos e consultar o histórico completo de empréstimos por usuário.

### Relatórios

O sistema oferece relatório geral da biblioteca com estatísticas consolidadas, relatórios específicos de empréstimos vencidos e histórico completo de empréstimos realizados.

### Auditoria

Todas as operações críticas são auditadas automaticamente através de triggers que registram operações de INSERT, UPDATE e DELETE nas principais tabelas. O histórico completo fica armazenado com data, hora e identificação do funcionário responsável pela operação.

## Arquitetura

### Camadas Implementadas

A aplicação segue uma arquitetura em camadas bem definida. A camada de UI (Interface) através da classe BibliotecaUI e suas variantes é responsável por menus e interação com o usuário. A camada de Service (Negócio) implementada em BibliotecaService concentra as regras de negócio e validações. A camada DAO (Dados) implementada nos diversos DAOs cuida do acesso ao banco de dados. A camada Model contém as classes de entidade que representam o domínio do problema, e a camada Util oferece serviços de conexão com banco de dados e outros utilitários.

### Validações Implementadas

O sistema implementa diversas validações importantes: ISBN único para cada livro, validação de formato e unicidade de email, validação de formato e unicidade de CPF, garantia de login único para funcionários, verificação de que quantidades não sejam negativas, manutenção de integridade referencial entre todas as tabelas e validação para garantir que empréstimos sejam realizados apenas para livros disponíveis.

## Scripts SQL Disponíveis e Explicação das Views, Procedures e Triggers

O sistema usa principalmente o arquivo setup_biblioteca.sql para configurar o banco de dados "blioteca" existente e, opcionalmente, o setup_correto.sql para recriação completa. A seguir está a explicação detalhada das views, procedures e triggers criadas.

### Tabelas Principais

A tabela LIVRO armazena o cadastro completo de livros, incluindo título, autor, editora, gênero, ano de publicação, ISBN e quantidade disponível para empréstimo. A tabela USUARIO mantém o cadastro de usuários com validação de email, CPF e hash de senha para segurança. A tabela FUNCIONARIO armazena os dados dos funcionários que operam o sistema, com login e senha para autenticação. A tabela EMPRESTIMO controla todos os empréstimos realizados, com datas de empréstimo e devolução prevista, além do status atual (PENDENTE, DEVOLVIDO ou VENCIDO). A tabela COMPRA registra as compras de livros realizadas pelos usuários. Por fim, a tabela AUDITORIA mantém o histórico de todas as operações importantes realizadas no sistema, registrando quem fez cada operação, quando foi feita e qual foi a ação realizada.

### Views Criadas

A view LIVROS_DISPONIVEIS retorna em uma única consulta todos os livros que ainda possuem exemplares disponíveis para empréstimo. Sua lógica consiste em selecionar da tabela LIVRO apenas os registros com quantidade disponível maior que zero, retornando campos como título, autor, editora, gênero, ano, ISBN e quantidade. Esta view alimenta as telas de listagem de livros tanto na GUI quanto no console, evitando que o código Java tenha que filtrar manualmente itens indisponíveis.

A view HISTORICO_EMPRESTIMOS_USUARIO consolida o histórico completo de empréstimos de cada usuário, facilitando consultas e relatórios. Sua lógica realiza joins entre as tabelas EMPRESTIMO, LIVRO, USUARIO e FUNCIONARIO, retornando dados como título do livro, autor, nome do usuário, email, funcionário que registrou o empréstimo, datas de empréstimo e devolução, além do status atual. Esta view é utilizada para exibir relatórios de histórico, permitindo que a interface faça uma consulta simples em vez de múltiplos joins complexos.

A view EMPRESTIMOS_VENCIDOS identifica rapidamente todos os empréstimos atrasados. Sua lógica filtra a tabela EMPRESTIMO buscando registros com status PENDENTE e data de devolução anterior à data atual, realizando joins com as tabelas LIVRO e USUARIO e calculando os dias de atraso através da função DATEDIFF. Esta view serve como base para relatórios de controle de atrasos e futuras notificações automáticas a usuários inadimplentes.

### Stored Procedures

A procedure RegistrarEmprestimo recebe como parâmetros o ID do livro, ID do usuário e ID do funcionário. Seu objetivo é encapsular toda a regra de negócio de criação de um empréstimo em uma única operação transacional no banco de dados. Internamente, a procedure verifica a quantidade disponível do livro. Se houver exemplar disponível, calcula a data de devolução somando 14 dias à data atual, insere um novo registro na tabela EMPRESTIMO com status PENDENTE e atualiza a tabela LIVRO decrementando a quantidade disponível em uma unidade. A procedure retorna uma mensagem indicando sucesso ou erro, como por exemplo quando o livro não está disponível para empréstimo. Os benefícios desta abordagem incluem a concentração da lógica crítica no banco de dados, redução de duplicação de código e prevenção de inconsistências quando diferentes partes da aplicação registram empréstimos.

A procedure RegistrarDevolucao recebe como parâmetros o ID do livro, ID do usuário e ID do funcionário. Seu objetivo é automatizar o processo de devolução de livros garantindo consistência nos dados. Internamente, a procedure localiza o empréstimo mais recente com status PENDENTE para o livro e usuário informados, atualiza o registro para status DEVOLVIDO definindo a data de devolução como a data atual, e atualiza a tabela LIVRO incrementando a quantidade disponível em uma unidade. A procedure retorna mensagem informando se a devolução foi registrada com sucesso ou se não foi encontrado empréstimo pendente. Esta abordagem simplifica o código Java, que apenas precisa chamar a procedure, e minimiza riscos de erros manuais ao atualizar múltiplas tabelas relacionadas.

### Triggers de Auditoria

As triggers garantem que operações importantes sejam registradas automaticamente na tabela AUDITORIA, sem depender da camada de aplicação realizar esses registros manualmente.

A trigger trg_emprestimo_insert_auditoria é acionada após cada inserção na tabela EMPRESTIMO e registra cada novo empréstimo criado, gravando o ID do empréstimo, ID do funcionário responsável e uma descrição contendo os IDs de livro e usuário envolvidos.

A trigger trg_emprestimo_update_auditoria é acionada após cada atualização na tabela EMPRESTIMO e registra alterações em empréstimos, com foco especial em mudanças de status (por exemplo, de PENDENTE para DEVOLVIDO ou VENCIDO), armazenando no campo de detalhes o status antigo e o novo.

A trigger trg_emprestimo_delete_auditoria é acionada após cada exclusão na tabela EMPRESTIMO e garante que qualquer remoção de empréstimo seja registrada, com informação do ID removido e os dados de livro e usuário afetados.

A trigger trg_livro_insert_auditoria é acionada após cada inserção na tabela LIVRO e registra o cadastro de novos livros, incluindo título e autor, o que ajuda a rastrear quem incluiu determinado item no acervo da biblioteca.

A trigger trg_livro_update_auditoria é acionada após cada atualização na tabela LIVRO e registra alterações em livros, especialmente mudanças na quantidade disponível, permitindo acompanhar entradas e saídas de estoque ao longo do tempo.

A trigger trg_usuario_insert_auditoria é acionada após cada inserção na tabela USUARIO e registra o cadastro de novos usuários, gravando nome e email na auditoria, informação importante para histórico e conformidade com políticas de privacidade.

De forma geral, o sistema faz auditoria das operações mais críticas envolvendo empréstimos, livros e usuários. Isso é suficiente para o cenário da biblioteca e pode ser expandido no futuro conforme necessário.

## Relato do Desenvolvimento do Sistema

Este sistema foi desenvolvido com o objetivo de atender a todos os requisitos de um trabalho acadêmico completo, envolvendo modelagem de banco de dados, SQL avançado e uma aplicação Java em camadas com interface de usuário. O ponto de partida foi a modelagem conceitual, onde foram identificadas as entidades principais da biblioteca (livros, usuários, funcionários, empréstimos, compras e auditoria) e seus relacionamentos. A partir do MER, foi construído o modelo lógico relacional, definindo chaves primárias, estrangeiras e restrições de unicidade (como ISBN, email e CPF), garantindo integridade referencial desde o início do projeto.

Na etapa de banco de dados, a prioridade foi demonstrar domínio de recursos além do CRUD básico. Foram criadas views para simplificar consultas frequentes, stored procedures para encapsular regras de negócio sensíveis (como empréstimo e devolução) e triggers para registrar automaticamente as operações em uma tabela de auditoria. O script setup_biblioteca.sql foi pensado para ser idempotente, usando IF NOT EXISTS e INSERT IGNORE para poder ser executado várias vezes sem quebrar o banco, enquanto o setup_correto.sql permite a reconstrução completa, útil para correções e novos ambientes. Também foram incluídos dados de exemplo ricos, de forma que o avaliador possa testar facilmente as funcionalidades logo após a configuração.

Em paralelo ao banco, foi desenhada uma arquitetura em camadas na aplicação Java. A camada de modelo (model) representa as entidades do domínio; a camada de acesso a dados (dao) contém os DAOs responsáveis por conversar com o MySQL via JDBC; a camada de serviço (service) centraliza regras de negócio, validações e orquestração entre múltiplos DAOs; e a camada de interface (ui e ui.swing) apresenta as funcionalidades ao usuário final. Essa separação foi fundamental para manter o código organizado, facilitar testes e permitir que a mesma lógica de negócio fosse reutilizada tanto no modo console quanto na interface gráfica.

Durante o desenvolvimento, um dos maiores desafios foi alinhar a lógica das stored procedures com a camada Java, principalmente em relação à ordem e ao tipo de parâmetros, tratamento de mensagens de retorno e tratamento de exceções SQL. Também foi necessário cuidado no manuseio de datas e status de empréstimos, garantindo que views como EMPRESTIMOS_VENCIDOS refletissem corretamente a situação atual da biblioteca. Outro ponto relevante foi a construção das triggers de auditoria de forma a não impactar o desempenho e, ao mesmo tempo, registrar informações suficientes para reconstruir o histórico de operações sensíveis.

Após validar as regras de negócio inicialmente pela interface de console (classes Main, BibliotecaUI e PortalUsuarioUI), o foco passou a ser a experiência do usuário, resultando na criação da interface gráfica com Swing. A classe SwingMain inicializa o tema Nimbus e abre o LoginDialog, que, ao autenticar o funcionário, direciona para o BibliotecaFrame, a janela principal do sistema. Nela, painéis específicos para livros, empréstimos e outras entidades organizam tabelas e formulários, tornando o uso mais intuitivo do que simples menus de texto. Essa transição do console para GUI mostra a evolução natural do projeto, saindo de um protótipo funcional para uma aplicação mais próxima de um sistema real utilizado por bibliotecários.

Ao longo de todo o processo, foram adotadas preocupações com escalabilidade e manutenibilidade. O uso de Maven para gerenciamento de dependências, a organização em pacotes bem definidos (model, dao, service, ui, util) e o isolamento da configuração de banco em DatabaseConnection tornam o projeto preparado para evoluir, por exemplo, para incluir novas funcionalidades (como reservas, multas calculadas automaticamente ou relatórios avançados). Este README foi elaborado para documentar não só como executar o sistema, mas também as principais decisões técnicas: como e por que as views, procedures e triggers foram criadas, e como a interface se integra com toda a arquitetura.

## Detalhamento da Interface Desenvolvida

A interface principal voltada para os funcionários foi desenvolvida em Java Swing, com foco em clareza e produtividade. A classe SwingMain configura o visual Nimbus e abre o LoginDialog, responsável por autenticar o funcionário utilizando a camada de serviço (BibliotecaService). Somente após um login bem-sucedido é que o BibliotecaFrame é exibido, atuando como um portal administrativo, onde o bibliotecário encontra as principais funcionalidades de gerenciamento da biblioteca.

Dentro do BibliotecaFrame, a navegação é organizada em painéis (como LivrosPanel, EmprestimosPanel e diálogos como LivroFormDialog), que apresentam dados em tabelas e formulários. As ações como cadastrar, editar, excluir livros, registrar empréstimos e devoluções são disponibilizadas por meio de botões bem identificados, que disparam chamadas para a camada de serviço. Essa camada interage com os DAOs e, quando necessário, com as views e procedures do banco (por exemplo, chamando RegistrarEmprestimo ou RegistrarDevolucao), garantindo que a interface gráfica permaneça fina e focada apenas em interação com o usuário.

Além da GUI, o sistema mantém um modo console iniciado pela classe Main, que exibe um menu inicial com acesso ao portal do funcionário e ao portal do usuário. No console, as classes BibliotecaUI e PortalUsuarioUI organizam as opções em menus numéricos, permitindo realizar cadastros, consultas e operações de empréstimo de forma simplificada. Embora a interface gráfica seja mais amigável para uso cotidiano, o modo console foi importante durante o desenvolvimento para testar regras de negócio rapidamente e continua servindo como alternativa leve e didática.

Do ponto de vista de usabilidade, a interface Swing prioriza mensagens claras de sucesso e erro, atualização imediata das listas após cada operação e uma distribuição de elementos que evita poluição visual. A escolha do tema Nimbus deixa a aplicação visualmente mais moderna sem necessidade de bibliotecas externas. No futuro, a mesma arquitetura permite evoluir para outras interfaces (por exemplo, uma aplicação web ou mobile) aproveitando integralmente a camada de serviço e os DAOs existentes.

## Próximos Passos e Melhorias

Algumas melhorias futuras podem ser implementadas no sistema: criação de um Portal do Usuário também em interface gráfica, levando a experiência visual para os leitores; implementação de uma API REST para integração com aplicações web e mobile, reaproveitando a camada de serviço existente; desenvolvimento de relatórios avançados com geração de PDFs, gráficos e dashboards com estatísticas de uso da biblioteca; implementação de notificações automáticas através de envio de emails ou mensagens para usuários com empréstimos vencidos, utilizando a view EMPRESTIMOS_VENCIDOS; criação de rotinas automatizadas de backup e scripts de migração entre versões do banco de dados; ampliação da cobertura de testes automatizados com JUnit e integração contínua para garantir qualidade a cada alteração no código.

## Análise de Escalabilidade e Manutenibilidade

### Pontos Fortes

O sistema apresenta diversos pontos fortes em sua arquitetura. A arquitetura em camadas está bem definida (UI, Service, DAO, Model, Util), com separação clara de responsabilidades que facilita testes e refatorações futuras. O padrão DAO para acesso a dados permite trocar o mecanismo de persistência no futuro se necessário. A camada de serviço concentra validações de forma centralizada, evitando duplicação de regras em diferentes interfaces. A conexão com banco de dados está isolada na classe DatabaseConnection, facilitando ajustes de configuração para diferentes ambientes. O uso de views, procedures e triggers reduz a complexidade na camada de aplicação e reforça a integridade dos dados diretamente no banco.

### Possíveis Melhorias

Algumas melhorias podem tornar o sistema ainda mais robusto e escalável. A implementação de connection pooling, como HikariCP, melhoraria o desempenho quando há muitos usuários simultâneos. A adição de um sistema de logs estruturados usando SLF4J ou Logback substituiria as chamadas diretas a System.out e printStackTrace. A implementação de paginação nas listagens de livros, usuários e empréstimos tornaria a interface mais responsiva com grandes volumes de dados. A externalização de configurações sensíveis como URL, usuário e senha do banco para arquivos properties ou variáveis de ambiente aumentaria a segurança. Por fim, a introdução de testes de unidade e integração com JUnit, além de um pipeline de integração contínua e entrega contínua (CI/CD), garantiria maior qualidade e confiabilidade ao longo da evolução do sistema.

## Suporte

Para dúvidas ou problemas, consulte os comentários no código fonte, a documentação da modelagem no arquivo MODELO_ENTIDADE_RELACIONAMENTO.md e os scripts SQL de exemplo (setup_biblioteca.sql e setup_correto.sql).

---

Desenvolvido para demonstrar boas práticas de desenvolvimento Java e banco de dados.
