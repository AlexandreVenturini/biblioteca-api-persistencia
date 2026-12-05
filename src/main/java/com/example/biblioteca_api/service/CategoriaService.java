package com.example.biblioteca_api.service;

import com.example.biblioteca_api.dto.CategoriaRequest;
import com.example.biblioteca_api.dto.CategoriaResponse;
import com.example.biblioteca_api.exception.ConflitoException;
import com.example.biblioteca_api.exception.RecursoNaoEncontradoException;
import com.example.biblioteca_api.model.Categoria;
import com.example.biblioteca_api.repository.CategoriaRepository;
import com.example.biblioteca_api.repository.LivroRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;
    private final LivroRepository livroRepository;

    public Page<CategoriaResponse> listar(Pageable pageable) {
        return categoriaRepository.findAll(pageable)
                .map(CategoriaResponse::de);
    }

    @Transactional
    public CategoriaResponse cadastrar(CategoriaRequest request) {
        if (categoriaRepository.existsByNomeIgnoreCase(request.nome())) {
            throw new ConflitoException("Já existe uma categoria com o nome " + request.nome());
        }
        Categoria categoria = new Categoria(request.nome(), request.descricao());

        return CategoriaResponse.de(categoriaRepository.save(categoria));
    }

    @Transactional
    public void remover(Long id) {
        Categoria categoria = categoriaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Categoria", id));
        if (livroRepository.existsByCategoriaId(id)) {
            throw new ConflitoException("A categoria " + categoria.getNome()
                    + " possui livros e não pode ser removida");
        }
        categoriaRepository.delete(categoria);
    }
}
