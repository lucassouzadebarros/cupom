package com.desafio.cupom.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;

public record AtualizarCupomRequisicao(
        @NotBlank(message = "codigo e obrigatorio")
        @Size(max = 30, message = "codigo deve conter no maximo 30 caracteres antes da sanitizacao")
        String codigo,

        @NotNull(message = "valorDesconto e obrigatorio")
        @DecimalMin(value = "0.01", message = "valorDesconto deve ser maior ou igual a 0.01")
        @DecimalMax(value = "100.00", message = "valorDesconto deve ser menor ou igual a 100.00")
        BigDecimal valorDesconto,

        @NotNull(message = "dataExpiracao e obrigatoria")
        @FutureOrPresent(message = "dataExpiracao nao pode estar no passado")
        LocalDate dataExpiracao
) {
}
