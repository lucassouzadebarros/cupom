package com.desafio.cupom.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.desafio.cupom.domain.Cupom;
import com.desafio.cupom.dto.AtualizarCupomRequisicao;
import com.desafio.cupom.dto.CriarCupomRequisicao;
import com.desafio.cupom.dto.RespostaCupom;
import com.desafio.cupom.exception.ExcecaoDeNegocio;
import com.desafio.cupom.exception.ExcecaoRecursoNaoEncontrado;
import com.desafio.cupom.repository.CupomRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class CupomServiceTest {

    @Mock
    private CupomRepository cupomRepository;

    @InjectMocks
    private CupomService cupomService;

    @Test
    void deveCriarCupomQuandoCodigoEstaDisponivel() {
        CriarCupomRequisicao requisicao = new CriarCupomRequisicao(
                "ab-12@c3",
                new BigDecimal("20"),
                LocalDate.now().plusDays(10)
        );
        when(cupomRepository.buscarPorCodigo("AB12C3")).thenReturn(Optional.empty());
        when(cupomRepository.salvar(any(Cupom.class))).thenAnswer(invocacao -> invocacao.getArgument(0));

        RespostaCupom resposta = cupomService.criar(requisicao);

        assertThat(resposta.codigo()).isEqualTo("AB12C3");
        assertThat(resposta.valorDesconto()).isEqualByComparingTo("20.00");
        verify(cupomRepository).salvar(any(Cupom.class));
    }

    @Test
    void deveRejeitarCriacaoQuandoCodigoJaExiste() {
        CriarCupomRequisicao requisicao = new CriarCupomRequisicao(
                "ABC123",
                new BigDecimal("20"),
                LocalDate.now().plusDays(10)
        );
        Cupom cupomExistente = Cupom.criar("ABC123", new BigDecimal("10"), LocalDate.now().plusDays(5));
        when(cupomRepository.buscarPorCodigo("ABC123")).thenReturn(Optional.of(cupomExistente));

        assertThatThrownBy(() -> cupomService.criar(requisicao))
                .isInstanceOf(ExcecaoDeNegocio.class)
                .hasMessage("Codigo do cupom ja existe");

        verify(cupomRepository, never()).salvar(any(Cupom.class));
    }

    @Test
    void deveListarCupons() {
        Cupom cupom = Cupom.criar("ABC123", new BigDecimal("10"), LocalDate.now().plusDays(5));
        when(cupomRepository.buscarTodos()).thenReturn(List.of(cupom));

        List<RespostaCupom> resposta = cupomService.buscarTodos();

        assertThat(resposta).hasSize(1);
        assertThat(resposta.get(0).codigo()).isEqualTo("ABC123");
    }

    @Test
    void deveAtualizarCupomQuandoCodigoPertenceAoMesmoCupom() {
        Cupom cupom = Cupom.criar("ABC123", new BigDecimal("10"), LocalDate.now().plusDays(5));
        ReflectionTestUtils.setField(cupom, "id", 1L);
        when(cupomRepository.buscarPorId(1L)).thenReturn(Optional.of(cupom));
        when(cupomRepository.buscarPorCodigo("ABC123")).thenReturn(Optional.of(cupom));
        when(cupomRepository.salvar(any(Cupom.class))).thenAnswer(invocacao -> invocacao.getArgument(0));

        RespostaCupom resposta = cupomService.atualizar(
                1L,
                new AtualizarCupomRequisicao("ABC123", new BigDecimal("12.5"), LocalDate.now().plusDays(8))
        );

        assertThat(resposta.codigo()).isEqualTo("ABC123");
        assertThat(resposta.valorDesconto()).isEqualByComparingTo("12.50");
    }

    @Test
    void deveExcluirCupom() {
        Cupom cupom = Cupom.criar("ABC123", new BigDecimal("10"), LocalDate.now().plusDays(5));
        when(cupomRepository.buscarPorId(1L)).thenReturn(Optional.of(cupom));

        cupomService.excluir(1L);

        assertThat(cupom.isExcluido()).isTrue();
        verify(cupomRepository).salvar(cupom);
    }

    @Test
    void deveRejeitarExclusaoQuandoCupomNaoExiste() {
        when(cupomRepository.buscarPorId(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> cupomService.excluir(99L))
                .isInstanceOf(ExcecaoRecursoNaoEncontrado.class)
                .hasMessage("Cupom nao encontrado");

        verify(cupomRepository, never()).salvar(any(Cupom.class));
    }
}
