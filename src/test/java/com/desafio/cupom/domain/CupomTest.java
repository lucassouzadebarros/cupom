package com.desafio.cupom.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.desafio.cupom.exception.ExcecaoDeNegocio;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class CupomTest {

    @Test
    void deveCriarCupomComCodigoSanitizadoEmMaiusculas() {
        Cupom cupom = Cupom.criar("ab-12@c3", new BigDecimal("15"), LocalDate.now().plusDays(10));

        assertThat(cupom.getCodigo()).isEqualTo("AB12C3");
        assertThat(cupom.getValorDesconto()).isEqualByComparingTo("15.00");
        assertThat(cupom.getDataExpiracao()).isEqualTo(LocalDate.now().plusDays(10));
        assertThat(cupom.isExcluido()).isFalse();
    }

    @Test
    void deveRejeitarCodigoComMenosDeSeisCaracteresAposSanitizacao() {
        assertThatThrownBy(() -> Cupom.criar("AB-12", new BigDecimal("10"), LocalDate.now().plusDays(1)))
                .isInstanceOf(ExcecaoDeNegocio.class)
                .hasMessage("Codigo do cupom deve conter exatamente 6 caracteres alfanumericos");
    }

    @Test
    void deveRejeitarCodigoComMaisDeSeisCaracteresAposSanitizacao() {
        assertThatThrownBy(() -> Cupom.criar("ABC-1234", new BigDecimal("10"), LocalDate.now().plusDays(1)))
                .isInstanceOf(ExcecaoDeNegocio.class)
                .hasMessage("Codigo do cupom deve conter exatamente 6 caracteres alfanumericos");
    }

    @Test
    void deveRejeitarDataDeExpiracaoNoPassado() {
        assertThatThrownBy(() -> Cupom.criar("ABC123", new BigDecimal("10"), LocalDate.now().minusDays(1)))
                .isInstanceOf(ExcecaoDeNegocio.class)
                .hasMessage("Data de expiracao nao pode estar no passado");
    }

    @Test
    void deveRejeitarDescontoMenorQueMinimo() {
        assertThatThrownBy(() -> Cupom.criar("ABC123", BigDecimal.ZERO, LocalDate.now().plusDays(1)))
                .isInstanceOf(ExcecaoDeNegocio.class)
                .hasMessage("Valor do desconto deve estar entre 0.01 e 100.00");
    }

    @Test
    void deveRejeitarDescontoMaiorQueMaximo() {
        assertThatThrownBy(() -> Cupom.criar("ABC123", new BigDecimal("100.01"), LocalDate.now().plusDays(1)))
                .isInstanceOf(ExcecaoDeNegocio.class)
                .hasMessage("Valor do desconto deve estar entre 0.01 e 100.00");
    }

    @Test
    void deveExcluirCupomDeFormaLogica() {
        Cupom cupom = Cupom.criar("ABC123", new BigDecimal("10"), LocalDate.now().plusDays(1));

        cupom.excluir();

        assertThat(cupom.isExcluido()).isTrue();
    }

    @Test
    void deveRejeitarExclusaoDeCupomJaExcluido() {
        Cupom cupom = Cupom.criar("ABC123", new BigDecimal("10"), LocalDate.now().plusDays(1));
        cupom.excluir();

        assertThatThrownBy(cupom::excluir)
                .isInstanceOf(ExcecaoDeNegocio.class)
                .hasMessage("Cupom ja excluido");
    }

    @Test
    void deveAtualizarCupomComRegrasDeDominio() {
        Cupom cupom = Cupom.criar("ABC123", new BigDecimal("10"), LocalDate.now().plusDays(1));

        cupom.atualizar("xy-98@z7", new BigDecimal("25.5"), LocalDate.now().plusDays(15));

        assertThat(cupom.getCodigo()).isEqualTo("XY98Z7");
        assertThat(cupom.getValorDesconto()).isEqualByComparingTo("25.50");
        assertThat(cupom.getDataExpiracao()).isEqualTo(LocalDate.now().plusDays(15));
    }
}
