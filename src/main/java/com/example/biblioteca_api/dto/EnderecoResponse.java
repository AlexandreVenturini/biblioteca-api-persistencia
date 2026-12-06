package com.example.biblioteca_api.dto;

import com.example.biblioteca_api.model.Endereco;

public record EnderecoResponse(
        String logradouro,
        String cidade,
        String uf,
        String cep
) {

    public static EnderecoResponse de(Endereco endereco) {
        return new EnderecoResponse(endereco.getLogradouro(), endereco.getCidade(),
                endereco.getUf(), endereco.getCep());
    }
}
