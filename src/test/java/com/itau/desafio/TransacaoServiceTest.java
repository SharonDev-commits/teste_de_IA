package com.itau.desafio;

import com.itau.desafio.model.Estatistica;
import com.itau.desafio.model.Transacao;
import com.itau.desafio.service.TransacaoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class TransacaoServiceTest {

    @Autowired
    private TransacaoService service;

    @BeforeEach
    void limparAntesDeCadaTeste() {
        service.limpar();
    }

    // ------------------------------------------------------------------
    // Testes de adição de transações
    // ------------------------------------------------------------------

    @Test
    @DisplayName("Deve aceitar transação com valor zero")
    void deveAceitarTransacaoComValorZero() {
        Transacao t = new Transacao(BigDecimal.ZERO, OffsetDateTime.now().minusSeconds(5));
        assertDoesNotThrow(() -> service.adicionar(t));
    }

    @Test
    @DisplayName("Deve aceitar transação com valor positivo")
    void deveAceitarTransacaoComValorPositivo() {
        Transacao t = new Transacao(new BigDecimal("100.50"), OffsetDateTime.now().minusSeconds(10));
        assertDoesNotThrow(() -> service.adicionar(t));
    }

    @Test
    @DisplayName("Deve rejeitar transação com dataHora no futuro")
    void deveRejeitarTransacaoFutura() {
        Transacao t = new Transacao(new BigDecimal("50.00"), OffsetDateTime.now().plusMinutes(1));
        assertThrows(IllegalArgumentException.class, () -> service.adicionar(t));
    }

    // ------------------------------------------------------------------
    // Testes de estatísticas
    // ------------------------------------------------------------------

    @Test
    @DisplayName("Deve retornar zeros quando não há transações")
    void deveRetornarZerosQuandoSemTransacoes() {
        Estatistica est = service.calcularEstatisticas();

        assertEquals(0, est.getCount());
        assertEquals(0.0, est.getSum());
        assertEquals(0.0, est.getAvg());
        assertEquals(0.0, est.getMin());
        assertEquals(0.0, est.getMax());
    }

    @Test
    @DisplayName("Deve calcular estatísticas corretamente com transações recentes")
    void deveCalcularEstatisticasCorretas() {
        service.adicionar(new Transacao(new BigDecimal("10.00"), OffsetDateTime.now().minusSeconds(5)));
        service.adicionar(new Transacao(new BigDecimal("20.00"), OffsetDateTime.now().minusSeconds(10)));
        service.adicionar(new Transacao(new BigDecimal("30.00"), OffsetDateTime.now().minusSeconds(15)));

        Estatistica est = service.calcularEstatisticas();

        assertEquals(3, est.getCount());
        assertEquals(60.0, est.getSum(), 0.001);
        assertEquals(20.0, est.getAvg(), 0.001);
        assertEquals(10.0, est.getMin(), 0.001);
        assertEquals(30.0, est.getMax(), 0.001);
    }

    @Test
    @DisplayName("Deve ignorar transações fora da janela de tempo")
    void deveIgnorarTransacoesAntigas() {
        // Transação dentro da janela
        service.adicionar(new Transacao(new BigDecimal("100.00"), OffsetDateTime.now().minusSeconds(30)));
        // Transação fora da janela (mais de 60s)
        service.adicionar(new Transacao(new BigDecimal("999.99"), OffsetDateTime.now().minusSeconds(120)));

        Estatistica est = service.calcularEstatisticas();

        assertEquals(1, est.getCount());
        assertEquals(100.0, est.getSum(), 0.001);
    }

    @Test
    @DisplayName("Deve limpar todas as transações")
    void deveLimparTodasAsTransacoes() {
        service.adicionar(new Transacao(new BigDecimal("50.00"), OffsetDateTime.now().minusSeconds(5)));
        service.limpar();

        Estatistica est = service.calcularEstatisticas();
        assertEquals(0, est.getCount());
    }
}
