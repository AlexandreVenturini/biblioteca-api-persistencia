package com.example.biblioteca_api.dto;

public record LivroFiltro(
        String titulo,
        String autor,
        Long categoriaId,
        Boolean disponivel
) {
}
