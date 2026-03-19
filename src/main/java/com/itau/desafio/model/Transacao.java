package com.itau.desafio.model;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

/**
 * Representa uma transação financeira recebida pela API.
 */
public class Transacao {

    @NotNull(message = "O campo 'valor' é obrigatório")
    @PositiveOrZero(message = "O campo 'valor' deve ser maior ou igual a zero")
    private BigDecimal valor;

    @NotNull(message = "O campo 'dataHora' é obrigatório")
    private OffsetDateTime dataHora;

    public Transacao() {}

    public Transacao(BigDecimal valor, OffsetDateTime dataHora) {
        this.valor = valor;
        this.dataHora = dataHora;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public void setValor(BigDecimal valor) {
        this.valor = valor;
    }

    public OffsetDateTime getDataHora() {
        return dataHora;
    }

    public void setDataHora(OffsetDateTime dataHora) {
        this.dataHora = dataHora;
    }
}
