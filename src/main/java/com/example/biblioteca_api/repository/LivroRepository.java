package com.example.biblioteca_api.repository;

import com.example.biblioteca_api.model.Livro;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface LivroRepository extends JpaRepository<Livro, Long>, JpaSpecificationExecutor<Livro> {

    @Override
    @EntityGraph(attributePaths = "categoria")
    Page<Livro> findAll(Specification<Livro> especificacao, Pageable pageable);

    @EntityGraph(attributePaths = {"categoria", "autores"})
    Optional<Livro> findDetalhadoById(Long id);

    boolean existsByIsbn(String isbn);

    boolean existsByIsbnAndIdNot(String isbn, Long id);

    boolean existsByCategoriaId(Long categoriaId);
}
