package com.desafio.licencas.dto;

import java.math.BigDecimal;

import com.desafio.licencas.entity.Licenca;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

// DTO (Data Transfer Object) = o formato do JSON que ENTRA na API.
// Separar da entidade impede o cliente de mandar um "id" ou "percentualOcupacao".
// As anotações são conferidas pelo @Valid do controller ANTES de chegar no service;
// se alguma falhar, o Spring lança MethodArgumentNotValidException (vira 400).
//
// Os tipos são Integer e BigDecimal (objetos), não int: com int, um campo
// ausente no JSON viraria 0 em silêncio; com Integer, vira null e o @NotNull acusa.
public record LicencaRequest(

    @NotBlank(message = "O nome do software é obrigatório.")
    String nomeSoftware,

    @NotNull(message = "A quantidade contratada é obrigatória.")
    @Min(value = 0, message = "A quantidade contratada não pode ser negativa.")
    Integer quantidadeContratada,

    @NotNull(message = "A quantidade utilizada é obrigatória.")
    @Min(value = 0, message = "A quantidade utilizada não pode ser negativa.")
    Integer quantidadeUtilizada,

    @NotNull(message = "O valor mensal é obrigatório.")
    @DecimalMin(value = "0.0", message = "O valor mensal não pode ser negativo.")
    BigDecimal valorMensal
) {

    // Converte o JSON recebido na entidade que vai para o banco
    public Licenca paraLicenca() {
        return new Licenca(nomeSoftware.trim(), quantidadeContratada, quantidadeUtilizada, valorMensal);
    }
}
