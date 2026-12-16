package com.desafio.licencas.exception;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

// É o "catch" de toda a aplicação: quando um controller ou service lança uma
// exceção, o Spring procura aqui o método com o @ExceptionHandler daquele tipo
// e devolve o JSON de erro com o status certo.
//
// Formato que o frontend espera: { "mensagem": "...", "campos": { "campo": "motivo" } }
@RestControllerAdvice
public class GlobalExceptionHandler {

    // 400: regra de negócio violada (lançada no LicencaService)
    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, Object> tratar(IllegalArgumentException e) {
        return Map.of("mensagem", e.getMessage());
    }

    // 404: id que não existe
    @ExceptionHandler(LicencaNaoEncontradaException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Map<String, Object> tratarNaoEncontrada(LicencaNaoEncontradaException e) {
        return Map.of("mensagem", e.getMessage());
    }

    // 400: alguma anotação do LicencaRequest falhou.
    // Junta cada campo com o seu motivo, ex.: { "valorMensal": "O valor mensal é obrigatório." }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, Object> tratarValidacao(MethodArgumentNotValidException e) {
        // LinkedHashMap mantém a ordem de inserção, como o dict do Python
        Map<String, String> campos = new LinkedHashMap<>();
        e.getBindingResult().getFieldErrors()
                .forEach(erro -> campos.put(erro.getField(), erro.getDefaultMessage()));
        return Map.of("mensagem", "Dados inválidos.", "campos", campos);
    }

    // 400: JSON malformado ou com tipo errado (ex.: "abc" onde se espera número)
    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, Object> tratarJsonInvalido(HttpMessageNotReadableException e) {
        return Map.of("mensagem", "JSON inválido ou com tipos incorretos.");
    }

    // 400: id que não é número, ex.: /licencas/abc
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, Object> tratarTipoInvalido(MethodArgumentTypeMismatchException e) {
        return Map.of("mensagem", "Parâmetro inválido: " + e.getName() + ".");
    }
}
