# Payment System

API REST de autenticação de usuários e cobranças PIX, feita com Java e Spring Boot.

## Funcionalidades

- Cadastro com verificação de conta por e-mail, enviado de forma assíncrona
- Login com JWT (token válido por 10 minutos)
- Perfis `USER` e `ADMIN`, com criação do primeiro administrador na inicialização
- Cobrança PIX imediata com a API da Efí, com QR Code e copia e cola
- Erros padronizados com `ProblemDetail`

## Tecnologias

Java 17 · Spring Boot 4.1 · Spring Security · Spring Data JPA · PostgreSQL · Flyway · Swagger (springdoc) · Docker · JUnit 5 · Mockito · SDK Efí

## Como rodar

Pré-requisitos: JDK 17, Docker, uma conta de e-mail com SMTP (Gmail com senha de app) e uma conta Efí.

### 1. Credenciais da Efí

Salve o certificado de **homologação** em `certs/` e crie `src/main/resources/credentials.json`:

```json
{
  "certificate": "certs/homologacao.p12",
  "sandbox": true,
  "debug": false
}
```

Os dois ficam fora do Git.

### 2. Variáveis de ambiente

| Variável | Descrição |
|---|---|
| `JWT_SECRET` | Segredo usado para assinar os tokens |
| `MAIL_USERNAME` | E-mail remetente |
| `MAIL_PASSWORD` | Senha de app do e-mail |
| `CLIENT_ID` | Client ID da Efí |
| `CLIENT_SECRET` | Client Secret da Efí |
| `PIX_KEY` | Opcional. Sem ela, usa a primeira chave aleatória da conta ou cria uma |
| `ADMIN_NAME` | Opcional. Nome do primeiro administrador |
| `ADMIN_EMAIL` | Opcional. E-mail do primeiro administrador |
| `ADMIN_PASSWORD` | Opcional. Senha do primeiro administrador |

### 3. Subir o banco e a aplicação

```bash
docker compose up -d
./mvnw spring-boot:run
```

A API fica em `http://localhost:8080`. O Flyway cria as tabelas na inicialização.

## Documentação (Swagger)

Com a aplicação rodando, acesse:

- Swagger UI: http://localhost:8080/swagger-ui/index.html
- Especificação OpenAPI: http://localhost:8080/v3/api-docs

Para testar as rotas protegidas, faça o login, clique em **Authorize** e cole o token (sem o prefixo `Bearer`).

## Rotas

| Método | Rota | Acesso | Descrição |
|---|---|---|---|
| POST | `/api/v1/user/register` | Público | Cadastra o usuário |
| GET | `/api/v1/user/verify?code=` | Público | Ativa a conta |
| POST | `/api/v1/user/resend?email=` | Público | Reenvia o e-mail de verificação |
| POST | `/api/v1/auth/login` | Público | Retorna o token |
| PATCH | `/api/v1/user/{id}/role` | `ADMIN` | Altera o perfil |
| POST | `/api/v1/pix` | Autenticado | Cria uma cobrança PIX |

Nas rotas protegidas, envie `Authorization: Bearer <token>`.

## Exemplos

Cadastro (senha com no mínimo 8 caracteres):

```json
{ "name": "Ana Silva", "email": "ana@exemplo.com", "password": "senha1234" }
```

Login:

```json
{ "email": "ana@exemplo.com", "password": "senha1234" }
```

Alterar perfil:

```json
{ "role": "ADMIN" }
```

Cobrança PIX (`solicitacaoPagador` é opcional):

```json
{
  "valor": "10.00",
  "nomeDevedor": "Francisco da Silva",
  "cpfDevedor": "12345678909",
  "solicitacaoPagador": "Pedido 123"
}
```

A resposta inclui `txid`, `qrcode` (copia e cola) e `imagemQrcode` (imagem em Base64).

## Testes

Testes de service e controllers, sem banco nem serviços externos:

```bash
./mvnw test "-Dtest=*ServiceTest,*ControllerTest"
```

A suíte completa (`./mvnw test`) também sobe o contexto da aplicação, então precisa do banco e das variáveis de ambiente.

## Autor

[Willian Boaventura](https://github.com/wboaventura)
