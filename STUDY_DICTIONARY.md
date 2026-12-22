# Dicionario de sintaxe e conceitos do projeto

Este arquivo explica as anotacoes, palavras e convencoes que aparecem no codigo. Ele complementa o [guia de estudo](STUDY_GUIDE.md): consulte aqui quando encontrar um termo e volte ao guia para entender a arquitetura completa.

## Como ler a sintaxe Java

- **Anotacao**: uma instrucao declarativa escrita com `@`, colocada antes de uma classe, metodo ou parametro. O Spring ou outra biblioteca le essa informacao e aplica um comportamento. A anotacao nao executa a operacao sozinha; o framework a interpreta.
- **Import**: `import jakarta.validation.Valid;` informa de qual pacote vem um tipo usado no arquivo.
- **Tipo**: nomes como `FoxService`, `Long` e `List<FoxResponse>` dizem que tipo de objeto uma variavel, parametro ou retorno representa.
- **Generics (`<...>`)**: `List<FoxResponse>` e `JpaRepository<Fox, Long>` especificam os tipos que uma colecao ou abstracao trabalha. No repository, `Fox` e a entidade e `Long` e o tipo do identificador.
- **`record`**: forma concisa do Java para declarar um tipo de dados com campos e metodos de acesso gerados automaticamente, como `CreateFoxRequest`.
- **Construtor**: metodo especial chamado ao criar um objeto. O construtor de `FoxController` recebe o servico de que precisa; o Spring fornece essa dependencia.
- **`return`**: devolve o resultado de um metodo. Por exemplo, o controller retorna uma resposta que o Spring converte em HTTP.

## Aplicacao e injecao de dependencias

| Sintaxe | Significado neste projeto |
|---|---|
| `@SpringBootApplication` | Marca a classe de entrada e habilita a configuracao principal do Spring Boot, incluindo auto-configuracao e busca de componentes abaixo do pacote da aplicacao. |
| `SpringApplication.run(...)` | Inicia o contexto Spring e a aplicacao, incluindo o servidor web quando as dependencias web estao presentes. |
| *Bean* | Objeto criado, configurado e gerenciado pelo contexto Spring. Controller, service e repository sao exemplos. |
| Injecao de dependencias | O Spring fornece um objeto de que outra classe precisa, em vez de a classe criar essa dependencia por conta propria. O construtor de `FoxController` demonstra injecao por construtor. |
| `@Service` | Registra a classe como componente da camada de servico e candidata a ser gerenciada pelo Spring. |
| `@Autowired` | Pede ao Spring que forneca uma dependencia. No teste, aparece em um campo `MockMvc`; em codigo de aplicacao, injecao por construtor costuma deixar as dependencias mais explicitas. |

## Spring MVC e HTTP

| Sintaxe | Significado neste projeto |
|---|---|
| `@RestController` | Declara um controller REST. E uma combinacao de `@Controller` com `@ResponseBody`: os retornos dos metodos viram o corpo da resposta, em geral JSON, em vez de uma pagina HTML. |
| `@RequestMapping("/api/foxes")` | Define o caminho base associado ao controller. |
| `@GetMapping` | Associa um metodo a requisicoes HTTP `GET`. Aqui lista raposas. |
| `@PostMapping` | Associa um metodo a requisicoes HTTP `POST`. Aqui cria uma raposa. |
| `@PathVariable Long id` | Le um valor que faz parte do caminho, como `42` em `/api/foxes/42`, e converte-o para `Long`. |
| `@RequestBody` | Le o corpo HTTP e converte o JSON para o objeto Java indicado pelo parametro. |
| `ResponseEntity<T>` | Representa uma resposta HTTP controlavel: status, cabecalhos e corpo. `ResponseEntity.created(...).body(...)` responde `201 Created`, define `Location` e envia o objeto criado. |
| `URI.create(...)` | Constroi o endereco usado no cabecalho `Location` da resposta de criacao. |
| `@RestControllerAdvice` | Aplica tratamento compartilhado de excecoes a controllers REST. |
| `@ExceptionHandler(Tipo.class)` | Associa um metodo ao tratamento de uma excecao especifica, como validacao invalida ou recurso inexistente. |

