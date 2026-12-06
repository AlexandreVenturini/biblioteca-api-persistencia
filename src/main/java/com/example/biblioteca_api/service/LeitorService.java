package com.example.biblioteca_api.service;

import com.example.biblioteca_api.dto.EnderecoRequest;
import com.example.biblioteca_api.dto.LeitorFiltro;
import com.example.biblioteca_api.dto.LeitorRequest;
import com.example.biblioteca_api.dto.LeitorResponse;
import com.example.biblioteca_api.exception.ConflitoException;
import com.example.biblioteca_api.exception.RecursoNaoEncontradoException;
import com.example.biblioteca_api.model.Endereco;
import com.example.biblioteca_api.model.Leitor;
import com.example.biblioteca_api.model.StatusEmprestimo;
import com.example.biblioteca_api.repository.EmprestimoRepository;
import com.example.biblioteca_api.repository.LeitorRepository;
import com.example.biblioteca_api.repository.LeitorSpecifications;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class LeitorService {

    private final LeitorRepository leitorRepository;
    private final EmprestimoRepository emprestimoRepository;

    public Page<LeitorResponse> listar(LeitorFiltro filtro, Pageable pageable) {
        return leitorRepository.findAll(LeitorSpecifications.comFiltro(filtro), pageable)
                .map(LeitorResponse::de);
    }

    public LeitorResponse buscarPorId(Long id) {
        return LeitorResponse.de(buscarLeitor(id));
    }

    @Transactional
    public LeitorResponse cadastrar(LeitorRequest request) {
        if (leitorRepository.existsByEmailIgnoreCase(request.email())) {
            throw new ConflitoException("Já existe um leitor com o e-mail " + request.email());
        }
        Leitor leitor = new Leitor();
        preencher(leitor, request);

        return LeitorResponse.de(leitorRepository.save(leitor));
    }

    @Transactional
    public LeitorResponse atualizar(Long id, LeitorRequest request) {
        Leitor leitor = buscarLeitor(id);
        if (leitorRepository.existsByEmailIgnoreCaseAndIdNot(request.email(), id)) {
            throw new ConflitoException("Já existe um leitor com o e-mail " + request.email());
        }
        preencher(leitor, request);

        return LeitorResponse.de(leitor);
    }

    @Transactional
    public void remover(Long id) {
        Leitor leitor = buscarLeitor(id);
        if (emprestimoRepository.existsByLeitorIdAndStatus(id, StatusEmprestimo.ATIVO)) {
            throw new ConflitoException("O leitor " + leitor.getNome()
                    + " possui empréstimo ativo e não pode ser removido");
        }
        leitorRepository.delete(leitor);
    }

    private void preencher(Leitor leitor, LeitorRequest request) {
        leitor.setNome(request.nome());
        leitor.setEmail(request.email());
        leitor.setTelefone(request.telefone());
        leitor.setTipo(request.tipo());
        leitor.setEndereco(paraEndereco(request.endereco()));
    }

    private Endereco paraEndereco(EnderecoRequest endereco) {
        return new Endereco(endereco.logradouro(), endereco.cidade(), endereco.uf(), endereco.cep());
    }

    private Leitor buscarLeitor(Long id) {
        return leitorRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Leitor", id));
    }
}
