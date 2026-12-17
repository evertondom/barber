# Barbearia - Agendamento online

Sistema web simples para clientes agendarem horários em uma barbearia. O dono cadastra os serviços e os valores; o cliente cria conta, escolhe o serviço, o dia e o horário.

## Tecnologias

- Java 17 e Spring Boot 3.4.1 (Web, Data JPA)
- Banco H2 em arquivo (padrão) ou PostgreSQL
- BCrypt para guardar senhas (`spring-security-crypto`)
- Front-end em HTML + JavaScript puro, servido pelo próprio Spring (`src/main/resources/static/index.html`)

## Como rodar

1. Abra o projeto no IntelliJ (ou use `mvn spring-boot:run`).
2. Execute a classe `BarbeariaApplication`.
3. Acesse `http://localhost:8080`.

O H2 cria sozinho a pasta `dados/` com o banco. Não precisa instalar nada. Para testar pelo celular na mesma rede Wi-Fi, use `http://IP-DO-PC:8080`.

## Configuração (`application.properties`)

| Propriedade | Para que serve |
|---|---|
| `spring.datasource.*` | Conexão com o banco. H2 por padrão; as linhas do PostgreSQL estão comentadas |
| `barbearia.admin-login` | Login que vira o **dono** (padrão: `dono`). Troque antes de usar de verdade |

## Perfis

- **Cliente**: cria conta, agenda, vê e cancela os próprios agendamentos.
- **Dono**: quem se cadastra com o login definido em `barbearia.admin-login`. Além de agendar, cadastra, edita e remove serviços e preços. O dono deve criar a conta primeiro.

## Regras de negócio

- Horários: horas cheias entre 9h e 17h, sempre no futuro.
- Não existem dois agendamentos no mesmo horário (validação no código e restrição única no banco).
- O preço do serviço é gravado no agendamento, então alterar o valor depois não muda agendamentos antigos.
- Cada cliente só cancela os próprios agendamentos.

## API

Rotas autenticadas usam o cabeçalho `Authorization: Bearer <token>`, devolvido no login e no cadastro.

| Método | Rota | Acesso | Descrição |
|---|---|---|---|
| POST | `/api/auth/registrar` | público | Cria conta (`nome`, `login`, `senha`) |
| POST | `/api/auth/login` | público | Entra (`login`, `senha`); devolve `token`, `nome`, `admin` |
| GET | `/api/servicos` | público | Lista serviços e preços |
| POST | `/api/servicos` | dono | Cria serviço (`nome`, `preco`) |
| PUT | `/api/servicos/{id}` | dono | Edita serviço |
| DELETE | `/api/servicos/{id}` | dono | Remove serviço |
| GET | `/api/agendamentos/ocupados?data=AAAA-MM-DD` | público | Horários já ocupados no dia |
| POST | `/api/agendamentos` | logado | Agenda (`servicoId`, `dataHora`) |
| GET | `/api/agendamentos/meus` | logado | Lista os agendamentos do usuário |
| DELETE | `/api/agendamentos/{id}` | logado | Cancela um agendamento próprio |

Erros voltam com o status HTTP adequado (400, 401, 403, 404, 409) e uma mensagem em `message`.

## Estrutura

```
src/main/java/com/barbearia/
  BarbeariaApplication.java     inicialização
  Usuario, Servico, Agendamento entidades JPA
  *Repository.java              acesso ao banco
  Autenticacao.java             valida token e perfil de dono
  AuthController.java           cadastro e login
  ServicoController.java        serviços e preços
  AgendamentoController.java    agendamentos
src/main/resources/
  application.properties        configuração
  static/index.html             tela
```

## Limitações conhecidas e próximos passos

- Os horários (9h às 17h, de hora em hora) estão fixos no código e na tela.
- O token de login não expira e fica no `localStorage` do navegador.
- Sem recuperação de senha.
- Em produção: usar HTTPS, trocar o login do dono, migrar para PostgreSQL online e fazer backup do banco.
- O projeto foi escrito sem execução de testes; valide o fluxo completo (cadastro, login, serviços, agendamento) antes de usar.
