package com.desafio.cupom.exception;

import java.time.Instant;
import java.util.List;
import org.springframework.http.HttpStatus;

public record RespostaErroApi(
        Instant dataHora,
        int status,
        String erro,
        String mensagem,
        String caminho,
        List<RespostaErroCampo> errosDeCampo
) {

    public static RespostaErroApi de(HttpStatus status, String mensagem, String caminho) {
        return new RespostaErroApi(
                Instant.now(),
                status.value(),
                status.getReasonPhrase(),
                mensagem,
                caminho,
                List.of()
        );
    }

    public static RespostaErroApi comCampos(
            HttpStatus status,
            String mensagem,
            String caminho,
            List<RespostaErroCampo> errosDeCampo
    ) {
        return new RespostaErroApi(
                Instant.now(),
                status.value(),
                status.getReasonPhrase(),
                mensagem,
                caminho,
                errosDeCampo
        );
    }
}
