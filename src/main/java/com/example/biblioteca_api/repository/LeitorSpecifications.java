package com.example.biblioteca_api.repository;

import com.example.biblioteca_api.dto.LeitorFiltro;
import com.example.biblioteca_api.model.Leitor;
import com.example.biblioteca_api.model.TipoLeitor;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class LeitorSpecifications {

    private LeitorSpecifications() {
    }

    public static Specification<Leitor> comFiltro(LeitorFiltro filtro) {
        List<Specification<Leitor>> especificacoes = new ArrayList<>();
        if (StringUtils.hasText(filtro.nome())) {
            especificacoes.add(nomeContem(filtro.nome()));
        }
        if (Objects.nonNull(filtro.tipo())) {
            especificacoes.add(doTipo(filtro.tipo()));
        }

        return Specification.allOf(especificacoes);
    }

    public static Specification<Leitor> nomeContem(String nome) {
        return (root, query, cb) -> cb.like(cb.lower(root.get("nome")),
                "%" + nome.trim().toLowerCase() + "%");
    }

    public static Specification<Leitor> doTipo(TipoLeitor tipo) {
        return (root, query, cb) -> cb.equal(root.get("tipo"), tipo);
    }
}