Uma leitura do fluxo de `POST /api/foxes`: Spring MVC encontra `@PostMapping`; transforma o JSON em `CreateFoxRequest`; `@Valid` verifica suas regras; o controller chama `FoxService`; e a resposta e convertida em HTTP/JSON. A anotacao de rota lembra os decorators do NestJS, mas as APIs e o ciclo de vida por tras delas sao os do Spring.

## Validacao de entrada (Jakarta Validation)

`@Valid`, `@NotBlank` e as anotacoes de limite abaixo pertencem a APIs Jakarta Validation. O Spring MVC integra essa validacao ao processamento do request.

| Sintaxe | Regra |
|---|---|
| `@Valid` | Solicita a validacao do objeto associado ao parametro, usando as restricoes declaradas nele. |
| `@NotBlank` | Texto obrigatorio e com pelo menos um caractere que nao seja espaco em branco. |
| `@NotNull` | O valor nao pode ser `null`; diferente de `@NotBlank`, nao e uma regra especifica para texto. |
| `@Size(max = 80)` | Limita o tamanho de uma string ou colecao. |
| `@Min(0)` / `@Max(480)` | Define limites numericos inclusivos. |
| `message = "..."` | Texto usado para descrever a falha daquela restricao. |

Se a validacao do request falhar, Spring MVC gera uma excecao de argumento invalido; `ApiExceptionHandler` a converte para o formato de erro da API.

## Persistencia: Jakarta Persistence, JPA e Hibernate

- **Jakarta** e o nome atual da familia de especificacoes e APIs padronizadas para Java empresarial; nao e, por si so, um framework usado para construir esta API.
- **Jakarta Persistence (JPA)** e a especificacao/API de persistencia objeto-relacional. O codigo usa anotacoes `jakarta.persistence.*`.
- **Hibernate ORM** e a implementacao que o projeto usa por baixo do Spring Data JPA para mapear objetos Java para tabelas e executar persistencia.
- **Spring Data JPA** integra repositories ao Spring e reduz codigo repetitivo de acesso aos dados. O projeto o recebe pelo starter `spring-boot-starter-data-jpa`.

| Sintaxe | Significado neste projeto |
|---|---|
| `@Entity` | Marca uma classe como entidade persistida. |
| `@Table(name = "...")` | Define o nome da tabela correspondente. |
| `@Id` | Marca o identificador da entidade. |
| `@GeneratedValue(strategy = GenerationType.IDENTITY)` | Pede ao banco que gere o identificador usando identidade/auto incremento. |
| `@Column(...)` | Configura a coluna, por exemplo nome, nulabilidade ou tamanho. |
| `@Enumerated(EnumType.STRING)` | Persiste um enum pelo nome textual, como `RED`, em vez da posicao numerica. |
| `JpaRepository<Fox, Long>` | Repository Spring Data para a entidade `Fox` com chave `Long`. Fornece operacoes como `save`, `findAll` e `findById` sem implementacao manual nesta aplicacao. |
| `Optional<Fox>` | Representa um resultado que pode estar presente ou ausente; `findById` usa esse tipo quando nao se sabe se o registro existe. |
| `@Transactional` | Executa o metodo dentro de uma transacao, unidade de trabalho que agrupa operacoes de banco. |
| `@Transactional(readOnly = true)` | Indica que o metodo e de leitura; e uma informacao util ao gerenciamento transacional, nao uma garantia universal de que nenhuma escrita seja possivel. |

O construtor sem argumentos protegido de `Fox` e necessario para que o provedor JPA consiga reconstruir a entidade a partir dos dados persistidos. H2 e o banco usado pelo projeto; como esta configurado em memoria, os dados nao sobrevivem ao encerramento da aplicacao.

## Maven, Maven Wrapper e `pom.xml`

**Apache Maven** e uma ferramenta de build e gerenciamento de dependencias. Ela compila, executa testes e empacota a aplicacao, alem de baixar bibliotecas. `mvn` e o comando usado quando Maven esta instalado e disponivel no `PATH`.

**Maven Wrapper** e o conjunto de scripts e configuracao versionado junto do projeto. `mvnw` (Unix/macOS) e `mvnw.cmd` (Windows) usam a versao de Maven fixada em `.mvn/wrapper/maven-wrapper.properties`; se necessario, baixam essa versao. Assim, nao e preciso instalar Maven globalmente para executar os comandos do projeto.

