package com.example.biblioteca_api.service;

import com.example.biblioteca_api.dto.LivroFiltro;
import com.example.biblioteca_api.dto.LivroRequest;
import com.example.biblioteca_api.dto.LivroResponse;
import com.example.biblioteca_api.dto.LivroResumoResponse;
import com.example.biblioteca_api.exception.ConflitoException;
import com.example.biblioteca_api.exception.RecursoNaoEncontradoException;
import com.example.biblioteca_api.model.Autor;
import com.example.biblioteca_api.model.Categoria;
import com.example.biblioteca_api.model.Livro;
import com.example.biblioteca_api.model.StatusEmprestimo;
import com.example.biblioteca_api.repository.AutorRepository;
import com.example.biblioteca_api.repository.CategoriaRepository;
import com.example.biblioteca_api.repository.EmprestimoRepository;
import com.example.biblioteca_api.repository.LivroRepository;
import com.example.biblioteca_api.repository.LivroSpecifications;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class LivroService {

    private final LivroRepository livroRepository;
    private final CategoriaRepository categoriaRepository;
    private final AutorRepository autorRepository;
    private final EmprestimoRepository emprestimoRepository;

    public Page<LivroResumoResponse> listar(LivroFiltro filtro, Pageable pageable) {
        return livroRepository.findAll(LivroSpecifications.comFiltro(filtro), pageable)
                .map(LivroResumoResponse::de);
    }

    public LivroResponse buscarPorId(Long id) {
        Livro livro = livroRepository.findDetalhadoById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Livro", id));

        return LivroResponse.de(livro);
    }

    @Transactional
    public LivroResponse cadastrar(LivroRequest request) {
        if (livroRepository.existsByIsbn(request.isbn())) {
            throw new ConflitoException("Já existe um livro com o ISBN " + request.isbn());
        }
        Livro livro = new Livro();
        preencher(livro, request);
        livro.setQuantidadeTotal(request.quantidadeTotal());
        livro.setQuantidadeDisponivel(request.quantidadeTotal());

        return LivroResponse.de(livroRepository.save(livro));
    }

    @Transactional
    public LivroResponse atualizar(Long id, LivroRequest request) {
        Livro livro = buscarLivro(id);
        if (livroRepository.existsByIsbnAndIdNot(request.isbn(), id)) {
            throw new ConflitoException("Já existe um livro com o ISBN " + request.isbn());
        }
        if (request.quantidadeTotal() < livro.getQuantidadeEmprestada()) {
            throw new ConflitoException("A quantidade total não pode ser menor que os "
                    + livro.getQuantidadeEmprestada() + " exemplares emprestados no momento");
        }
        preencher(livro, request);
        livro.alterarQuantidadeTotal(request.quantidadeTotal());

        return LivroResponse.de(livro);
    }

    @Transactional
    public void remover(Long id) {
        Livro livro = buscarLivro(id);
        if (emprestimoRepository.existsByLivroIdAndStatus(id, StatusEmprestimo.ATIVO)) {
            throw new ConflitoException("O livro " + livro.getTitulo()
                    + " possui empréstimo ativo e não pode ser removido");
        }
        livroRepository.delete(livro);
    }

    private void preencher(Livro livro, LivroRequest request) {
        livro.setTitulo(request.titulo());
        livro.setIsbn(request.isbn());
        livro.setAnoPublicacao(request.anoPublicacao());
        livro.setCategoria(buscarCategoria(request.categoriaId()));
        livro.setAutores(buscarAutores(request.autoresIds()));
    }

    private Livro buscarLivro(Long id) {
        return livroRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Livro", id));
    }

    private Categoria buscarCategoria(Long id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Categoria", id));
    }

    private Set<Autor> buscarAutores(Set<Long> ids) {
        List<Autor> encontrados = autorRepository.findAllById(ids);
        Set<Long> idsEncontrados = encontrados.stream()
                .map(Autor::getId)
                .collect(Collectors.toSet());
        ids.stream()
                .filter(id -> !idsEncontrados.contains(id))
                .findFirst()
                .ifPresent(id -> {
                    throw new RecursoNaoEncontradoException("Autor", id);
                });

        return new HashSet<>(encontrados);
    }
}
