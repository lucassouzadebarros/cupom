package com.desafio.cupom.dto;

import com.desafio.cupom.domain.Cupom;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record RespostaCupom(
        Long id,
        String codigo,
        BigDecimal valorDesconto,
        LocalDate dataExpiracao,
        boolean excluido,
        LocalDateTime criadoEm,
        LocalDateTime atualizadoEm
) {

    public static RespostaCupom de(Cupom cupom) {
        return new RespostaCupom(
                cupom.getId(),
                cupom.getCodigo(),
                cupom.getValorDesconto(),
                cupom.getDataExpiracao(),
                cupom.isExcluido(),
                cupom.getCriadoEm(),
                cupom.getAtualizadoEm()
        );
    }
}
