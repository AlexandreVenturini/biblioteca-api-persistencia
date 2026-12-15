package com.example.biblioteca_api.exception;

public class RecursoNaoEncontradoException extends NegocioException {

    public RecursoNaoEncontradoException(String recurso, Long id) {
        super("Não existe " + recurso.toLowerCase() + " com id " + id);
    }
}
