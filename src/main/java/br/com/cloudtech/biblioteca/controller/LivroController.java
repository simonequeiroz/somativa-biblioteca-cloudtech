package br.com.cloudtech.biblioteca.controller;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.cloudtech.biblioteca.models.Livro;

/**
 * Gerenciamento do acervo de livros. Os dados ficam em memória.
 */
@RestController
@RequestMapping("/livros")
public class LivroController {

    private final Map<Long, Livro> livros = new ConcurrentHashMap<>();
    private final AtomicLong sequencia = new AtomicLong();

    public LivroController() {
        salvar(new Livro(null, "Introdução à Programação", "João Silva", "Tech Books", 2022, "Tecnologia", "Disponível"));
        salvar(new Livro(null, "Redes de Computadores", "Carlos Mendes", "Net Books", 2021, "Redes", "Disponível"));
        salvar(new Livro(null, "Engenharia de Software", "Ana Lima", "EduTech", 2020, "Tecnologia", "Emprestado"));
    }

    private Livro salvar(Livro livro) {
        livro.setId(sequencia.incrementAndGet());
        livros.put(livro.getId(), livro);
        return livro;
    }

    @GetMapping
    public List<Livro> listar() {
        List<Livro> lista = new ArrayList<>(livros.values());
        lista.sort(Comparator.comparing(Livro::getId));
        return lista;
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> buscarPorId(@PathVariable Long id) {
        Livro livro = livros.get(id);
        if (livro == null) {
            return naoEncontrado(id);
        }
        return ResponseEntity.ok(livro);
    }

    @PostMapping("/cadastrar")
    public ResponseEntity<?> cadastrar(@RequestBody Livro livro) {
        String erro = validar(livro);
        if (erro != null) {
            return ResponseEntity.badRequest().body(Map.of("erro", erro));
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(salvar(livro));
    }

    @PutMapping("/alterar/{id}")
    public ResponseEntity<?> alterar(@PathVariable Long id, @RequestBody Livro dados) {
        Livro livro = livros.get(id);
        if (livro == null) {
            return naoEncontrado(id);
        }
        String erro = validar(dados);
        if (erro != null) {
            return ResponseEntity.badRequest().body(Map.of("erro", erro));
        }
        livro.setTitulo(dados.getTitulo());
        livro.setAutor(dados.getAutor());
        livro.setEditora(dados.getEditora());
        livro.setAno(dados.getAno());
        livro.setCategoria(dados.getCategoria());
        livro.setStatus(dados.getStatus());
        return ResponseEntity.ok(livro);
    }

    @DeleteMapping("/excluir/{id}")
    public ResponseEntity<?> excluir(@PathVariable Long id) {
        if (livros.remove(id) == null) {
            return naoEncontrado(id);
        }
        return ResponseEntity.noContent().build();
    }

    private String validar(Livro l) {
        if (l == null || vazio(l.getTitulo()) || vazio(l.getAutor()) || vazio(l.getEditora())
                || l.getAno() == null || vazio(l.getCategoria()) || vazio(l.getStatus())) {
            return "Os campos titulo, autor, editora, ano, categoria e status são obrigatórios";
        }
        if (!l.getStatus().equals("Disponível") && !l.getStatus().equals("Emprestado")) {
            return "O status deve ser 'Disponível' ou 'Emprestado'";
        }
        return null;
    }

    private boolean vazio(String valor) {
        return valor == null || valor.isBlank();
    }

    private ResponseEntity<Map<String, String>> naoEncontrado(Long id) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("erro", "Livro com id " + id + " não encontrado"));
    }
}
