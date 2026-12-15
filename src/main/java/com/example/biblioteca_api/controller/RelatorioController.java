package com.example.biblioteca_api.controller;

import com.example.biblioteca_api.dto.LivroRanking;
import com.example.biblioteca_api.service.RelatorioService;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/relatorios")
@RequiredArgsConstructor
public class RelatorioController {

    private static final int LIMITE_MINIMO = 1;
    private static final int LIMITE_MAXIMO = 50;

    private final RelatorioService relatorioService;

    @GetMapping("/livros-mais-emprestados")
    public List<LivroRanking> livrosMaisEmprestados(
            @RequestParam(defaultValue = "${biblioteca.relatorios.limite-padrao}")
            @Min(value = LIMITE_MINIMO, message = "O limite deve ser no mínimo " + LIMITE_MINIMO)
            @Max(value = LIMITE_MAXIMO, message = "O limite deve ser no máximo " + LIMITE_MAXIMO)
            int limite) {
        return relatorioService.livrosMaisEmprestados(limite);
    }
}
