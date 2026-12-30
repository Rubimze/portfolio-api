# Portfólio Profissional - API (Back-end)

Este repositório contém a API RESTful desenvolvida para dar suporte ao meu portfólio profissional. Construída no ecossistema **Java com Spring Boot**, a aplicação atua como o microsserviço responsável por processar as mensagens enviadas através do formulário de contato do front-end e realizar o disparo seguro de e-mails transacionais.

O projeto foi arquitetado com foco em resiliência, segurança de credenciais e alta disponibilidade em ambientes de nuvem (Cloud).

---

## 🚀 Tecnologias e Ferramentas

- **Linguagem:** Java 21
- **Framework:** Spring Boot 4.1
- **Módulos Spring:** Spring Web MVC, Spring Mail (JavaMailSender), Bean Validation
- **Testes:** JUnit 5, Mockito, MockMvc
- **Serviço de E-mail (SMTP):** Brevo (antigo Sendinblue)
- **Hospedagem:** Render (Web Service)
- **Monitoramento/Disponibilidade:** Cron-job.org

---

## 🛠️ Arquitetura e Soluções de Infraestrutura

Durante o desenvolvimento e deploy desta API, algumas estratégias avançadas de infraestrutura foram implementadas para garantir o funcionamento impecável do serviço em produção:

### 1. Serviço Transacional de E-mail Robusto
Em vez de depender de servidores SMTP genéricos que frequentemente bloqueiam conexões automatizadas em nuvem, a aplicação foi integrada ao **Brevo SMTP Relay**. O Spring Boot foi configurado para autenticar as requisições utilizando Chaves SMTP específicas da aplicação, garantindo entregabilidade e proteção anti-spam.

### 2. Bypass de Egress Firewall (Porta 2525)
Plataformas de nuvem frequentemente aplicam regras rígidas de *Egress Firewall* nas portas tradicionais de e-mail (587 e 25) para evitar abusos. Para garantir que as requisições de e-mail saíssem da Render sem sofrer `SocketTimeoutException`, a aplicação foi configurada para rotear o tráfego SMTP através da **porta alternativa 2525**, com TLS obrigatório (`starttls.required=true`): sem criptografia, a conexão é recusada.

### 3. Redução de Cold Start (Health Check)
A hospedagem suspende instâncias ociosas (*cold start*). A rota `/api/status` existe para que um serviço externo (*Cron-job.org*) a chame a cada 5 minutos e evite a suspensão. Se o agendamento falhar, a primeira requisição pode levar cerca de 1 minuto.

### 4. Segurança e Boas Práticas
- **Validação:** campos obrigatórios, formato de e-mail e tamanho máximo são conferidos antes do envio. Corpos acima de 64 KB são recusados.
- **Limite de envios:** 5 mensagens por IP e 10 no total por hora, para proteger a cota do Brevo. A contagem fica em memória, zera quando a instância reinicia e vale para uma única instância.
- **CORS:** somente o site do portfólio pode chamar a API pelo navegador.
- **Privacidade:** os dados do visitante não são gravados nos logs.
- **Injeção de Dependências:** Utilização de injeção via construtor, seguindo as melhores práticas do Spring.
- **Data Transfer Objects (DTOs):** Utilização de `Records` do Java para encapsular e transferir os dados do payload de forma imutável e performática.
- **Ocultação de Credenciais:** A senha do SMTP não fica no repositório; ela vem de uma **variável de ambiente** configurada no painel da Render.

---

## ⚙️ Variáveis de Ambiente

| Variável | Obrigatória | Uso |
| --- | --- | --- |
| `SMTP_PASSWORD` | Sim | Chave SMTP do Brevo |
| `SMTP_USERNAME` | Não | Usuário SMTP do Brevo |
| `MAIL_FROM` | Não | Remetente verificado no Brevo |
| `MAIL_TO` | Não | Caixa que recebe as mensagens |
| `CORS_ALLOWED_ORIGINS` | Não | Sites liberados, separados por vírgula |
| `PORT` | Não | Porta do servidor (padrão: 8080) |

As opcionais têm valor padrão em `application.properties`.

## ▶️ Como Executar

Requer Java 21.

```bash
sh mvnw test
SMTP_PASSWORD=sua-chave sh mvnw spring-boot:run
```

---

## 📡 Endpoints da API

### `POST /api/contato`
Recebe o *payload* do formulário de contato e dispara o e-mail transacional para a caixa de entrada configurada.

**Corpo da Requisição (JSON):**
```json
{
  "nome": "João Silva",
  "email": "joao@email.com",
  "celular": "(11) 99999-9999",
  "mensagem": "Olá, vi seu portfólio e gostaria de marcar uma entrevista."
}
```

`nome` (até 100 caracteres), `email` (até 254) e `mensagem` (até 5000) são obrigatórios; `celular` (até 30) é opcional. O e-mail enviado usa o endereço do visitante em `Reply-To`.

| Resposta | Quando |
| --- | --- |
| `200` | Mensagem enviada |
| `400` | Campo inválido; o objeto `campos` indica qual e por quê |
| `403` | Origem não liberada no CORS |
| `413` | Corpo acima de 64 KB |
| `429` | Limite de envios atingido |
| `500` | Falha no envio do e-mail |

### `GET /api/status`
Health check endpoint utilizado para monitoramento de *uptime* e prevenção de hibernação da instância na nuvem.

**Resposta de Sucesso (200 OK):**
```text
Servidor está online e pronto para uso!
```

---

## 📂 Estrutura Principal do Código

```bash
src/main/java/com/portfolio/api/
├── config/
│   ├── ContatoProperties.java     # Configurações app.contato.*
│   ├── CorsConfig.java            # Sites que podem chamar a API
│   └── TamanhoMaximoFilter.java   # Recusa corpos grandes
├── controller/
│   ├── ContatoController.java     # POST /api/contato
│   └── StatusController.java      # GET /api/status
├── dto/
│   └── ContatoRequest.java        # Dados do formulário e regras de validação
├── exception/
│   └── ErroHandler.java           # Resposta 400 com os campos inválidos
└── service/
    ├── EmailService.java          # Montagem e disparo do e-mail
    └── LimiteEnvios.java          # Limite por IP e total
```

---

## 🌐 Deploy Contínuo (CI/CD)

O pipeline de implantação está configurado na plataforma **Render**. Cada novo *commit* enviado à branch principal do GitHub dispara automaticamente o processo de build (utilizando Maven, com os testes) e a reimplantação do container em produção.