No PowerShell, use:

```powershell
.\mvnw.cmd test
.\mvnw.cmd spring-boot:run
.\mvnw.cmd package
```

Esses comandos acionam, respectivamente, a fase de testes, o goal `run` do plugin Spring Boot e o empacotamento do projeto. O wrapper fornece Maven; ele nao substitui o JDK, que ainda e necessario.

No `pom.xml`:

| Elemento | Funcao |
|---|---|
| `<parent>` | Herda convencoes e gerenciamento de dependencias do Spring Boot. |
| `<groupId>`, `<artifactId>`, `<version>` | Identificam o artefato Maven (coordenadas do projeto). |
| `<properties>` | Define propriedades reutilizaveis, como a versao alvo do Java (`java.version`). |
| `<dependencies>` | Declara bibliotecas necessarias para compilar ou executar o projeto. |
| `<scope>runtime</scope>` | Dependencia necessaria em execucao, como H2, mas nao no codigo-fonte compilado diretamente. |
| `<scope>test</scope>` | Dependencia disponivel para os testes, sem ser parte da aplicacao empacotada para producao. |
| `<build><plugins>` | Declara ferramentas que participam do build, como o plugin para empacotar/executar Spring Boot. |
| `starter` | Dependencia agregadora do Spring Boot que agrupa bibliotecas comuns para uma capacidade, como web MVC ou JPA. |

Os starters de teste trazem as integracoes de teste do Spring e as bibliotecas de teste necessarias; os testes usam JUnit Jupiter e `MockMvc`.

## Maven ou Gradle?

Os dois sao ferramentas de build suportadas pelo Spring Boot. Ambos resolvem dependencias, compilam, executam testes e empacotam a aplicacao; os dois tambem oferecem um Wrapper para fixar a versao usada pelo projeto. A escolha nao muda as anotacoes Spring nem a arquitetura da API.

Uma analogia: Maven se parece com um roteiro padronizado, com etapas e convencoes conhecidas; Gradle se parece com uma caixa de ferramentas programavel, que permite moldar o processo com mais liberdade.

| Aspecto | Maven neste projeto | Gradle |
|---|---|---|
| Configuracao | `pom.xml` em XML; a declaracao pode ser mais extensa, mas sua estrutura e explicita e padronizada. | `build.gradle` (Groovy) ou `build.gradle.kts` (Kotlin); DSL mais concisa e programavel. |
| Modelo do build | Convencoes e ciclo de vida com fases conhecidas, como `test` e `package`, estendidos por plugins. | Modelo de projetos, tarefas e plugins; adequado quando o build precisa de tarefas e configuracoes mais personalizadas. |
| Flexibilidade | Funciona bem com o ciclo de vida padrao; personalizacoes complexas podem ficar menos diretas. | Oferece mais flexibilidade para configurar tarefas e builds; scripts complexos exigem mais conhecimento do DSL e do modelo de tarefas. |
| Desempenho em builds grandes | Atende bem builds convencionais; o tempo depende das tarefas, plugins e configuracao usados. | Tem recursos de build incremental e cache, que podem reaproveitar resultados e reduzir trabalho quando configurados corretamente; isso nao garante que qualquer projeto sera mais rapido. |
| Wrapper | `mvnw` / `mvnw.cmd` usa a versao indicada pelo projeto. | `gradlew` / `gradlew.bat` usa a versao indicada pelo projeto. |

### Por que este projeto usa Maven

Para esta API didatica, escolhi Maven porque o build e convencional: declara starters e plugins, roda testes e empacota a aplicacao, sem tarefas personalizadas ou um pipeline complexo. O formato explicito do `pom.xml` e as fases padrao ajudam a acompanhar o que o build faz sem precisar aprender tambem a DSL do Gradle neste primeiro projeto. O Maven Wrapper deixa a versao da ferramenta definida no repositorio.

Isso e uma escolha de simplicidade para o objetivo de estudo, nao uma limitacao do Spring Boot nem uma afirmacao de que Maven seja melhor. Gradle tambem serviria muito bem para esta API; seria especialmente interessante se o projeto tivesse builds mais personalizados ou se o time ja trabalhasse com Kotlin/Groovy DSL e recursos de cache do Gradle.

Comandos equivalentes para as tarefas mais comuns:

