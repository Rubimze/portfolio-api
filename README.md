# Matheus Rubim - API do Portfólio

<div align="center">

[![CI](https://img.shields.io/github/actions/workflow/status/Rubimze/portfolio-api/ci.yml?branch=main&style=for-the-badge&logo=githubactions&logoColor=white&label=CI)](https://github.com/Rubimze/portfolio-api/actions/workflows/ci.yml)
![Java 21](https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot 4.1](https://img.shields.io/badge/Spring_Boot-4.1-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-2496ED?style=for-the-badge&logo=docker&logoColor=white)
![Deploy na Render](https://img.shields.io/badge/Deploy-Render-000000?style=for-the-badge&logo=render&logoColor=white)

**API REST que recebe as mensagens do formulário de contato do meu portfólio e as envia por e-mail.**

[Acessar o portfólio](https://rubimze.github.io/portfolio-site/) | [Código do front-end](https://github.com/Rubimze/portfolio-site)

</div>

---

## 🚀 Tecnologias

- **Linguagem:** Java 21
- **Framework:** Spring Boot 4.1 (Web MVC, Mail e Bean Validation)
- **Testes:** JUnit 5, Mockito e MockMvc
- **E-mail:** Brevo, via SMTP
- **Infraestrutura:** Docker, GitHub Actions e Render

---

## ⚙️ Como Funciona

Cada mensagem passa por estas etapas antes de ser enviada:

1. **Tamanho:** corpos acima de 64 KB são recusados antes da leitura do JSON.
2. **Origem:** pelo navegador, somente o site do portfólio pode chamar a API (CORS).
3. **Campos:** nome, e-mail e mensagem são obrigatórios e têm tamanho máximo.
4. **Limite de envios:** até 5 mensagens por IP e 10 no total por hora.
5. **Envio:** o e-mail sai pelo Brevo com o endereço do visitante em `Reply-To`, para que eu possa responder diretamente.

### Decisões técnicas

- **Porta 2525:** a Render bloqueia as portas SMTP tradicionais. A 2525 é a alternativa oferecida pelo Brevo.
- **TLS obrigatório:** sem criptografia, a conexão com o Brevo é recusada.
- **Limite em memória:** dispensa um banco de dados, mas zera quando a API reinicia e só vale para uma única instância.
- **Credenciais fora do código:** a senha do SMTP vem de uma variável de ambiente.
- **Privacidade:** os dados do visitante não são gravados nos logs.
- **Contêiner enxuto:** a imagem final tem apenas o JRE e roda com um usuário sem privilégios.

---

## 📡 Endpoints

### `POST /api/contato`

```json
{
  "nome": "João Silva",
  "email": "joao@exemplo.com",
  "celular": "(11) 99999-9999",
  "mensagem": "Olá, vi seu portfólio e gostaria de marcar uma entrevista."
}
```

| Campo | Obrigatório | Tamanho máximo |
| :--- | :--- | :--- |
| `nome` | Sim | 100 caracteres |
| `email` | Sim | 254 caracteres |
| `celular` | Não | 30 caracteres |
| `mensagem` | Sim | 5000 caracteres |

| Resposta | Quando |
| :--- | :--- |
| `200` | Mensagem enviada |
| `400` | JSON ou campo inválido |
| `403` | Origem não liberada no CORS |
| `413` | Corpo acima de 64 KB |
| `429` | Limite de envios atingido |
| `500` | Falha no envio do e-mail |

Quando um campo é inválido, a resposta indica qual e por quê:

```json
{
  "title": "Bad Request",
  "status": 400,
  "detail": "Revise os campos informados.",
  "instance": "/api/contato",
  "campos": {
    "email": "Informe um e-mail válido."
  }
}
```

### `GET /api/status`

Responde `200` quando a API está no ar. Como a hospedagem suspende instâncias ociosas, um serviço externo (Cron-job.org) pode chamar esta rota periodicamente para mantê-la ativa. Se ela estiver suspensa, a primeira requisição pode levar cerca de 1 minuto.

---

## ▶️ Como Executar

Requer Java 21 e uma chave SMTP do [Brevo](https://www.brevo.com/).

```bash
git clone https://github.com/Rubimze/portfolio-api.git
cd portfolio-api
SMTP_PASSWORD=sua-chave sh mvnw spring-boot:run
```

Ou com Docker:

```bash
docker build -t portfolio-api .
docker run -p 8080:8080 -e SMTP_PASSWORD=sua-chave portfolio-api
```

A API fica disponível em `http://localhost:8080`.

### Variáveis de ambiente

| Variável | Obrigatória | Uso |
| :--- | :--- | :--- |
| `SMTP_PASSWORD` | Sim | Chave SMTP do Brevo |
| `SMTP_USERNAME` | Não | Usuário SMTP do Brevo |
| `MAIL_FROM` | Não | Remetente verificado no Brevo |
| `MAIL_TO` | Não | Caixa que recebe as mensagens |
| `CORS_ALLOWED_ORIGINS` | Não | Sites liberados, separados por vírgula |
| `PORT` | Não | Porta do servidor (padrão: 8080) |

As opcionais têm valor padrão em [`application.properties`](src/main/resources/application.properties). Para usar a API com a sua conta do Brevo, defina também `SMTP_USERNAME`, `MAIL_FROM` e `MAIL_TO`.

### Testes

```bash
sh mvnw test
```

Os testes cobrem a validação, os limites, o CORS, a montagem do e-mail e as falhas de SMTP. Nenhum e-mail real é enviado. O [GitHub Actions](.github/workflows/ci.yml) roda os mesmos testes a cada push na `main` e em cada pull request.

---

## 📂 Estrutura do Código

```text
src/main/java/com/portfolio/api/
├── config/
│   ├── ContatoProperties.java     # Configurações app.contato.*
│   ├── CorsConfig.java            # Sites que podem chamar a API
│   └── TamanhoMaximoFilter.java   # Recusa corpos grandes
├── controller/
│   ├── ContatoController.java     # POST /api/contato
│   └── StatusController.java      # GET /api/status
├── dto/
│   └── ContatoRequest.java        # Dados do formulário e validações
├── exception/
│   └── ErroHandler.java           # Resposta 400 com os campos inválidos
└── service/
    ├── EmailService.java          # Montagem e envio do e-mail
    └── LimiteEnvios.java          # Limite por IP e total
```

---

## 🌐 Deploy

Cada push na `main` inicia um novo deploy na Render, que constrói a imagem pelo [`Dockerfile`](Dockerfile). Os testes rodam durante o build: se algum falhar, a versão não é publicada.

---

## 👤 Autor

**Matheus Rubim de Sousa**, Desenvolvedor Backend Java

- **LinkedIn:** [linkedin.com/in/matheusrubim](https://www.linkedin.com/in/matheusrubim/)
- **GitHub:** [@Rubimze](https://github.com/Rubimze)
