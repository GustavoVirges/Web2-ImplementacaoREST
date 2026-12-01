# Web2 – Implementação REST (DAO + MVC)

API REST de **Jogadores** e **Itens** (Spring Boot 3, JPA/Hibernate, MySQL, Spring Security).

## Arquitetura (requisito c)

| Camada MVC / DAO | Pacote | Responsabilidade |
|---|---|---|
| **Model** | `org.example.model` | Entidades JPA (`Jogador`, `Item`, `Usuario`) e enums |
| **View** | `org.example.dto` | Representação JSON exposta ao cliente (Request/Response) |
| **Controller** | `org.example.controller` | Recebe HTTP, valida (`@Valid`) e delega ao service |
| **Service** | `org.example.service` | Regras de negócio e transações |
| **DAO** | `org.example.dao` | Único ponto de acesso ao banco (`EntityManager`) |
| **Segurança** | `org.example.security` | Login (HTTP Basic) e permissões por perfil |

Fluxo: `Controller -> Service -> DAO (interface) -> DaoJpa (implementação) -> MySQL`

Padrão DAO (um DAO por entidade):
- `JogadorDao` / `ItemDao` / `UsuarioDao`: interfaces com o CRUD (`insert`, `update`, `delete`, `findById`, `findAll`) e consultas específicas
- `JogadorDaoJpa` / `ItemDaoJpa` / `UsuarioDaoJpa`: implementações `@Repository` que usam o `EntityManager`

Relacionamento (requisito b): um **Jogador** tem vários **Itens** (1-N, chave estrangeira `id_jogador` na tabela `itens`).

## Endpoints

### Jogadores (requisitos d, e)
| Método | Caminho | Login? |
|---|---|---|
| `GET` | `/jogadores` | não |
| `GET` | `/jogadores/{id}` | não |
| `GET` | `/jogadores/classe/{classe}` (select extra) | não |
| `GET` | `/jogadores/cla/{cla}` (select extra) | não |
| `POST` | `/jogadores` | ADMIN ou USUARIO |
| `PUT` | `/jogadores/{id}` | ADMIN ou USUARIO |
| `DELETE` | `/jogadores/{id}` | ADMIN ou USUARIO |

### Itens (requisitos d, e)
| Método | Caminho | Login? |
|---|---|---|
| `GET` | `/itens` | não |
| `GET` | `/itens/{id}` | não |
| `GET` | `/itens/raridade/{raridade}` (select extra) | não |
| `GET` | `/itens/jogador/{jogadorId}` (select extra) | não |
| `POST` | `/itens` | ADMIN ou USUARIO |
| `PUT` | `/itens/{id}` | ADMIN ou USUARIO |
| `DELETE` | `/itens/{id}` | ADMIN ou USUARIO |

### Usuários (requisito f): somente ADMIN
`POST /usuarios`, `GET /usuarios`, `GET /usuarios/{id}`, `PUT /usuarios/{id}`, `DELETE /usuarios/{id}`

### Exemplos de corpo JSON
```
POST /jogadores  {"nome":"Henrique","nivel":10,"cla":"Alpha","classe":"ESPADA"}
POST /itens      {"nome":"Espada de Fogo","raridade":"RARO","quantidade":1,"jogadorId":1}
POST /usuarios   {"login":"joao","senha":"senha123","perfil":"USUARIO"}
```

## Segurança (requisito g)

- Autenticação **HTTP Basic**: login e senha vão em toda requisição (no Postman: aba *Authorization* → *Basic Auth*).
- Senhas são salvas com hash **BCrypt**, e a senha nunca aparece no JSON de resposta.
- Perfis:
  - **ADMIN**: pode tudo, inclusive gerenciar usuários.
  - **USUARIO**: pode inserir, alterar e excluir jogadores e itens, mas não gerencia usuários.
- Ao iniciar, a aplicação cria o usuário **`admin` / senha `admin123`** se ele não existir (configurável em `application.properties` ou pela variável `ADMIN_SENHA`).

## Erros (JSON com código HTTP)

| Código | Quando |
|---|---|
| 400 | Dados inválidos, enum inválido, JSON mal formado |
| 401 | Sem login, ou login/senha errados |
| 403 | Logado, mas o perfil não tem permissão |
| 404 | Registro ou endereço não encontrado |
| 405 | Método HTTP não permitido no endereço |
| 409 | Nome de jogador, item ou login repetido |
| 415 | Corpo que não é JSON |

## Executar
Pelo VS Code: rode `JogadoresApplication.java` (botão **Run**). A API sobe em `http://localhost:8080`.

O banco usa `root`/`root` por padrão. Para usar outro usuário ou senha, defina as variáveis `DB_USER` e `DB_PASSWORD`.
