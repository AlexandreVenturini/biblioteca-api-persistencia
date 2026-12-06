package com.example.biblioteca_api.service;

import com.example.biblioteca_api.dto.LivroRanking;
import com.example.biblioteca_api.repository.EmprestimoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RelatorioService {

    private static final int PRIMEIRA_PAGINA = 0;

    private final EmprestimoRepository emprestimoRepository;

    public List<LivroRanking> livrosMaisEmprestados(int limite) {
        return emprestimoRepository.buscarLivrosMaisEmprestados(PageRequest.of(PRIMEIRA_PAGINA, limite));
    }
}
