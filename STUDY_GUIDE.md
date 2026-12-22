# Guia de estudo — Spring Boot

## O que é

Spring Boot é uma forma opinativa de montar aplicações Spring executáveis com pouca configuração manual. Ele combina auto-configuração, dependências pré-selecionadas (*starters*) e um servidor web embutido, entre outros recursos.

Uma analogia: o Spring Framework é uma caixa de ferramentas ampla; Spring Boot é como receber uma oficina já montada com as ferramentas comuns organizadas. Você ainda escolhe e escreve as regras do seu sistema, mas não precisa conectar cada peça de infraestrutura à mão.

## Para que serve

É usado para APIs HTTP, aplicações web e serviços de backend que precisam de integrações maduras com bancos, mensageria, segurança, observabilidade e ecossistema Java. A auto-configuração reduz o trabalho inicial; a aplicação continua podendo ser configurada explicitamente quando o projeto exige isso.

Neste exemplo, o Spring Boot inicia um servidor web, transforma JSON em objetos Java, valida os dados, conecta o repositório ao H2 e expõe o health check. Com `springdoc-openapi`, também gera a especificação OpenAPI e a interface Swagger UI para explorar e testar as rotas.

## Tradeoffs: Spring Boot, NestJS/Node.js e Go

| Aspecto | Spring Boot (Java) | NestJS / Node.js | Go |
|---|---|---|---|
| Modelo comum | Framework amplo com injeção de dependências e integração Spring | Framework TypeScript estruturado, com módulos e injeção de dependências | Linguagem compilada com biblioteca padrão forte; frameworks geralmente menores |
| Ecossistema | Muito amplo para aplicações corporativas, dados, segurança e mensageria | Forte em APIs TypeScript e equipes que compartilham linguagem com frontend | Bom para serviços enxutos, ferramentas de infraestrutura e deploys simples |
| Organização | Convenções e abstrações claras, mas muitos conceitos e dependências para aprender | Estrutura explícita familiar para quem conhece TypeScript, com decoradores e módulos | Menos abstração por padrão; a equipe define mais da arquitetura |
| Tradeoff | Pode ter maior consumo e inicialização que serviços mais enxutos; oferece integrações maduras | O event loop favorece I/O; CPU-bound exige cuidado com concorrência e workers | Simplicidade e concorrência eficientes, mas ecossistema de abstrações empresariais menos abrangente em algumas áreas |
| Bom encaixe | Serviços de negócio com integrações e ciclo de vida corporativo | APIs TypeScript com arquitetura modular | Serviços pequenos, infraestrutura e cenários em que simplicidade operacional importa |

Não há vencedor universal: volume, latência, perfil da equipe, integrações e operação pesam mais do que uma comparação isolada. Este projeto não mede desempenho; demonstra estrutura e fluxo de dados. NestJS/Node.js e Go são referências de comparação, não pressupostos sobre o seu domínio.

## Como o projeto está organizado

Se encontrar uma anotação Java ou termos como `mvnw`, `Jakarta` e `JPA`, consulte o [dicionário de sintaxe e conceitos](STUDY_DICTIONARY.md). Ele explica as palavras usadas no código sem repetir comentários em cada arquivo.

```text
src/main/java/com/example/foxrescue/
├── FoxRescueApplication.java
├── fox/
│   ├── api/FoxController.java
│   ├── domain/Fox.java, FoxSpecies.java, RescueStatus.java
│   ├── dto/CreateFoxRequest.java, FoxResponse.java
│   ├── repository/FoxRepository.java
│   └── service/FoxService.java
└── shared/
    ├── ApiError.java
    ├── ApiExceptionHandler.java
    └── ResourceNotFoundException.java
```

- **Controller (`fox/api`)** traduz HTTP em chamadas da aplicação e devolve status HTTP. Ele não contém regras de persistência.
- **DTOs (`fox/dto`)** são os contratos da API. O request é validado na borda; a response não expõe diretamente a entidade do banco. Separá-los permite evoluir API e banco sem acoplar os dois contratos.
- **Domínio (`fox/domain`)** contém a entidade JPA e os enums. `Fox` representa o estado persistido; enums evitam gravar valores de espécie/status arbitrários.
- **Service (`fox/service`)** coordena as operações e define os limites transacionais. É o lugar adequado para adicionar regras do caso de uso.
- **Repository (`fox/repository`)** declara o acesso aos dados. Spring Data JPA fornece a implementação em tempo de execução.
- **Tratamento compartilhado (`shared`)** converte falhas conhecidas em um formato de erro estável, em vez de espalhar a montagem de respostas pelos controllers.
- **Configuração (`src/main/resources/application.properties`)** externaliza porta e conexão com placeholders de ambiente. O H2 em memória simplifica o estudo; os dados somem quando a aplicação encerra.
- **Actuator** expõe apenas `/actuator/health`, reduzindo a exposição de endpoints administrativos.
- **springdoc-openapi / Swagger UI** gera a documentação OpenAPI a partir dos controllers e modelos e a disponibiliza em `/docs` para explorar e enviar requisições durante o desenvolvimento.
- **Teste de integração (`src/test/.../FoxControllerIntegrationTest.java`)** percorre HTTP, validação, serviço, repositório e banco H2 juntos.

O `pom.xml` deixa o Spring Boot gerenciar versões compatíveis das dependências. Isso reduz conflitos e torna atualizações mais previsíveis. `spring.jpa.hibernate.ddl-auto=update` serve para este exemplo local; em sistemas de produção, prefira migrações versionadas (por exemplo, Flyway ou Liquibase) para controlar mudanças de esquema.

## Tecnologias e ferramentas além do Spring Boot

