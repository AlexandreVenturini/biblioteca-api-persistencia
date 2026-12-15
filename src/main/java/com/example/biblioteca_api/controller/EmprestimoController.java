package com.example.biblioteca_api.controller;

import com.example.biblioteca_api.dto.EmprestimoFiltro;
import com.example.biblioteca_api.dto.EmprestimoRequest;
import com.example.biblioteca_api.dto.EmprestimoResponse;
import com.example.biblioteca_api.service.EmprestimoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/emprestimos")
@RequiredArgsConstructor
public class EmprestimoController {

    private final EmprestimoService emprestimoService;

    @PostMapping
    public ResponseEntity<EmprestimoResponse> realizar(@Valid @RequestBody EmprestimoRequest request) {
        EmprestimoResponse criado = emprestimoService.realizar(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(criado.id())
                .toUri();

        return ResponseEntity.created(location).body(criado);
    }

    @GetMapping
    public PagedModel<EmprestimoResponse> listar(EmprestimoFiltro filtro,
                                                 @PageableDefault(sort = "dataEmprestimo",
                                                         direction = Sort.Direction.DESC) Pageable pageable) {
        return new PagedModel<>(emprestimoService.listar(filtro, pageable));
    }

    @GetMapping("/{id}")
    public EmprestimoResponse buscar(@PathVariable Long id) {
        return emprestimoService.buscarPorId(id);
    }

    @PostMapping("/{id}/devolucao")
    public EmprestimoResponse devolver(@PathVariable Long id) {
        return emprestimoService.devolver(id);
    }

    @GetMapping("/atrasados")
    public PagedModel<EmprestimoResponse> listarAtrasados(
            @PageableDefault(sort = "dataPrevistaDevolucao") Pageable pageable) {
        return new PagedModel<>(emprestimoService.listarAtrasados(pageable));
    }
}
