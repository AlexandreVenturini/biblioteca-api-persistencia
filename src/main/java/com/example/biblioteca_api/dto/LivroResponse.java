package com.example.biblioteca_api.dto;

import com.example.biblioteca_api.model.Autor;
import com.example.biblioteca_api.model.Livro;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

public record LivroResponse(
        Long id,
        String titulo,
        String isbn,
        Integer anoPublicacao,
        CategoriaResponse categoria,
        List<AutorResponse> autores,
        Integer quantidadeTotal,
        Integer quantidadeDisponivel,
        LocalDateTime criadoEm
) {

    public static LivroResponse de(Livro livro) {
        List<AutorResponse> autores = livro.getAutores().stream()
                .sorted(Comparator.comparing(Autor::getNome))
                .map(AutorResponse::de)
                .toList();

        return new LivroResponse(
                livro.getId(),
                livro.getTitulo(),
                livro.getIsbn(),
                livro.getAnoPublicacao(),
                CategoriaResponse.de(livro.getCategoria()),
                autores,
                livro.getQuantidadeTotal(),
                livro.getQuantidadeDisponivel(),
                livro.getCriadoEm()
        );
    }
}
