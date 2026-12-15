package com.example.biblioteca_api.repository;

import com.example.biblioteca_api.dto.EmprestimoFiltro;
import com.example.biblioteca_api.model.Emprestimo;
import com.example.biblioteca_api.model.StatusEmprestimo;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class EmprestimoSpecifications {

    private EmprestimoSpecifications() {
    }

    public static Specification<Emprestimo> comFiltro(EmprestimoFiltro filtro) {
        List<Specification<Emprestimo>> especificacoes = new ArrayList<>();
        if (Objects.nonNull(filtro.leitorId())) {
            especificacoes.add(doLeitor(filtro.leitorId()));
        }
        if (Objects.nonNull(filtro.status())) {
            especificacoes.add(comStatus(filtro.status()));
        }

        return Specification.allOf(especificacoes);
    }

    public static Specification<Emprestimo> doLeitor(Long leitorId) {
        return (root, query, cb) -> cb.equal(root.get("leitor").get("id"), leitorId);
    }

    public static Specification<Emprestimo> comStatus(StatusEmprestimo status) {
        return (root, query, cb) -> cb.equal(root.get("status"), status);
    }
}
