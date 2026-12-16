package com.desafio.licencas.exception;

// Exceção própria para "id não existe".
// Ter um tipo só para isso deixa o GlobalExceptionHandler transformá-la em 404,
// enquanto IllegalArgumentException (regra violada) continua virando 400.
// Em Python seria: class LicencaNaoEncontrada(Exception): ...
public class LicencaNaoEncontradaException extends RuntimeException {

    public LicencaNaoEncontradaException(Long id) {
        super("Licença com id " + id + " não encontrada.");
    }
}
