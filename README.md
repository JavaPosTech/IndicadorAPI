<div align="center"> <br>
  <img align="center" alt="indicadorapi-spring" height="150" width="150" src="https://cdn.jsdelivr.net/gh/devicons/devicon@latest/icons/spring/spring-original.svg" />
</div>

<br>

<div align="center">
  Microsserviço do Zelo, projeto do Hackathon da Fase 5 da Pós-Graduação em Arquitetura e Desenvolvimento em Java da FIAP (turma 12ADJT). A IndicadorAPI é o olhar da gestão: acompanha os eventos das jornadas e calcula quantas pacientes estão dentro dos prazos legais e em qual etapa a rede está travando, sem nunca receber nome nem documento de ninguém.
</div>

<br> <br>

## 🚀 Ferramentas Utilizadas

* 🌶️ Lombok

* 📜 Log4j2

* 📊 JaCoCo

* 🛫 Flyway

* ☕️ Java 21

* 🧪 JUnit 5

* 🔧 Gradle 9.8.0

* 🐘 PostgreSQL 18

* 🐳 Docker Compose

* 🟢 Spring Boot 4.1.1

* 📘 Swagger (springdoc 3.1.0)

<br>

## 🎯 Objetivo

O Zelo acompanha cada paciente do SUS desde o exame alterado até o início do tratamento do câncer, contando os prazos da Lei dos 30 dias e da Lei dos 60 dias. A IndicadorAPI transforma os eventos publicados pela [JornadaAPI](https://github.com/JavaPosTech/JornadaAPI) em números que a gestão municipal consegue usar.

* **Acompanha** os eventos do tópico `jornadas.eventos` e atualiza as projeções a cada mudança (CQRS)

* **Calcula** o cumprimento da Lei dos 30 dias e da Lei dos 60 dias por município, unidade e período

* **Mostra** o gargalo da rede: o tempo mediano de cada etapa e os achados críticos sem conduta há mais de 7 dias

* **Protege** os dados: as tabelas guardam só IDs, datas, município e unidade, nunca nome, CNS ou CPF

<br>

## 📌 Status do Projeto

Este repositório está na base, criada a partir da LaudoAPI como primeira parte do **ZEL-41**: Gradle, Docker Compose, CI, log4j2, conexão com o banco, Swagger, tratamento de erros e as classes base dos testes. As tabelas de projeção, o domínio e os endpoints chegam com as tarefas do plano de trabalho:

| Etapa | Tarefas | Resultado |
|---|---|---|
| 1. Base e projeções | ZEL-41 a ZEL-45 | Os indicadores dos prazos legais e dos gargalos ficam disponíveis e são atualizados a cada evento das jornadas |
| 2. Observabilidade e fechamento | ZEL-46 a ZEL-50 | A gestão enxerga os números em painéis, e o grupo enxerga cada laudo atravessando os serviços |

<br>

## 🔎 Como Funciona

O Zelo é formado por cinco microsserviços que conversam por eventos no Apache Kafka. A IndicadorAPI só lê eventos e nunca escreve no fluxo das jornadas:

```
JornadaAPI ──► Kafka (jornadas.eventos) ──► IndicadorAPI ──► Indicadores em JSON e painel do Grafana
                                            (projeções
                                             CQRS)
```

| Indicador | Para que serve |
|---|---|
| 📅 **% de diagnósticos em até 30 dias** | Cumprimento da Lei 13.896/2019 por município e unidade |
| 💊 **% de tratamentos iniciados em até 60 dias** | Cumprimento da Lei 12.732/2012 |
| ⏱️ **Tempo mediano por etapa** | Mostra o gargalo: a etapa onde as jornadas ficam mais tempo paradas |
| 📥 **Achados críticos sem conduta há mais de 7 dias** | Mede os laudos que ficaram parados na UBS |
| 🔍 **Jornadas em perda de seguimento** | Orienta a busca ativa das pacientes |

A IndicadorAPI usa o mesmo Kafka da LaudoAPI (container `zelo-kafka`), por isso o Docker Compose deste repositório sobe só o PostgreSQL.

<br>

## ⚙️ Pré-requisitos

* JDK 21 instalada

* Docker com Docker Compose

* A [LaudoAPI](https://github.com/JavaPosTech/LaudoAPI) e a [JornadaAPI](https://github.com/JavaPosTech/JornadaAPI) rodando, para ter o Kafka do Zelo e eventos reais a partir das tarefas de mensageria

<br>

## 🔐 Variáveis de Ambiente

Copie o `.env.example` para `.env` antes de subir o Docker Compose. A API usa os mesmos valores como padrão, então roda sem configuração extra na máquina local.

| Variável | Descrição |
|---|---|
| `DATABASE_IP` | Endereço do PostgreSQL visto pela API (`localhost` fora do Docker) |
| `DATABASE_PORT` | Porta do PostgreSQL publicada pelo Docker Compose (`8753`) |
| `DATABASE_NAME` | Banco da API (`indicadorapi`). O banco de testes, `indicadorapi_test`, é criado junto |
| `DATABASE_USER` | Usuário do PostgreSQL |
| `DATABASE_PASSWORD` | Senha do PostgreSQL |

<br>

## ▶️ Como Executar

```bash
# Cria o arquivo de variáveis a partir do exemplo
cp .env.example .env

# Sobe o PostgreSQL
docker compose up -d

# Roda a API no perfil de desenvolvimento (porta 9104)
./gradlew bootRun --args="--spring.profiles.active=dev"
```

Com a API rodando, o Swagger fica em http://localhost:9104/swagger-ui/index.html e a saúde da API em http://localhost:9104/actuator/health.

<br>

## 🧪 Testes e Build

Os testes sobem o contexto completo do Spring contra o PostgreSQL do Docker Compose, no banco `indicadorapi_test`, e desfazem cada alteração no fim. As classes base (`AbstractTest`, `AbstractControllerTest` e `TestDataBaseConfig`) já estão prontas, e o `IndicadorAPIApplicationTest` confere que a API sobe e responde no `/actuator/health`.

```bash
# Roda os testes e gera o relatório do JaCoCo
./gradlew test

# Gera o build completo, com testes
./gradlew build
```

<br>

## 🐳 Docker

| Serviço | Porta | Para que serve |
|---|---|---|
| 🐘 **postgres** | 8753 | Banco da IndicadorAPI, no schema `indicador` |
| 📈 **indicadorapi** | 9104 | A API empacotada, só com o perfil `api` |

```bash
# Constrói a imagem e sobe a API junto com o PostgreSQL
docker compose --profile api up -d --build

# Para tudo
docker compose --profile api down
```

<br>

## 🤖 Integração Contínua

| Workflow | Gatilho | O que faz |
|---|---|---|
| `workflow.yml` | Pull Request e push na `main` | Sobe um PostgreSQL, roda `./gradlew build` e falha se algum teste quebrar |

<br>

## 🔌 API

Endpoints previstos no plano de trabalho, com a tarefa que entrega cada um:

| Método | Rota | O que faz | Tarefa |
|---|---|---|---|
| `GET` | `/v1/indicadores/gargalos` | Tempo mediano de cada etapa da jornada | ZEL-44 |
| `GET` | `/v1/indicadores/prazos-legais` | Cumprimento dos 30 e 60 dias por município, unidade e período | ZEL-41 e ZEL-43 |
| `POST` | `/v1/demo/massa-sintetica` | Só no perfil de demonstração: gera jornadas fictícias | ZEL-45 |
| `POST` | `/v1/admin/projecoes/reconstruir` | Apaga as projeções e as recria relendo o tópico | ZEL-49 |

<br>

## 🏛️ Arquitetura

A API segue a Clean Architecture no mesmo padrão da LaudoAPI e do projeto da Fase 2. O `core` guarda as regras de negócio em Java puro, e a `infra` guarda tudo o que depende de framework.

* **core/domain:** entidades de domínio com as validações de negócio

* **core/usecase:** um caso de uso por ação, com o método `executar`

* **core/gateway:** interfaces que o caso de uso usa para buscar e gravar dados

* **core/controller:** fachada que reúne os casos de uso de um recurso

* **infra/controller:** controllers REST, requests com Bean Validation e Swagger

* **infra/adapter:** entidades JPA, repositórios, implementação dos gateways e mappers

* **infra/config:** criação dos casos de uso como beans, banco e Swagger

Para um endpoint novo, siga o `POST /v1/laudos` da LaudoAPI como modelo e o passo a passo do [README dela](https://github.com/JavaPosTech/LaudoAPI#readme).

<br>

## 🗺️ Plano de Trabalho

O arquivo [`Plano de Trabalho - IndicadorAPI.pdf`](Plano%20de%20Trabalho%20-%20IndicadorAPI.pdf) traz as duas etapas da API, as cinco tarefas de cada etapa, quem faz cada uma e o critério para considerar a etapa concluída.

<br>

## 📁 Estrutura

```
src/main/java/br/com/fiap/indicadorapi
├── IndicadorAPIApplication.java   # Classe de inicialização
└── infra
    ├── config                     # Banco e Swagger
    └── handler                    # Tratamento global de erros
```

Os pacotes do `core` e os demais da `infra` são criados pelas tarefas, no mesmo padrão da LaudoAPI.
