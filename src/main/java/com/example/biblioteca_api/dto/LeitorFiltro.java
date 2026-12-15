package com.example.biblioteca_api.dto;

import com.example.biblioteca_api.model.TipoLeitor;

public record LeitorFiltro(
        String nome,
        TipoLeitor tipo
) {
}