| Objetivo | Maven usado aqui | Equivalente com Gradle |
|---|---|---|
| Executar testes | `.\mvnw.cmd test` | `.\gradlew.bat test` |
| Iniciar a aplicacao | `.\mvnw.cmd spring-boot:run` | `.\gradlew.bat bootRun` |
| Montar o build | `.\mvnw.cmd package` | `.\gradlew.bat build` |

O Wrapper do Gradle nao e o mesmo arquivo do Maven Wrapper: cada ferramenta tem seus scripts e configuracao. Este repositorio inclui `mvnw.cmd`, mas nao inclui `gradlew.bat`; os comandos Gradle acima sao apenas comparativos.

## Outras bibliotecas e modulos usados

| Tecnologia | Papel no projeto |
|---|---|
| Spring Framework / Spring MVC | Base do container de componentes e da API HTTP. O Spring Boot configura e inicia essa infraestrutura. |
| Spring Data JPA | Implementa a abstracao de repositories para persistencia JPA. |
| Jakarta Servlet | API padrao do ambiente HTTP Servlet usado pelo Spring MVC tradicional; aparece no tipo `HttpServletRequest` do tratamento de erros. |
| Jakarta Validation | API de restricoes de validacao usada nos DTOs. |
| Hibernate ORM | Implementacao JPA usada para falar com o banco relacional. |
| H2 | Banco relacional leve, configurado em memoria para estudo/testes locais. |
| Spring Boot Actuator | Modulo de operacao/diagnostico; o projeto expoe apenas `/actuator/health`. |
| springdoc-openapi / Swagger UI | `springdoc-openapi` le os controllers, DTOs e anotacoes Spring e gera uma especificacao OpenAPI. O Swagger UI usa essa especificacao para mostrar as rotas e permitir chamadas interativas; neste projeto, a pagina fica em `/docs` e o JSON em `/v3/api-docs`. |
| JUnit Jupiter | API de testes usada por `@Test` e pela execucao dos testes. |
| Spring MockMvc | Permite testar endpoints simulando requisicoes HTTP sem iniciar um servidor web real. |

O `pom.xml` declara alguns starters, que por sua vez trazem dependencias transitivas. Por isso, nem toda tecnologia desta tabela aparece como uma dependencia individual escrita diretamente no arquivo.

**OpenAPI** e o formato padronizado que descreve uma API HTTP. **Swagger UI** e uma interface web que apresenta essa descricao e permite enviar requisicoes; nao cria os endpoints por si so. `springdoc-openapi` conecta o Spring MVC ao OpenAPI, encontrando as rotas e os tipos automaticamente. `@Tag` e `@Operation` no controller acrescentam um agrupamento e resumos legiveis, enquanto os DTOs e as anotacoes de validacao ajudam a descrever os corpos da API.

## Links oficiais

- [Spring MVC: anotacoes de controllers](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-controller/ann.html)
- [Spring Data JPA: referencia](https://docs.spring.io/spring-data/jpa/reference/jpa.html)
- [Spring Boot: testes de aplicacao](https://docs.spring.io/spring-boot/reference/testing/spring-boot-applications.html)
- [springdoc-openapi](https://springdoc.org/) — integracao Spring Boot, geracao OpenAPI e Swagger UI.
- [Jakarta EE: especificacoes](https://jakarta.ee/specifications/)
- [Apache Maven: guia inicial](https://maven.apache.org/guides/getting-started/index.html)
- [Apache Maven Wrapper](https://maven.apache.org/tools/wrapper/)
- [Spring Boot: sistemas de build](https://docs.spring.io/spring-boot/reference/using/build-systems.html) — suporte a Maven e Gradle e gerenciamento de dependencias.
- [Gradle: conceitos basicos](https://docs.gradle.org/current/userguide/gradle_basics.html) — projetos, tarefas, scripts e Wrapper.
- [Gradle: projetos Java](https://docs.gradle.org/current/userguide/building_java_projects.html) — tarefas comuns de compilacao, teste e empacotamento.
- [Gradle: build cache](https://docs.gradle.org/current/userguide/build_cache.html) — reaproveitamento opcional de resultados do build.
- [Gradle Wrapper](https://docs.gradle.org/current/userguide/gradle_wrapper.html)