Spring Boot facilita a configuração e a inicialização, mas o projeto combina outras peças especializadas:

| Tecnologia | O que faz aqui | Como se relaciona com Spring Boot |
|---|---|---|
| Spring Framework e Spring MVC | Gerenciam componentes e atendem rotas HTTP como `GET` e `POST`. | São a base da aplicação web; o starter Web MVC inclui/configura o necessário para começar. |
| Spring Data JPA | Fornece a abstração de repository usada por `FoxRepository`. | Integra operações de persistência ao contexto Spring. |
| Jakarta Persistence (JPA) | Define a API e as anotações de mapeamento (`@Entity`, `@Id`, `@Column`). | É o contrato de persistência usado pelo projeto, não outro framework web. |
| Hibernate ORM | Implementa o mapeamento JPA e executa as operações com o banco. | É a implementação incluída com a configuração de Spring Data JPA deste projeto. |
| Jakarta Validation | Define as restrições de entrada (`@NotBlank`, `@Min`, `@Max`) e `@Valid`. | Spring MVC aciona a validação do DTO durante o processamento do request. |
| Jakarta Servlet | API do ambiente HTTP Servlet; o handler usa `HttpServletRequest` para ler o caminho pedido. | Spring MVC tradicional é executado sobre um ambiente Servlet. |
| H2 | Banco SQL em memória usado localmente. | O Boot configura a conexão a partir das dependências e propriedades. Os dados são temporários. |
| Spring Boot Actuator | Disponibiliza informações operacionais, como o health check. | O projeto expõe somente `/actuator/health`. |
| springdoc-openapi e Swagger UI | Geram uma especificação OpenAPI e uma página interativa da API. | A documentação fica em `/docs`; a especificação JSON, em `/v3/api-docs`. |
| Apache Maven | Compila, roda testes, resolve dependências e empacota o projeto. | É a ferramenta de build declarada por `pom.xml`; não é um framework da aplicação. |
| Maven Wrapper (`mvnw` / `mvnw.cmd`) | Executa a versão de Maven configurada pelo repositório, baixando-a se preciso. | Permite usar Maven sem instalação global; ainda exige JDK. No PowerShell, o script é `.\mvnw.cmd`. |
| JUnit Jupiter e Spring MockMvc | Executam testes e simulam chamadas HTTP aos endpoints. | Os starters de teste do projeto fornecem as integrações; os testes não precisam iniciar um servidor real. |

**Jakarta** merece uma distinção: é o nome atual da família de especificações Java empresarial e também aparece no prefixo dos pacotes (`jakarta.persistence`, `jakarta.validation`, `jakarta.servlet`). Não é um framework único. Cada especificação define contratos; bibliotecas como Hibernate fornecem implementações. Para o histórico de imports, APIs antigas de Java EE usavam em geral o prefixo `javax.*`; este projeto usa os pacotes `jakarta.*`.

Maven, Maven Wrapper, JDK e framework também são coisas diferentes: o **JDK** fornece ferramentas Java como `java` e `javac`; o **Maven** executa o build; o **Wrapper** escolhe/obtém a versão do Maven do projeto; e **Spring Boot** é parte da pilha usada para construir e iniciar a aplicação.

## Comandos

Com JDK 17+ e internet na primeira execução:

```powershell
.\mvnw.cmd test
.\mvnw.cmd spring-boot:run
.\mvnw.cmd package
```

## Desafios progressivos

1. Adicione `PATCH /api/foxes/{id}/status` para avançar o estado de cuidado e teste transições inválidas.
2. Crie busca paginada por espécie usando `Pageable` do Spring Data, sem carregar a tabela inteira.
3. Persista resgates num PostgreSQL local e substitua `ddl-auto=update` por migrações versionadas.
4. Adicione um teste unitário do serviço com o repositório isolado e compare com o teste de integração existente.

## Fontes oficiais consultadas

- [Spring Boot](https://spring.io/projects/spring-boot) — página do projeto e versão estável indicada.
- [Requisitos do sistema](https://docs.spring.io/spring-boot/system-requirements.html) — Java e ferramentas de build.
- [Sistemas de build e starters](https://docs.spring.io/spring-boot/reference/using/build-systems.html) — dependências gerenciadas pelo Boot.
- [Aplicações Servlet](https://docs.spring.io/spring-boot/reference/web/servlet.html) — Spring MVC e `@RestController`.
- [SQL e bancos embutidos](https://docs.spring.io/spring-boot/reference/data/sql.html) — auto-configuração de H2.
- [Actuator por HTTP](https://docs.spring.io/spring-boot/reference/actuator/monitoring.html) — exposição de endpoints.
- [Validação no Spring MVC](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-controller/ann-validation.html) — validação de `@RequestBody`.
- [Testes Spring Boot](https://docs.spring.io/spring-boot/reference/testing/spring-boot-applications.html) — contexto e teste web.
- [Apache Maven — guia inicial](https://maven.apache.org/guides/getting-started/index.html) — builds, dependências e plugins.
- [Apache Maven Wrapper](https://maven.apache.org/tools/wrapper/) — scripts `mvnw` e escolha da versão do Maven.
- [Jakarta EE — especificações](https://jakarta.ee/specifications/) — APIs padronizadas usadas por persistência, validação e Servlet.
- [Spring Initializr](https://start.spring.io/) — scaffold Maven/Java usado como referência para a estrutura e os nomes das dependências do Boot 4.

Na data desta consulta, a página oficial do projeto indica Spring Boot 4.2.1. A página de requisitos consultada identifica Java 17+ e Maven 3.6.3+ para a linha 4.2; o scaffold Maven foi gerado com o wrapper 3.10.2. O código compila para Java 17, e o ambiente de criação tem JDK 25.
