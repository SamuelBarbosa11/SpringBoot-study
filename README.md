# Santuário de Raposas — API Spring Boot

API REST de estudo para registrar raposas resgatadas. Usa Spring Boot 4.2.1, Java 17 como nível de compilação, Maven Wrapper e H2 em memória; não precisa de banco ou serviço externo.

O Swagger UI apresenta a documentação interativa da API em `http://localhost:8080/docs`.

## Requisitos

- JDK 17 ou superior.
- Acesso à internet na primeira execução para o Maven Wrapper e as dependências.
- Maven instalado não é necessário. O workspace já inclui `mvnw.cmd`.

O ambiente usado para criar este projeto tem Java 25.0.2, que é compatível com Spring Boot 4.2; o código, porém, é compilado para Java 17. Maven não está instalado globalmente, então a validação é feita pelo wrapper.

## Executar

No PowerShell, na raiz deste projeto:

```powershell
.\mvnw.cmd spring-boot:run
```

A API estará em `http://localhost:8080`. Para verificar saúde, visite `http://localhost:8080/actuator/health`.

## Explorar e testar a API com Swagger

Com a aplicação rodando, abra `http://localhost:8080/docs`. Expanda a seção **Raposas**, escolha uma operação e clique em **Try it out** para preencher parâmetros ou o JSON da requisição; **Execute** envia a chamada para a API local e mostra status, cabeçalhos e resposta.

Fluxo sugerido para experimentar o CRUD:

1. Use `POST /api/foxes` com `{"name":"Luna","species":"RED","ageMonths":12}` e anote o `id` retornado.
2. Use `GET /api/foxes/{id}` para consultar a raposa.
3. Use `PUT /api/foxes/{id}` com `{"name":"Aurora","species":"ARCTIC","ageMonths":18}` para atualizar os dados.
4. Use `DELETE /api/foxes/{id}` para excluir; depois, o `GET` desse id deve retornar `404`.

A especificação OpenAPI em JSON também fica disponível em `http://localhost:8080/v3/api-docs`. O Swagger UI é uma interface para visualizar essa especificação e executar chamadas; não substitui os testes automatizados. Esta API de estudo não tem autenticação: use a interface localmente e proteja ou desative a documentação antes de expor uma aplicação real.

## Testar e empacotar

```powershell
.\mvnw.cmd test
.\mvnw.cmd package
java -jar .\target\fox-rescue-api-0.0.1-SNAPSHOT.jar
```

## Endpoints

| Método | Caminho | Resultado |
|---|---|---|
| `POST` | `/api/foxes` | Registra uma raposa e responde `201 Created` |
| `GET` | `/api/foxes` | Lista as raposas cadastradas |
| `GET` | `/api/foxes/{id}` | Busca uma raposa; responde `404` se não existir |
| `PUT` | `/api/foxes/{id}` | Atualiza nome, espécie e idade; responde `404` se não existir |
| `DELETE` | `/api/foxes/{id}` | Exclui uma raposa e responde `204 No Content` |
| `GET` | `/actuator/health` | Health check do Actuator |

Exemplo de criação:

```powershell
Invoke-RestMethod -Method Post `
  -Uri http://localhost:8080/api/foxes `
  -ContentType 'application/json' `
  -Body '{"name":"Luna","species":"RED","ageMonths":12}'
```

Espécies aceitas: `RED`, `ARCTIC`, `FENNEC`. A idade deve estar entre 0 e 480 meses. A resposta de erro inclui `timestamp`, `status`, `error`, `message`, `path` e `fieldErrors`.

## Próximo passo

Leia [STUDY_GUIDE.md](STUDY_GUIDE.md) para entender as camadas, as tecnologias, os tradeoffs e os desafios para evoluir o projeto. Consulte também [STUDY_DICTIONARY.md](STUDY_DICTIONARY.md) para explicações sobre anotações, sintaxe Java, Jakarta, Maven e outras bibliotecas usadas no código.

## Referências oficiais

- [Spring Boot — página do projeto](https://spring.io/projects/spring-boot)
- [Spring Boot — requisitos do sistema](https://docs.spring.io/spring-boot/system-requirements.html)
- [Spring Boot — sistemas de build e starters](https://docs.spring.io/spring-boot/reference/using/build-systems.html)
- [Spring Boot — aplicações Servlet e Spring MVC](https://docs.spring.io/spring-boot/reference/web/servlet.html)
- [Spring Boot — bancos SQL e H2](https://docs.spring.io/spring-boot/reference/data/sql.html)
- [Spring Boot — Actuator HTTP](https://docs.spring.io/spring-boot/reference/actuator/monitoring.html)
- [Spring Framework — validação MVC](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-controller/ann-validation.html)
- [Spring Boot — testes](https://docs.spring.io/spring-boot/reference/testing/spring-boot-applications.html)
- [springdoc-openapi — documentação e Swagger UI](https://springdoc.org/)
