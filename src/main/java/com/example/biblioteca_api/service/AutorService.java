package com.example.biblioteca_api.service;

import com.example.biblioteca_api.dto.AutorRequest;
import com.example.biblioteca_api.dto.AutorResponse;
import com.example.biblioteca_api.model.Autor;
import com.example.biblioteca_api.repository.AutorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AutorService {

    private final AutorRepository autorRepository;

    public List<AutorResponse> listar(String nome) {
        List<Autor> autores = Objects.isNull(nome)
                ? autorRepository.findAll()
                : autorRepository.findByNomeContainingIgnoreCase(nome);

        return autores.stream()
                .map(AutorResponse::de)
                .toList();
    }

    @Transactional
    public AutorResponse cadastrar(AutorRequest request) {
        Autor autor = new Autor(request.nome(), request.nacionalidade());

        return AutorResponse.de(autorRepository.save(autor));
    }
}
