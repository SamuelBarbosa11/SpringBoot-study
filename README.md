# Santuário de Raposas — API Spring Boot

API REST de estudo para registrar raposas resgatadas. Usa Spring Boot 4.2.1, Java 17 como nível de compilação, Maven Wrapper e H2 em memória; não precisa de banco ou serviço externo.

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
