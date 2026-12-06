# Sistema de Chamados TI — UNINOVE

## Sobre o projeto

Sistema web de gerenciamento de chamados de suporte técnico, desenvolvido como projeto acadêmico para a UNINOVE.

O projeto tem como objetivo centralizar, organizar e facilitar a comunicação entre alunos e técnicos de TI, permitindo o registro, atendimento e acompanhamento de solicitações de suporte.

## Funcionalidades

### Perfil do aluno

- Autenticação no sistema.
- Painel individual de acompanhamento.
- Abertura de chamados de suporte técnico.
- Consulta de chamados e seus respectivos status.
- Visualização do histórico de atendimentos.
- Comunicação com o técnico por meio de chat integrado.
- Notificações de mensagens não lidas.
- Solicitação de reabertura de chamados finalizados.

### Perfil do técnico

- Painel de gerenciamento de chamados.
- Visualização da fila de atendimento.
- Atribuição de chamados.
- Definição de prioridades.
- Controle de SLA.
- Registro de tramitações.
- Pausa e retomada de atendimentos.
- Comunicação com o aluno por meio de chat integrado.
- Finalização de chamados com registro da solução.
- Aprovação ou recusa de solicitações de reabertura.
- Consulta ao histórico de atendimentos.

## Controle de SLA

O sistema possui controle de prazo de atendimento de acordo com a prioridade definida pelo técnico:

| Prioridade | Prazo |
|------------|-------|
| Alta       | 4 horas |
| Média      | 6 horas |
| Baixa      | 8 horas |

A contagem considera o horário de atendimento das 08h às 17h e é pausada quando o chamado é colocado em espera ou está fora desse horário.

## Tecnologias utilizadas

- Java 21
- Spring Boot
- Spring MVC
- Spring Data JPA
- Hibernate
- Spring Security
- Thymeleaf
- HTML5
- CSS3
- JavaScript
- Maven
- H2 Database
- PostgreSQL
- Docker
- Git e GitHub
- Render

## Arquitetura do sistema

O projeto utiliza o padrão arquitetural MVC (Model-View-Controller), com separação de responsabilidades entre as camadas da aplicação.

- Model: entidades e representação dos dados.
- View: interfaces e páginas do sistema.
- Controller: processamento das requisições e regras de atendimento.
- Repository: comunicação com o banco de dados.
- Config: configurações da aplicação e segurança.
- Util: funções auxiliares, incluindo controle de SLA e data e hora.

## Banco de dados

O sistema utiliza dois ambientes de armazenamento:

- H2: banco de dados persistente em arquivo, utilizado no ambiente local de desenvolvimento.
- PostgreSQL: banco de dados utilizado no ambiente online, hospedado na plataforma Render.

A persistência dos dados é realizada por meio do Spring Data JPA e Hibernate.

### Principais entidades

- Usuario
- Chamado
- Tramitacao
- MensagemChat
- SolicitacaoReabertura

## Segurança

O sistema possui mecanismos de segurança, incluindo:

- Autenticação por e-mail e senha.
- Armazenamento de senhas utilizando hash BCrypt.
- Controle de acesso por perfil.
- Validação de permissões de acesso aos chamados.
- Gerenciamento de sessões.
- Proteção contra ataques CSRF.

## Modelagem UML

A documentação do projeto está disponível na pasta [Diagramas-UML](./Diagramas-UML).

- Diagrama de Casos de Uso.
- Diagrama de Classes.

Os diagramas estão disponíveis em PDF e no formato editável Draw.io.

## Hospedagem

A aplicação está hospedada na plataforma Render, utilizando Docker e PostgreSQL.

O processo de publicação está integrado ao GitHub, permitindo a implantação automática das atualizações realizadas no repositório.

## Acesso ao sistema

https://sistema-chamados-uninove.onrender.com

A aplicação utiliza uma hospedagem gratuita, portanto o primeiro acesso após um período de inatividade pode apresentar um tempo maior de carregamento.

## Desenvolvimento

O desenvolvimento foi realizado de forma incremental, utilizando Git e GitHub para controle de versão, acompanhamento das alterações e documentação da evolução do projeto.

## Finalidade acadêmica

Este sistema foi desenvolvido para fins acadêmicos, aplicando conhecimentos de programação orientada a objetos, modelagem UML, banco de dados, desenvolvimento web e integração entre tecnologias.

Projeto acadêmico — UNINOVE — 2026.
