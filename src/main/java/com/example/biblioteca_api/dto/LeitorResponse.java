package com.example.biblioteca_api.dto;

import com.example.biblioteca_api.model.Leitor;
import com.example.biblioteca_api.model.TipoLeitor;

import java.time.LocalDateTime;

public record LeitorResponse(
        Long id,
        String nome,
        String email,
        String telefone,
        TipoLeitor tipo,
        EnderecoResponse endereco,
        LocalDateTime criadoEm
) {

    public static LeitorResponse de(Leitor leitor) {
        return new LeitorResponse(
                leitor.getId(),
                leitor.getNome(),
                leitor.getEmail(),
                leitor.getTelefone(),
                leitor.getTipo(),
                EnderecoResponse.de(leitor.getEndereco()),
                leitor.getCriadoEm()
        );
    }
}
