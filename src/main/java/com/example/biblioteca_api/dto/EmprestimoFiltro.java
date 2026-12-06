package com.example.biblioteca_api.dto;

import com.example.biblioteca_api.model.StatusEmprestimo;

public record EmprestimoFiltro(
        Long leitorId,
        StatusEmprestimo status
) {
}
