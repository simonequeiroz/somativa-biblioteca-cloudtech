# Biblioteca CloudTech — API REST

API REST em **Java 21 + Spring Boot 4** para gerenciamento do acervo de livros de uma biblioteca: consulta, cadastro e atualização de livros.

Práticas DevOps aplicadas: versionamento com Git/GitHub (branches `main`, `develop`, `feature/*` e pull requests), testes manuais com **Thunder Client**, testes automatizados com **JUnit 5 + MockMvc**, integração contínua com **GitHub Actions** e deploy na **Railway**.

- **URL pública (Railway):** `https://<seu-projeto>.up.railway.app`  ← preencher após o deploy

## Modelo `Livro`

| Campo | Tipo | Descrição |
|---|---|---|
| id | Long | Código de identificação (gerado automaticamente) |
| titulo | String | Título do livro |
| autor | String | Nome do autor |
| editora | String | Editora responsável |
| ano | Integer | Ano de publicação |
| categoria | String | Categoria do livro |
| status | String | `Disponível` ou `Emprestado` |

## Endpoints

| Método | Endpoint | Funcionalidade | Respostas |
|---|---|---|---|
| GET | `/` | Exibir mensagem de boas-vindas | 200 |
| GET | `/livros` | Listar todos os livros | 200 |
| GET | `/livros/{id}` | Consultar um livro pelo ID | 200 / 404 |
| POST | `/livros/cadastrar` | Cadastrar um novo livro | 201 / 400 |
| PUT | `/livros/alterar/{id}` | Atualizar informações de um livro | 200 / 400 / 404 |
| DELETE | `/livros/excluir/{id}` | Excluir um livro (extra) | 204 / 404 |
| GET | `/documentacao` | Apresentar a documentação dos endpoints | 200 |
| GET | `/status` | Verificar se a aplicação está online (extra) | 200 |

**Exemplo — `POST /livros/cadastrar`** (retorna **201 Created**)
```json
{
  "titulo": "Banco de Dados para Iniciantes",
  "autor": "Maria Souza",
  "editora": "EduTech",
  "ano": 2023,
  "categoria": "Informática",
  "status": "Disponível"
}
```

**Exemplo — `PUT /livros/alterar/{id}`** (retorna **200 OK**)
```json
{
  "titulo": "Banco de Dados Essencial",
  "autor": "Maria Souza",
  "editora": "EduTech",
  "ano": 2024,
  "categoria": "Banco de Dados",
  "status": "Emprestado"
}
```

`GET /livros/{id}` com um ID não cadastrado retorna **404 Not Found**.

Os dados ficam em memória (a aplicação inicia com 3 livros de exemplo) e são reiniciados a cada deploy.

## Como executar

Pré-requisito: JDK 21. O Maven Wrapper já está no projeto.

```bash
./mvnw spring-boot:run        # Windows: mvnw.cmd spring-boot:run
./mvnw test                   # testes JUnit 5 + MockMvc
./mvnw package                # gera target/biblioteca-cloudtech-0.0.1-SNAPSHOT.jar
```

## Testes

- **Manuais (Thunder Client):** VS Code → Thunder Client → Collections → Import → `tests/thunder-client-collection.json`. Os 7 cenários pedidos estão na coleção (página inicial, listagem, cadastro, consulta por ID, alteração, ID inexistente/404 e documentação). Troque a variável `baseUrl` para a URL da Railway para testar em produção.
- **Automatizados (`LivroControllerTest`):** cobrem os 7 cenários exigidos, além de validação (400), alteração de ID inexistente (404), exclusão e `/status`.

## Fluxo DevOps

```
feature/* ──PR──▶ develop ──PR──▶ main ──▶ GitHub Actions (build + testes + .jar) ──▶ Railway (deploy automático)
```

O workflow `.github/workflows/pipeline.yml` roda a cada push/PR: download do código → Java 21 → dependências Maven → compilação → testes → geração do `.jar`. A Railway, conectada ao repositório, faz um novo deploy (via `Dockerfile`) a cada push na `main`, usando a porta da variável `PORT`.
