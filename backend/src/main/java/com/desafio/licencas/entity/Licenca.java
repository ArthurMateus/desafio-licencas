package com.desafio.licencas.entity;

import java.math.BigDecimal;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

// @Entity: cada objeto Licenca vira uma linha da tabela LICENCA no H2.
// É a mesma ideia de um model do Django/SQLAlchemy em Python.
@Entity
public class Licenca {

    // Chave primária: o banco gera o número sozinho (1, 2, 3...), como um CPF da licença
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String nomeSoftware;
    private int quantidadeContratada;
    private int quantidadeUtilizada;
    private BigDecimal valorMensal; // dinheiro é BigDecimal, nunca double

    protected Licenca() {
        // Construtor protegido para JPA: o Hibernate usa este para montar o objeto lido do banco
    }

    public Licenca(String nomeSoftware, int quantidadeContratada, int quantidadeUtilizada, BigDecimal valorMensal) {
        this.id = null; // O ID será gerado automaticamente pelo banco de dados
        this.nomeSoftware = nomeSoftware;
        this.quantidadeContratada = quantidadeContratada;
        this.quantidadeUtilizada = quantidadeUtilizada;
        this.valorMensal = valorMensal;
    }

    // Como a classe não tem setters, a alteração fica num único método.
    // Assim ninguém troca só um campo e deixa a licença pela metade.
    // O id não muda: é ele que diz qual linha do banco será atualizada.
    public void atualizar(String nomeSoftware, int quantidadeContratada, int quantidadeUtilizada, BigDecimal valorMensal) {
        this.nomeSoftware = nomeSoftware;
        this.quantidadeContratada = quantidadeContratada;
        this.quantidadeUtilizada = quantidadeUtilizada;
        this.valorMensal = valorMensal;
    }

    public Long getId() {
        return id;
    }

    public String getNomeSoftware() {
        return nomeSoftware;
    }

    public BigDecimal getValorMensal() {
        return valorMensal;
    }

    public int getQuantidadeContratada() {
        return quantidadeContratada;
    }

    public int getQuantidadeUtilizada() {
        return quantidadeUtilizada;
    }

    // Não é coluna do banco: é calculado na hora. O Jackson chama todo getXxx()
    // ao montar o JSON, por isso "percentualOcupacao" aparece na resposta.
    public BigDecimal getPercentualOcupacao() {
        if (quantidadeContratada == 0) {
            return BigDecimal.ZERO; // Evita divisão por zero
        }
        return BigDecimal.valueOf((double) quantidadeUtilizada / quantidadeContratada * 100);
    }
}
