<div align="center">

<h1>API de Agendamentos — Clínica Multiprofissional</h1>

<p>API REST para gestão de agendamentos de consultas em clínicas com profissionais de diferentes especialidades.</p>

<img src="https://img.shields.io/badge/STATUS-EM_DESENVOLVIMENTO-10b981?style=for-the-badge&logo=heart-pulse&logoColor=white&labelColor=000000" alt="Status: Em Desenvolvimento">

</div>

## <img src="https://api.iconify.design/lucide/list.svg?color=%238b949e" width="20" align="top"> Sumário

1. [Documentação da API (Swagger)](#swagger)
2. [Visão geral](#visao-geral)
3. [Tecnologias](#tecnologias)
4. [Regras de negócio](#regras)
5. [Decisões técnicas](#decisoes)
6. [Arquitetura](#arquitetura)
7. [Modelo de dados](#modelo)
8. [Endpoints e contrato de erros](#endpoints)
9. [Como executar](#executar)
10. [Limitações conhecidas](#limitacoes)
11. [Licença](#licenca)

---

<a id="swagger"></a>

## <img src="https://api.iconify.design/lucide/book-open.svg?color=%238b949e" width="20" align="top"> Documentação da API (Swagger)

A documentação é gerada automaticamente a partir do código com **Springdoc OpenAPI**, então está sempre sincronizada com os endpoints implementados. Com a aplicação em execução (veja [Como executar](#executar)):

| Recurso | URL |
|---|---|
| Swagger UI | http://localhost:8080/swagger-ui.html |
| Especificação OpenAPI 3 (JSON) | http://localhost:8080/v3/api-docs |
| Health check (Actuator) | http://localhost:8080/actuator/health |

Pelo Swagger UI é possível consultar os schemas de requisição e resposta, os códigos de status de cada operação e executar chamadas diretamente pelo navegador. A especificação JSON pode ser importada no Postman ou Insomnia.

---

<a id="visao-geral"></a>

## <img src="https://api.iconify.design/lucide/info.svg?color=%238b949e" width="20" align="top"> Visão geral

Clínicas multiprofissionais compartilham uma mesma agenda entre médicos, psicólogos, nutricionistas e fisioterapeutas. O principal risco operacional é o **conflito de horários**: dois pacientes marcados para o mesmo profissional no mesmo momento.

Esta API resolve esse problema centralizando o cadastro de pacientes e profissionais e validando cada agendamento antes de persisti-lo.

### Escopo atual

- Cadastro, listagem e consulta por id de **pacientes** e **profissionais**.
- Criação, listagem, cancelamento e conclusão de **agendamentos**, com verificação de conflito de horário.

Cada recurso tem o seu próprio controller, service e repository (veja o [mapa de componentes](#componentes)).

---

<a id="tecnologias"></a>

## <img src="https://api.iconify.design/lucide/cpu.svg?color=%238b949e" width="20" align="top"> Tecnologias

| Tecnologia | Finalidade |
|---|---|
| Java 17 | Linguagem |
| Spring Boot 3 | Framework principal |
| Spring Web | Endpoints REST |
| Spring Data JPA / Hibernate | Persistência e consultas |
| Validation (Hibernate Validator) | Validação dos dados de entrada |
| Spring Boot Actuator | Health check e monitoramento |
| SpringDoc OpenAPI | Documentação Swagger |
| PostgreSQL | Banco de dados relacional |
| H2 Database | Banco em memória para os testes |
| Lombok | Redução de código repetitivo nas entidades |
| Spring Boot DevTools | Reinício automático em desenvolvimento |
| JUnit 5 e Mockito | Testes |
| Maven | Build e dependências |

---

<a id="regras"></a>

## <img src="https://api.iconify.design/lucide/scale.svg?color=%238b949e" width="20" align="top"> Regras de negócio

| Código | Regra | Resposta em caso de violação |
|:---:|---|:---:|
| RN01 | Paciente e profissional devem existir para criar um agendamento. | `404` |
| RN02 | Toda consulta tem duração fixa de **1 hora**. | — |
| RN03 | Um profissional não pode ter agendamentos `AGENDADO` com intervalos sobrepostos. Ex.: com consulta às 14:00, o horário das 14:30 é recusado e o das 15:00 é aceito. | `409` |
| RN04 | A data do agendamento deve estar no futuro. | `400` |
| RN05 | Todo agendamento é criado com status `AGENDADO`. | — |
| RN06 | Apenas agendamentos `AGENDADO` podem ser cancelados ou concluídos. | `422` |
| RN07 | Ao ser cancelado, o agendamento passa para `CANCELADO` e o horário é liberado. | — |
| RN08 | O CPF do paciente deve ser único. | `409` |

As regras ficam concentradas na camada `service`, o que permite testá-las isoladamente sem subir o servidor HTTP.

---

<a id="decisoes"></a>

## <img src="https://api.iconify.design/lucide/lightbulb.svg?color=%238b949e" width="20" align="top"> Decisões técnicas

| Decisão | Motivo |
|---|---|
| Arquitetura em camadas (controller, service, repository) | Separação clara de responsabilidades e facilidade de teste. |
| Um controller, um service e um repository por recurso | Paciente, profissional e agendamento evoluem de forma independente, sem concentrar rotas e regras em uma única classe. |
| DTOs com `record` | Contratos imutáveis e desacoplamento entre API e entidades JPA. |
| Lombok apenas com `@Getter`, `@Setter` e construtores nas entidades | Evita `@Data`, que gera `equals`, `hashCode` e `toString` problemáticos em relacionamentos JPA. |
| Bean Validation nos DTOs | Rejeita dados inválidos na borda da aplicação, antes de chegar à regra de negócio. |
| `@RestControllerAdvice` centralizado | Tratamento único de exceções, sem exposição de stack trace. |
| Erros no formato `ProblemDetail` (RFC 7807) | Padrão nativo do Spring Framework desde a versão 6 (Spring Boot 3+), reconhecido por clientes HTTP e ferramentas. |
| `@Transactional` na camada de serviço | Verificação de conflito e gravação ocorrem na mesma transação. |
| Cancelamento por mudança de status | Mantém o histórico de agendamentos em vez de excluir registros. |
| Springdoc OpenAPI | Documentação gerada a partir do código, sem manutenção manual. |
| H2 apenas no escopo de teste | Testes rodam sem depender de um PostgreSQL em execução. |
| Perfis do Spring (`dev`) | Separa configurações locais das comuns e prepara o projeto para outros ambientes. |

---

<a id="arquitetura"></a>

## <img src="https://api.iconify.design/lucide/layers.svg?color=%238b949e" width="20" align="top"> Arquitetura

### Camadas

```
Cliente ──► Controller ──► Service ──► Repository ──► PostgreSQL
            HTTP / DTO     Regras      Spring Data JPA
```

<a id="componentes"></a>

### Mapa de componentes

| Recurso | Controller | Service | Repository | Entidade | DTOs |
|---|---|---|---|---|---|
| Paciente | `PacienteController` | `PacienteService` | `PacienteRepository` | `Paciente` | `PacienteRequest`, `PacienteResponse` |
| Profissional | `ProfissionalController` | `ProfissionalService` | `ProfissionalRepository` | `Profissional` | `ProfissionalRequest`, `ProfissionalResponse` |
| Agendamento | `AgendamentoController` | `AgendamentoService` | `AgendamentoRepository` | `Agendamento` | `AgendamentoRequest`, `AgendamentoResponse` |

O `AgendamentoService` consulta o `PacienteRepository` e o `ProfissionalRepository` para validar a RN01 (existência de paciente e profissional).

### Estrutura de pastas

```
src/
├── main/
│   ├── java/br/com/vitoriagblm/clinica/
│   │   ├── ClinicaApplication.java         ← classe principal
│   │   ├── controller/                     ← recebe requisições HTTP
│   │   │   ├── PacienteController.java
│   │   │   ├── ProfissionalController.java
│   │   │   └── AgendamentoController.java
│   │   ├── service/                        ← regras de negócio
│   │   │   ├── PacienteService.java
│   │   │   ├── ProfissionalService.java
│   │   │   └── AgendamentoService.java
│   │   ├── repository/                     ← acesso ao banco
│   │   │   ├── PacienteRepository.java
│   │   │   ├── ProfissionalRepository.java
│   │   │   └── AgendamentoRepository.java
│   │   ├── model/                          ← entidades JPA
│   │   │   ├── Paciente.java
│   │   │   ├── Profissional.java
│   │   │   ├── Agendamento.java
│   │   │   ├── Especialidade.java
│   │   │   └── Status.java
│   │   ├── dto/                            ← objetos de entrada e saída
│   │   │   ├── PacienteRequest.java / PacienteResponse.java
│   │   │   ├── ProfissionalRequest.java / ProfissionalResponse.java
│   │   │   └── AgendamentoRequest.java / AgendamentoResponse.java
│   │   ├── exception/                      ← erros personalizados e handler global
│   │   │   ├── GlobalExceptionHandler.java
│   │   │   ├── RecursoNaoEncontradoException.java
│   │   │   ├── ConflitoHorarioException.java
│   │   │   ├── CpfDuplicadoException.java
│   │   │   └── RegraNegocioException.java
│   │   └── config/                         ← configurações (Swagger, beans)
│   └── resources/
│       ├── application.properties          ← configurações comuns
│       └── application-dev.properties      ← configurações locais (perfil dev)
└── test/java/br/com/vitoriagblm/clinica/   ← testes espelhando a estrutura
```

---

<a id="modelo"></a>

## <img src="https://api.iconify.design/lucide/workflow.svg?color=%238b949e" width="20" align="top"> Modelo de dados

<details>
<summary><strong>Modelo Entidade-Relacionamento</strong></summary>
<br>

```mermaid
erDiagram
    PACIENTE ||--o{ AGENDAMENTO : "tem"
    PROFISSIONAL ||--o{ AGENDAMENTO : "atende"

    PACIENTE {
        bigint id PK
        varchar nome
        varchar cpf UK
        varchar telefone
    }

    PROFISSIONAL {
        bigint id PK
        varchar nome
        varchar especialidade
    }

    AGENDAMENTO {
        bigint id PK
        bigint paciente_id FK
        bigint profissional_id FK
        timestamp data_hora
        varchar status
    }
```

</details>

<details>
<summary><strong>Fluxo de agendamento</strong></summary>
<br>

```mermaid
flowchart TD
    A(["Novo agendamento"]) --> B{"Paciente e profissional<br/>existem?"}
    B -- Não --> E1["404 Not Found"]
    B -- Sim --> C{"Horário livre?"}
    C -- Não --> E2["409 Conflict"]
    C -- Sim --> D[("Salva como AGENDADO")]
    D --> F(["201 Created"])
```

</details>

<details>
<summary><strong>Diagrama de classes (domínio)</strong></summary>
<br>

```mermaid
classDiagram
    class Paciente {
        Long id
        String nome
        String cpf
        String telefone
    }
    class Profissional {
        Long id
        String nome
        Especialidade especialidade
    }
    class Agendamento {
        Long id
        Paciente paciente
        Profissional profissional
        LocalDateTime dataHora
        Status status
        +cancelar()
        +concluir()
    }
    class Especialidade {
        <<enumeration>>
        MEDICO
        PSICOLOGO
        NUTRICIONISTA
        FISIOTERAPEUTA
    }
    class Status {
        <<enumeration>>
        AGENDADO
        CANCELADO
        CONCLUIDO
    }

    Agendamento --> Paciente
    Agendamento --> Profissional
    Agendamento --> Status
    Profissional --> Especialidade
```

</details>

---

<a id="endpoints"></a>

## <img src="https://api.iconify.design/lucide/route.svg?color=%238b949e" width="20" align="top"> Endpoints e contrato de erros

### Rotas

| Método | Rota | Descrição |
|:---:|---|---|
| ![POST](https://img.shields.io/badge/POST-000000?style=flat-square) | `/api/pacientes` | Cadastra um paciente |
| ![GET](https://img.shields.io/badge/GET-000000?style=flat-square) | `/api/pacientes` | Lista os pacientes |
| ![GET](https://img.shields.io/badge/GET-000000?style=flat-square) | `/api/pacientes/{id}` | Busca um paciente |
| ![POST](https://img.shields.io/badge/POST-000000?style=flat-square) | `/api/profissionais` | Cadastra um profissional |
| ![GET](https://img.shields.io/badge/GET-000000?style=flat-square) | `/api/profissionais` | Lista os profissionais |
| ![GET](https://img.shields.io/badge/GET-000000?style=flat-square) | `/api/profissionais/{id}` | Busca um profissional |
| ![POST](https://img.shields.io/badge/POST-000000?style=flat-square) | `/api/agendamentos` | Cria um agendamento |
| ![GET](https://img.shields.io/badge/GET-000000?style=flat-square) | `/api/agendamentos` | Lista os agendamentos |
| ![PATCH](https://img.shields.io/badge/PATCH-000000?style=flat-square) | `/api/agendamentos/{id}/cancelar` | Cancela um agendamento |
| ![PATCH](https://img.shields.io/badge/PATCH-000000?style=flat-square) | `/api/agendamentos/{id}/concluir` | Conclui um agendamento |

### Exemplo: cadastrar paciente

`POST /api/pacientes`

Requisição:

```json
{
  "nome": "Maria Silva",
  "cpf": "123.456.789-00",
  "telefone": "+55 (41) 99999-9999"
}
```

Resposta `201 Created`:

```json
{
  "id": 1,
  "nome": "Maria Silva",
  "cpf": "123.456.789-00",
  "telefone": "+55 (41) 99999-9999"
}
```

### Exemplo: cadastrar profissional

`POST /api/profissionais`

Requisição:

```json
{
  "nome": "João Souza",
  "especialidade": "PSICOLOGO"
}
```

Resposta `201 Created`:

```json
{
  "id": 1,
  "nome": "João Souza",
  "especialidade": "PSICOLOGO"
}
```

### Exemplo: criar agendamento

`POST /api/agendamentos`

Requisição:

```json
{
  "pacienteId": 1,
  "profissionalId": 1,
  "dataHora": "2026-12-20T14:00:00"
}
```

Resposta `201 Created`:

```json
{
  "id": 1,
  "paciente": "Maria Silva",
  "profissional": "João Souza",
  "especialidade": "PSICOLOGO",
  "dataHora": "2026-12-20T14:00:00",
  "dataHoraFim": "2026-12-20T15:00:00",
  "status": "AGENDADO"
}
```

### Contrato de erros

Todos os erros seguem o formato `ProblemDetail` (RFC 7807):

```json
{
  "type": "about:blank",
  "title": "Conflict",
  "status": 409,
  "detail": "O profissional já possui um agendamento entre 14:00 e 15:00.",
  "instance": "/api/agendamentos"
}
```

| Status | Situação |
|:---:|---|
| `201` | Recurso criado |
| `400` | Dados inválidos ou ausentes |
| `404` | Paciente, profissional ou agendamento não encontrado |
| `409` | Conflito de horário ou CPF já cadastrado |
| `422` | Operação não permitida para o status atual do agendamento |

---

<a id="executar"></a>

## <img src="https://api.iconify.design/lucide/play.svg?color=%238b949e" width="20" align="top"> Como executar

### Pré-requisitos

- Java 17
- Maven 3.8+
- PostgreSQL

### Instalação

```bash
git clone https://github.com/vitoriagblima/clinica-agendamentos.git
cd clinica-agendamentos
```

### Configuração

As configurações são divididas em dois arquivos, usando os **perfis do Spring**:

| Arquivo | Conteúdo |
|---|---|
| `application.properties` | Configurações comuns a qualquer ambiente e o perfil ativo |
| `application-dev.properties` | Configurações do ambiente local: conexão com o banco e opções de depuração |

O perfil `dev` é ativado por padrão em `application.properties`:

```properties
spring.application.name=clinica
spring.profiles.active=dev

springdoc.swagger-ui.path=/swagger-ui.html
management.endpoints.web.exposure.include=health
```

Crie o banco `clinica` no PostgreSQL e ajuste as credenciais em `application-dev.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/clinica
spring.datasource.username=postgres
spring.datasource.password=sua_senha

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
```

Essa separação permite criar outros perfis no futuro, como `application-prod.properties`, sem alterar o código nem as configurações de desenvolvimento.

### Comandos

| Comando | Descrição |
|---|---|
| `mvn spring-boot:run` | Inicia a aplicação em `http://localhost:8080` |
| `mvn test` | Executa os testes |
| `mvn clean package` | Gera o `.jar` em `target/` |

---

<a id="limitacoes"></a>

## <img src="https://api.iconify.design/lucide/triangle-alert.svg?color=%238b949e" width="20" align="top"> Limitações conhecidas

Pontos conscientemente fora do escopo desta versão:

- Não há autenticação nem controle de acesso.
- O schema é gerado pelo Hibernate (`ddl-auto=update`), adequado apenas para desenvolvimento.
- A verificação de conflito não trata requisições simultâneas para o mesmo horário.
- Não há validação de horário de funcionamento da clínica.
- As listagens não são paginadas e retornam todos os registros.

> **Nota:** este é um projeto de estudo em evolução contínua. À medida que avanço nos estudos e aprofundo novos conceitos, essas limitações serão tratadas e o projeto será aprimorado.
>
> Cada melhoria é registrada como uma [issue](https://github.com/vitoriagblima/clinica-agendamentos/issues), desenvolvida em uma branch própria e integrada por meio de commits descritivos, mantendo o histórico de evolução rastreável.

---

<a id="licenca"></a>

## <img src="https://api.iconify.design/lucide/file-text.svg?color=%238b949e" width="20" align="top"> Licença

Distribuído sob a licença MIT. Consulte o arquivo [LICENSE](LICENSE).

---

<p>
  <strong>Vitória Gabriela da Silva Lima</strong> — Estudante de Ciência da Computação
  <br><br>
  <a href="https://www.linkedin.com/in/vitoriagblima/"><img src="https://img.shields.io/badge/LinkedIn-000000?style=for-the-badge&logo=linkedin&logoColor=white&labelColor=000000" alt="LinkedIn"></a>
  <a href="https://github.com/vitoriagblima"><img src="https://img.shields.io/badge/GitHub-000000?style=for-the-badge&logo=github&logoColor=white&labelColor=000000" alt="GitHub"></a>
  <a href="mailto:vitoriagblm@gmail.com"><img src="https://img.shields.io/badge/E--mail-000000?style=for-the-badge&logo=gmail&logoColor=white&labelColor=000000" alt="E-mail"></a>
</p>