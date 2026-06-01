package com.desafio.cupom.service;

import com.desafio.cupom.domain.Cupom;
import com.desafio.cupom.dto.AtualizarCupomRequisicao;
import com.desafio.cupom.dto.CriarCupomRequisicao;
import com.desafio.cupom.dto.RespostaCupom;
import com.desafio.cupom.exception.ExcecaoDeNegocio;
import com.desafio.cupom.exception.ExcecaoRecursoNaoEncontrado;
import com.desafio.cupom.repository.CupomRepository;
import java.util.List;
import java.util.Objects;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CupomService {

    private final CupomRepository cupomRepository;

    public CupomService(CupomRepository cupomRepository) {
        this.cupomRepository = cupomRepository;
    }

    @Transactional
    public RespostaCupom criar(CriarCupomRequisicao requisicao) {
        Cupom cupom = Cupom.criar(requisicao.codigo(), requisicao.valorDesconto(), requisicao.dataExpiracao());
        garantirCodigoDisponivel(cupom.getCodigo(), null);
        return RespostaCupom.de(cupomRepository.salvar(cupom));
    }

    @Transactional(readOnly = true)
    public List<RespostaCupom> buscarTodos() {
        return cupomRepository.buscarTodos()
                .stream()
                .map(RespostaCupom::de)
                .toList();
    }

    @Transactional(readOnly = true)
    public RespostaCupom buscarPorId(Long id) {
        return RespostaCupom.de(buscarCupomAtivoPorId(id));
    }

    @Transactional
    public RespostaCupom atualizar(Long id, AtualizarCupomRequisicao requisicao) {
        Cupom cupom = buscarCupomAtivoPorId(id);
        cupom.atualizar(requisicao.codigo(), requisicao.valorDesconto(), requisicao.dataExpiracao());
        garantirCodigoDisponivel(cupom.getCodigo(), cupom.getId());
        return RespostaCupom.de(cupomRepository.salvar(cupom));
    }

    @Transactional
    public void excluir(Long id) {
        Cupom cupom = buscarCupomAtivoPorId(id);
        cupom.excluir();
        cupomRepository.salvar(cupom);
    }

    private Cupom buscarCupomAtivoPorId(Long id) {
        return cupomRepository.buscarPorId(id)
                .orElseThrow(() -> new ExcecaoRecursoNaoEncontrado("Cupom nao encontrado"));
    }

    private void garantirCodigoDisponivel(String codigo, Long idCupomAtual) {
        cupomRepository.buscarPorCodigo(codigo)
                .filter(cupomExistente -> idCupomAtual == null || !Objects.equals(cupomExistente.getId(), idCupomAtual))
                .ifPresent(cupomExistente -> {
                    throw new ExcecaoDeNegocio("Codigo do cupom ja existe");
                });
    }
}
