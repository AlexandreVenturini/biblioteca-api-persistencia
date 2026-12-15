package com.example.biblioteca_api.repository;

import com.example.biblioteca_api.dto.LivroFiltro;
import com.example.biblioteca_api.model.Autor;
import com.example.biblioteca_api.model.Livro;
import jakarta.persistence.criteria.Join;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class LivroSpecifications {

    private static final int SEM_EXEMPLARES = 0;

    private LivroSpecifications() {
    }

    public static Specification<Livro> comFiltro(LivroFiltro filtro) {
        List<Specification<Livro>> especificacoes = new ArrayList<>();
        if (StringUtils.hasText(filtro.titulo())) {
            especificacoes.add(tituloContem(filtro.titulo()));
        }
        if (StringUtils.hasText(filtro.autor())) {
            especificacoes.add(autorContem(filtro.autor()));
        }
        if (Objects.nonNull(filtro.categoriaId())) {
            especificacoes.add(daCategoria(filtro.categoriaId()));
        }
        if (Objects.nonNull(filtro.disponivel())) {
            especificacoes.add(disponivel(filtro.disponivel()));
        }

        return Specification.allOf(especificacoes);
    }

    public static Specification<Livro> tituloContem(String titulo) {
        return (root, query, cb) -> cb.like(cb.lower(root.get("titulo")), comCuringas(titulo));
    }

    public static Specification<Livro> autorContem(String nome) {
        return (root, query, cb) -> {
            Join<Livro, Autor> autores = root.join("autores");
            query.distinct(true);

            return cb.like(cb.lower(autores.get("nome")), comCuringas(nome));
        };
    }

    public static Specification<Livro> daCategoria(Long categoriaId) {
        return (root, query, cb) -> cb.equal(root.get("categoria").get("id"), categoriaId);
    }

    public static Specification<Livro> disponivel(boolean disponivel) {
        return (root, query, cb) -> disponivel
                ? cb.greaterThan(root.get("quantidadeDisponivel"), SEM_EXEMPLARES)
                : cb.equal(root.get("quantidadeDisponivel"), SEM_EXEMPLARES);
    }

    private static String comCuringas(String texto) {
        return "%" + texto.trim().toLowerCase() + "%";
    }
}
