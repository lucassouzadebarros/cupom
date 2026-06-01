package com.desafio.cupom.exception;

import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class TratadorGlobalDeExcecoes {

    @ExceptionHandler(ExcecaoDeNegocio.class)
    public ResponseEntity<RespostaErroApi> tratarExcecaoDeNegocio(
            ExcecaoDeNegocio excecao,
            HttpServletRequest requisicao
    ) {
        HttpStatus status = HttpStatus.BAD_REQUEST;
        return ResponseEntity.status(status)
                .body(RespostaErroApi.de(status, excecao.getMessage(), requisicao.getRequestURI()));
    }

    @ExceptionHandler(ExcecaoRecursoNaoEncontrado.class)
    public ResponseEntity<RespostaErroApi> tratarExcecaoRecursoNaoEncontrado(
            ExcecaoRecursoNaoEncontrado excecao,
            HttpServletRequest requisicao
    ) {
        HttpStatus status = HttpStatus.NOT_FOUND;
        return ResponseEntity.status(status)
                .body(RespostaErroApi.de(status, excecao.getMessage(), requisicao.getRequestURI()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<RespostaErroApi> tratarExcecaoValidacao(
            MethodArgumentNotValidException excecao,
            HttpServletRequest requisicao
    ) {
        List<RespostaErroCampo> errosDeCampo = excecao.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(erroCampo -> new RespostaErroCampo(erroCampo.getField(), erroCampo.getDefaultMessage()))
                .toList();

        HttpStatus status = HttpStatus.BAD_REQUEST;
        return ResponseEntity.status(status)
                .body(RespostaErroApi.comCampos(
                        status,
                        "Falha de validacao",
                        requisicao.getRequestURI(),
                        errosDeCampo
                ));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<RespostaErroApi> tratarMensagemIlegivel(
            HttpMessageNotReadableException excecao,
            HttpServletRequest requisicao
    ) {
        HttpStatus status = HttpStatus.BAD_REQUEST;
        return ResponseEntity.status(status)
                .body(RespostaErroApi.de(status, "Corpo da requisicao invalido", requisicao.getRequestURI()));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<RespostaErroApi> tratarViolacaoIntegridade(
            DataIntegrityViolationException excecao,
            HttpServletRequest requisicao
    ) {
        HttpStatus status = HttpStatus.CONFLICT;
        return ResponseEntity.status(status)
                .body(RespostaErroApi.de(
                        status,
                        "Cupom nao pode ser salvo por dados duplicados ou invalidos",
                        requisicao.getRequestURI()
                ));
    }
}
