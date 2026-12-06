package com.example.biblioteca_api.dto;

import com.example.biblioteca_api.model.Autor;
import com.example.biblioteca_api.model.Livro;

import java.util.List;

public record LivroResumoResponse(
        Long id,
        String titulo,
        String isbn,
        String categoria,
        List<String> autores,
        Integer quantidadeTotal,
        Integer quantidadeDisponivel
) {

    public static LivroResumoResponse de(Livro livro) {
        List<String> autores = livro.getAutores().stream()
                .map(Autor::getNome)
                .sorted()
                .toList();

        return new LivroResumoResponse(
                livro.getId(),
                livro.getTitulo(),
                livro.getIsbn(),
                livro.getCategoria().getNome(),
                autores,
                livro.getQuantidadeTotal(),
                livro.getQuantidadeDisponivel()
        );
    }
}
