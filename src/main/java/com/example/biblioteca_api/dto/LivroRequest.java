package com.example.biblioteca_api.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.Set;

public record LivroRequest(

        @NotBlank(message = "O título é obrigatório")
        @Size(max = 150, message = "O título deve ter no máximo 150 caracteres")
        String titulo,

        @NotBlank(message = "O ISBN é obrigatório")
        @Pattern(regexp = "\\d{13}", message = "O ISBN deve ter 13 dígitos")
        String isbn,

        @NotNull(message = "O ano de publicação é obrigatório")
        @Min(value = LivroRequest.ANO_MINIMO_PUBLICACAO,
                message = "O ano de publicação deve ser a partir de " + LivroRequest.ANO_MINIMO_PUBLICACAO)
        Integer anoPublicacao,

        @NotNull(message = "A quantidade é obrigatória")
        @Positive(message = "A quantidade deve ser maior que zero")
        Integer quantidadeTotal,

        @NotNull(message = "A categoria é obrigatória")
        @Positive(message = "O id da categoria deve ser maior que zero")
        Long categoriaId,

        @NotEmpty(message = "O livro deve ter pelo menos um autor")
        Set<@NotNull(message = "O id do autor é obrigatório")
            @Positive(message = "O id do autor deve ser maior que zero") Long> autoresIds
) {

    public static final int ANO_MINIMO_PUBLICACAO = 1450;
}
