package com.example.biblioteca_api.repository;

import com.example.biblioteca_api.dto.LivroRanking;
import com.example.biblioteca_api.model.Emprestimo;
import com.example.biblioteca_api.model.StatusEmprestimo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface EmprestimoRepository extends JpaRepository<Emprestimo, Long>, JpaSpecificationExecutor<Emprestimo> {

    @Override
    @EntityGraph(attributePaths = {"livro", "leitor"})
    Page<Emprestimo> findAll(Specification<Emprestimo> especificacao, Pageable pageable);

    @EntityGraph(attributePaths = {"livro", "leitor"})
    Page<Emprestimo> findByStatusAndDataPrevistaDevolucaoBefore(StatusEmprestimo status, LocalDate data,
                                                                Pageable pageable);

    @EntityGraph(attributePaths = {"livro", "leitor"})
    Optional<Emprestimo> findDetalhadoById(Long id);

    long countByLeitorIdAndStatus(Long leitorId, StatusEmprestimo status);

    boolean existsByLivroIdAndStatus(Long livroId, StatusEmprestimo status);

    boolean existsByLeitorIdAndStatus(Long leitorId, StatusEmprestimo status);

    boolean existsByLeitorIdAndStatusAndDataPrevistaDevolucaoBefore(Long leitorId, StatusEmprestimo status,
                                                                     LocalDate data);

    @Query("""
            select new com.example.biblioteca_api.dto.LivroRanking(l.id, l.titulo, count(e))
            from Emprestimo e
            join e.livro l
            group by l.id, l.titulo
            order by count(e) desc, l.titulo
            """)
    List<LivroRanking> buscarLivrosMaisEmprestados(Pageable pageable);
}
