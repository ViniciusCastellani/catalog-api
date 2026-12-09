# API de Catálogos Digitais

[English](README.md)

API REST em Java 17 e Spring Boot 3.4.1 para criação e edição de catálogos digitais. A interface fica em outro repositório.

## Arquitetura e escopo

Spring Security autentica com JWT. MongoDB armazena usuários e catálogos. Supabase Storage recebe mídias, e a recuperação de senha depende da configuração de e-mail.

São 18 operações HTTP em cinco controladores: autenticação (4), usuários (4), catálogos e elementos (8), upload (1) e checagem de saúde (1). A [documentação em inglês](README.md#api) contém a tabela de rotas.

## Execução local

Use JDK 17, Maven Wrapper e MongoDB. Configure `JWT_SECRET` com um segredo gerado localmente e `MONGODB_URI` para um banco local fictício, como `mongodb://localhost:27017/catalogs_dev`, e ajuste `CORS_ALLOWED_ORIGINS` à interface utilizada.

```bash
./mvnw spring-boot:run
curl -i http://localhost:8080/
```

No Windows, use `mvnw.cmd spring-boot:run`. Consulte `.env.example` e `src/main/resources/application.properties` para as integrações de armazenamento e e-mail. Use credenciais de desenvolvimento fora do versionamento.

O código contém um teste de contexto Spring. `./mvnw test` executa a suíte no ambiente de desenvolvimento. O escopo foi contado no código.

[Repositório da interface](https://github.com/ViniciusCastellani/catalog-frontend)
