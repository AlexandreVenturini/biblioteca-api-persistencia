package com.example.biblioteca_api.dto;

import com.example.biblioteca_api.model.TipoLeitor;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record LeitorRequest(

        @NotBlank(message = "O nome é obrigatório")
        @Size(max = 100, message = "O nome deve ter no máximo 100 caracteres")
        String nome,

        @NotBlank(message = "O e-mail é obrigatório")
        @Email(message = "O e-mail deve ter um formato válido")
        @Size(max = 120, message = "O e-mail deve ter no máximo 120 caracteres")
        String email,

        @Pattern(regexp = "\\d{10,11}", message = "O telefone deve ter 10 ou 11 dígitos, com DDD e sem formatação")
        String telefone,

        @NotNull(message = "O tipo é obrigatório (ALUNO ou PROFESSOR)")
        TipoLeitor tipo,

        @NotNull(message = "O endereço é obrigatório")
        @Valid
        EnderecoRequest endereco
) {
}
