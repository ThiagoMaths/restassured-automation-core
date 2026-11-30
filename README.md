# REST Assured Automation Core

[![Java build and client contracts](https://github.com/ThiagoMaths/restassured-automation-core/actions/workflows/ci.yml/badge.svg?branch=improve%2Fjava-build-and-docs)](https://github.com/ThiagoMaths/restassured-automation-core/actions/workflows/ci.yml)

Projeto de automação de testes de APIs REST em **Java**, com **REST Assured** e **TestNG**. Organiza modelos, geração de dados, configuração de requisições, cliente HTTP e cenários de teste em responsabilidades separadas.

O projeto testa operações de usuários em uma API externa. Também possui uma suíte isolada que exercita o cliente HTTP com um servidor local, sem token real e sem depender da disponibilidade de um serviço externo.

## Tecnologias

- Java 21 e Maven.
- REST Assured para requisições e validações HTTP.
- TestNG para execução e ciclo de vida dos testes.
- Jackson e Lombok para o modelo de usuário.
- JavaFaker para geração de dados.
- JSON Schema Validator para validar a estrutura das respostas.
- GitHub Actions para integração contínua.

## Organização

```text
src/
├── main/java/com/thiagobarbosa/api/
│   ├── models/User.java
│   └── utils/FakerUtil.java
└── test/
    ├── java/com/thiagobarbosa/api/
    │   ├── base/ConfigManager.java
    │   ├── base/SpecsBuilder.java
    │   ├── services/UserApiClient.java
    │   └── testcase/
    │       ├── UserApiClientContractTests.java
    │       └── UserTests.java
    └── resources/
        ├── config.example.properties
        └── schemas/user.schema.json
```

`UserApiClient` centraliza POST, GET, PUT e DELETE em `/users`. Seu construtor aceita uma especificação de requisição, permitindo usar a API configurada ou um ambiente isolado.

## Executar sem credenciais

Pré-requisitos: JDK 21 e Maven disponíveis no terminal.

```shell
git clone https://github.com/ThiagoMaths/restassured-automation-core.git
cd restassured-automation-core
mvn clean test -Dtest=UserApiClientContractTests
```

Os **oito testes locais** verificam:

1. Serialização do POST e schema da resposta de criação.
2. Consulta por ID e schema de usuário.
3. Método, caminho e corpo da atualização.
4. Exclusão com resposta 204 sem conteúdo.
5. Preservação da resposta 404.
6. Preservação da resposta 401.
7. Preservação de erros de validação 422.
8. Rejeição de uma resposta sem os campos obrigatórios do schema.

Também são verificadas as rotas HTTP e o envio do cabeçalho Authorization nos cenários aplicáveis. As respostas desse servidor são exemplos controlados: esses testes verificam o comportamento do cliente, sem comprovar as regras de uma API real.

## Executar contra uma API de teste

Configure as variáveis `API_BASE_URL` e `API_TOKEN` no ambiente antes da execução. O arquivo `config.example.properties` mostra os nomes e o formato das propriedades:

```properties
base.url=https://your-test-api.example/api
api.token=Bearer REPLACE_WITH_YOUR_TEST_TOKEN
```

Os valores acima são exemplos. Use uma API de teste compatível com `/users`, os campos `id`, `name`, `email`, `gender` e `status`, e os códigos de resposta esperados pela suíte. O valor de `api.token` deve ser o conteúdo completo do cabeçalho Authorization, incluindo o esquema exigido pela API.

```shell
mvn clean test -Dtest=UserTests
```

Essa suíte cria um usuário antes de cada teste, valida consulta e atualização, confirma exclusão seguida de 404 e tenta remover os dados ao final, inclusive após falhas. As respostas de criação, consulta e atualização passam pelo schema JSON.

A execução cria e exclui dados: use um ambiente de teste autorizado. O arquivo `config.properties` já estava versionado, portanto o `.gitignore` não o protege. A versão publicada agora contém apenas comentários: mantenha as credenciais em variáveis de ambiente e não as grave nesse arquivo. Qualquer token anteriormente publicado deve ser revogado, pois continua acessível no histórico.

### Fontes de configuração

A precedência é:

| Configuração | Propriedade da JVM | Variável de ambiente | Arquivo local |
| --- | --- | --- | --- |
| URL da API | `base.url` | `API_BASE_URL` | `base.url` |
| Authorization | `api.token` | `API_TOKEN` | `api.token` |

A propriedade da JVM prevalece sobre a variável de ambiente, que prevalece sobre `config.properties`. Prefira variáveis protegidas ou arquivo local para o token.

`mvn clean test` executa as duas classes e, por isso, exige a configuração da API externa. Para trabalhar sem credenciais, selecione `UserApiClientContractTests`.

## CI e resultados

O workflow `.github/workflows/ci.yml` executa os oito testes locais em pushes e pull requests para `master` e `improve/java-build-and-docs` (branch principal), com Java 21. Também permite execução manual. Os relatórios do TestNG ficam em `target/surefire-reports` e são disponibilizados como artefato no GitHub Actions.

O CI não executa a API externa e não faz deploy. A dependência do Allure está presente no Maven, mas a geração de relatórios Allure ainda não está configurada.

## Evolução de novembro de 2026

A atualização adiciona testes HTTP isolados, cenários de erro, schema reutilizável, configuração por ambiente e execução automática no GitHub. O histórico das alterações está em [CHANGELOG.md](CHANGELOG.md).


Validação em 29/11/2026: oito testes HTTP isolados e os três cenários CRUD contra a API configurada passaram. O resultado da API externa corresponde à execução desse dia e não garante disponibilidade futura.

