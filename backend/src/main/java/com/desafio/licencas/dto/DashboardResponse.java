package com.desafio.licencas.dto;

import java.math.BigDecimal;

// Formato do JSON que SAI em GET /dashboard.
// record = classe só de dados (parecida com @dataclass(frozen=True) do Python):
// o Java gera construtor, getters, equals e toString sozinho.
public record DashboardResponse(
    int totalLicencas,
    int totalContratado,
    int totalUtilizado,
    double percentualOcupacao,
    BigDecimal custoMensalTotal
) {
}
