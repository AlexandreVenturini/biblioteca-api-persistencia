package com.example.biblioteca_api.dto;

public record LivroRanking(
        Long livroId,
        String titulo,
        Long totalEmprestimos
) {
}
