package br.com.cloudtech.biblioteca;

import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasItems;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class LivroControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private static final String NOVO_LIVRO = """
            {
              "titulo": "Banco de Dados para Iniciantes",
              "autor": "Maria Souza",
              "editora": "EduTech",
              "ano": 2023,
              "categoria": "Informática",
              "status": "Disponível"
            }
            """;

    @Test
    @DisplayName("1. GET / retorna HTTP 200 com mensagem de boas-vindas")
    void paginaInicial() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mensagem")
                        .value("Bem-vindo ao sistema de gerenciamento da Biblioteca CloudTech Solutions"));
    }

    @Test
    @DisplayName("2. GET /livros retorna HTTP 200 e uma lista de livros")
    void listarLivros() throws Exception {
        mockMvc.perform(get("/livros"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()", greaterThanOrEqualTo(3)))
                .andExpect(jsonPath("$[0].titulo").value("Introdução à Programação"));
    }

    @Test
    @DisplayName("3. POST /livros/cadastrar cadastra um livro e retorna HTTP 201")
    void cadastrarLivro() throws Exception {
        mockMvc.perform(post("/livros/cadastrar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(NOVO_LIVRO))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.titulo").value("Banco de Dados para Iniciantes"))
                .andExpect(jsonPath("$.status").value("Disponível"));
    }

    @Test
    @DisplayName("POST /livros/cadastrar com dados inválidos retorna HTTP 400")
    void cadastrarLivroInvalido() throws Exception {
        mockMvc.perform(post("/livros/cadastrar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titulo\": \"Sem autor\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("4. GET /livros/{id} retorna os dados do livro solicitado")
    void consultarPorId() throws Exception {
        mockMvc.perform(get("/livros/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(2))
                .andExpect(jsonPath("$.titulo").value("Redes de Computadores"))
                .andExpect(jsonPath("$.autor").value("Carlos Mendes"));
    }

    @Test
    @DisplayName("5. PUT /livros/alterar/{id} atualiza o livro e retorna HTTP 200")
    void alterarLivro() throws Exception {
        mockMvc.perform(put("/livros/alterar/3")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "titulo": "Banco de Dados Essencial",
                                  "autor": "Maria Souza",
                                  "editora": "EduTech",
                                  "ano": 2024,
                                  "categoria": "Banco de Dados",
                                  "status": "Emprestado"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo").value("Banco de Dados Essencial"))
                .andExpect(jsonPath("$.ano").value(2024))
                .andExpect(jsonPath("$.status").value("Emprestado"));

        mockMvc.perform(get("/livros/3"))
                .andExpect(jsonPath("$.titulo").value("Banco de Dados Essencial"));
    }

    @Test
    @DisplayName("PUT /livros/alterar/{id} com ID inexistente retorna HTTP 404")
    void alterarLivroInexistente() throws Exception {
        mockMvc.perform(put("/livros/alterar/9999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(NOVO_LIVRO))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("6. GET /livros/{id} com ID não cadastrado retorna HTTP 404")
    void livroInexistente() throws Exception {
        mockMvc.perform(get("/livros/9999"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("7. GET /documentacao retorna os endpoints da API")
    void documentacao() throws Exception {
        mockMvc.perform(get("/documentacao"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.endpoints", hasItems(
                        "/", "/livros", "/livros/cadastrar", "/livros/alterar/{id}", "/livros/{id}", "/documentacao")));
    }

    @Test
    @DisplayName("DELETE /livros/excluir/{id} retorna HTTP 204 e o livro deixa de existir")
    void excluirLivro() throws Exception {
        String resposta = mockMvc.perform(post("/livros/cadastrar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(NOVO_LIVRO))
                .andReturn().getResponse().getContentAsString();
        String id = resposta.replaceAll(".*\"id\":(\\d+).*", "$1");

        mockMvc.perform(delete("/livros/excluir/" + id)).andExpect(status().isNoContent());
        mockMvc.perform(get("/livros/" + id)).andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("GET /status retorna aplicação online")
    void statusOnline() throws Exception {
        mockMvc.perform(get("/status"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("online"));
    }
}
