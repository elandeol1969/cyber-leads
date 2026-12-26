# Cyber Blade | Mostra Leads

Aplicação web desenvolvida com Java e Spring Boot para divulgar os serviços de uma barbearia e receber solicitações de agendamento. As informações enviadas pelo formulário são armazenadas em um banco PostgreSQL e podem ser consultadas em um painel administrativo com filtro por período.

## Funcionalidades

- Apresentação da barbearia, serviços, equipe e horários de atendimento.
- Formulário de solicitação de agendamento.
- Validação dos dados informados no servidor.
- Nome com pelo menos 3 caracteres, desconsiderando espaços no início e no fim.
- Confirmação após o cadastro da solicitação.
- Painel com a lista de leads cadastrados.
- Filtro dos leads por data inicial e data final.
- Layout responsivo e recursos de interação com JavaScript.

## Tecnologias utilizadas

- Java 25
- Spring Boot 4.2.1
- Spring Web MVC
- Thymeleaf
- PostgreSQL
- JDBC
- Maven
- HTML, CSS e JavaScript
- Docker (empacotado em Dockerfile)

## Conceitos trabalhados

- Arquitetura MVC com Spring MVC.
- Controllers, rotas HTTP e parâmetros de requisição.
- Métodos `GET` e `POST`.
- Templates dinâmicos com Thymeleaf.
- Validação de formulários.
- Manipulação de respostas HTTP e redirecionamentos.
- Separação entre controller, modelo e acesso a dados.
- Conexão e consultas JDBC com `PreparedStatement`.
- Uso de variáveis de ambiente para configurar credenciais externas.
- Persistência de dados em PostgreSQL.
- Filtros de consultas por intervalo de datas.
- Testes automatizados de controllers, repositórios e templates.
- Recursos de interface com JavaScript: máscara de telefone, limites de caracteres, mensagens de formulário e animações.

## Estrutura do projeto

```text
src/
├── main/
│   ├── java/com/devmedia/mostra_leads/
│   │   ├── MostraLeadsApplication.java
│   │   ├── PaginaController.java
│   │   ├── LeadController.java
│   │   ├── LeadRepository.java
│   │   ├── ConexaoBanco.java
│   │   └── Lead.java
│   └── resources/
│       ├── application.properties
│       ├── static/
│       │   ├── css/
│       │   ├── js/
│       │   └── imagens/
│       └── templates/
│           ├── index.html
│           ├── success.html
│           └── painel.html
└── test/
    ├── java/
    └── js/
```

## Pré-requisitos

- JDK 25
- Maven (opcional, pois o projeto inclui Maven Wrapper)
- PostgreSQL

No Windows, verifique as instalações com:

```powershell
java -version
```

## Configuração do banco de dados

A aplicação obtém a conexão PostgreSQL pela variável de ambiente `DATABASE_URL`.

Configure-a em PowerShell:

```powershell
$env:DATABASE_URL = "jdbc:postgresql://localhost:5432/nome_do_banco"
```

Quando a conexão exigir autenticação, utilize a URL JDBC compatível com seu servidor PostgreSQL.

Crie a tabela esperada pela aplicação:

```sql
CREATE TABLE "Leads" (
    id SERIAL PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    email VARCHAR(254) NOT NULL,
    telefone VARCHAR(25) NOT NULL,
    assunto VARCHAR(48),
    mensagem VARCHAR(256),
    data_cadastro TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
```

O nome da tabela e das colunas diferencia maiúsculas de minúsculas no PostgreSQL; portanto, mantenha-os exatamente como no exemplo.

## Como executar

Na raiz do projeto, execute:

```powershell
.\mvnw.cmd spring-boot:run
```

Ou execute o método `main` da classe `MostraLeadsApplication` pela sua IDE.

Após iniciar a aplicação, acesse:

- Site: `http://localhost:8080/`
- Painel de leads: `http://localhost:8080/painel`

## Uso da aplicação

1. Acesse a página inicial.
2. Escolha a seção de agendamento.
3. Informe nome, e-mail, telefone, título da mensagem e detalhes.
4. Envie o formulário.
5. Após o cadastro, uma página de confirmação será exibida.
6. No painel, consulte os leads cadastrados.
7. Opcionalmente, filtre os registros pelas datas inicial e final.

Os registros exibidos no painel incluem ID, nome, e-mail, telefone e data de cadastro.

## Executando os testes

Execute toda a suíte de testes Java:

```powershell
.\mvnw.cmd test
```

Os testes Java estão em `src/test/java`. Também há testes JavaScript em `src/test/js`.

## Rotas principais

| Método | Rota | Descrição |
| --- | --- | --- |
| `GET` | `/` | Exibe a página inicial da barbearia |
| `POST` | `/agendamento` | Valida e cadastra uma solicitação |
| `GET` | `/success` | Exibe a confirmação após o cadastro |
| `GET` | `/painel` | Lista os leads cadastrados |
| `GET` | `/painel?dataInicio=...&dataFim=...` | Filtra os leads por período |

## Observações

- A aplicação não deve ser usada com produção sem configurar um banco PostgreSQL válido.
- Não registre senhas ou informações privadas diretamente no arquivo `application.properties`.
- A variável `DATABASE_URL` deve ser definida antes da inicialização da aplicação.
