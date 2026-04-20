# URL Shortener

Sistema web para encurtamento de URLs, desenvolvido com stack Java EE 7 e deploy em WildFly 10.

---

## Como Rodar

### Pré-requisitos

- Java 8 (JDK)
- Maven 3.x
- WildFly 10.x

### Build

```
  bash
  cd url-shortener
  mvn clean package
```

### Testes

```
  bash
  mvn test
```

### Deploy

1. Inicie o WildFly:
```
  bash
  $WILDFLY_HOME/bin/standalone.sh
```

2. Copie o WAR gerado para a pasta de deploy:
```
  bash
  cp target/url-shortener.war $WILDFLY_HOME/standalone/deployments/
```

3. Acesse:
   - **Interface web:** http://localhost:8080/url-shortener/
   - **API REST:** http://localhost:8080/url-shortener/api/urls

### Uso da API

**Criar URL encurtada:**
```bash
curl -X POST http://localhost:8080/url-shortener/api/urls \
  -H "Content-Type: application/json" \
  -d '{"url": "https://example.com/pagina-muito-longa"}'
```

**Criar com alias personalizado:**
```bash
curl -X POST http://localhost:8080/url-shortener/api/urls \
  -H "Content-Type: application/json" \
  -d '{"url": "https://example.com", "alias": "meu-link"}'
```

**Acessar URL encurtada (redirect):**
```
GET http://localhost:8080/url-shortener/api/{code}
```

---

## Decisões de Design

### Arquitetura

Layered Architecture com 5 camadas:

| Camada | Responsabilidade | Tecnologia |
|--------|-----------------|------------|
| Presentation | Interface do usuário | JSF + PrimeFaces |
| REST | API para consumo externo | JAX-RS |
| Service | Lógica de negócio | CDI Beans |
| Repository | Acesso a dados | JPA |
| Domain | Modelo de domínio | Entidades JPA |

**Por que layered e não hexagonal/DDD?** O domínio é simples (uma entidade). Arquitetura em camadas é suficiente, familiar e evita complexidade desnecessária.

### Geração do Código Curto — Base62

O ID sequencial da entidade é convertido para Base62 (`0-9a-zA-Z`).

- **Vantagem:** códigos curtos, únicos, determinísticos, sem risco de colisão.
- **Alternativas descartadas:**
  - UUID — gera strings longas, derrota o propósito de "encurtar".
  - Hash (MD5/SHA) — risco de colisão, exige tratamento extra.

### Sincronização

O método `shorten()` no Service é `synchronized`, conforme requisito do desafio. Garante processamento de uma requisição por vez.

- **Trade-off:** gargalo em alta concorrência. Em produção, usaria lock otimista no banco (`@Version`) ou fila JMS.

### Persistência — H2 em Memória

Usa o datasource `ExampleDS` que já vem configurado no WildFly 10. Zero configuração adicional.

- **Trade-off:** dados perdidos ao reiniciar. Aceitável para o escopo do desafio.
- **Em produção:** PostgreSQL ou MySQL com migrations via Flyway.

### Redirect — HTTP 302

Optei por 302 (Found) em vez de 301 (Moved Permanently).

- 301 é cacheado pelo browser — impediria analytics ou desativação futura do link.
- 302 sempre consulta o servidor — mais flexível.

### Testes

- **Unitários:** Base62 (encoder puro) e Service (lógica de negócio com mocks).
- **Sem testes de integração:** exigiriam Arquillian + container rodando, complexidade desproporcional ao escopo.

---

## Estrutura do Projeto

```
src/main/java/com/topaz/urlshortener/
├── domain/
│   └── ShortenedUrl.java            # Entidade JPA
├── repository/
│   └── UrlRepository.java           # Acesso a dados
├── service/
│   └── UrlShortenerService.java     # Lógica de negócio (synchronized)
├── rest/
│   ├── JaxRsActivator.java          # Ativação JAX-RS
│   ├── UrlResource.java             # POST /api/urls
│   └── RedirectResource.java        # GET /api/{code}
├── web/
│   └── UrlShortenerBean.java        # Managed Bean JSF
└── util/
    └── Base62.java                  # Encoder Base62
```

---

## O que Faria Diferente com Mais Tempo

| Melhoria | Motivo |
|----------|--------|
| **DTOs para request/response** | Substituir `Map<String, String>` por classes tipadas. Mais clareza e validação. |
| **ExceptionMapper (JAX-RS)** | Centralizar tratamento de erros da API em um único lugar. |
| **Testes de integração com Arquillian** | Testar o fluxo completo dentro do container. |
| **Banco externo (PostgreSQL)** | Persistência real com migrations via Flyway. |
| **Docker + docker-compose** | WildFly + banco em containers. Reprodutibilidade do ambiente. |
| **Expiração de URLs** | Campo `expiresAt` na entidade + scheduler que limpa links expirados. |
| **Contagem de acessos** | Contador de cliques por URL encurtada. Útil para analytics. |
| **Validação de URL ativa** | Verificar se a URL original responde antes de encurtar. |
| **Rate limiting** | Evitar abuso da API. |
| **CI/CD pipeline** | GitHub Actions com build + testes automatizados no push. |

---

## Stack Utilizada

- Java 8
- Java EE 7 (CDI, JPA, JAX-RS, JSF 2.2)
- PrimeFaces 6.2
- Hibernate (provider JPA do WildFly)
- H2 Database (embarcado no WildFly)
- WildFly 10
- JUnit 4 + Mockito
- Maven
