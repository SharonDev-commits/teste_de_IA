package com.itau.desafio.service;

import com.itau.desafio.model.Estatistica;
import com.itau.desafio.model.Transacao;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Serviço responsável por armazenar transações em memória e calcular estatísticas.
 *
 * Utiliza CopyOnWriteArrayList para garantir thread-safety sem uso de banco de dados.
 */
@Service
public class TransacaoService {

    private static final Logger log = LoggerFactory.getLogger(TransacaoService.class);

    // Janela de tempo em segundos (configurável via application.properties)
    @Value("${estatistica.janela-segundos:60}")
    private int janelaSegundos;

    // Armazenamento em memória - thread-safe
    private final List<Transacao> transacoes = new CopyOnWriteArrayList<>();

    /**
     * Valida e armazena uma transação.
     *
     * @param transacao a transação recebida
     * @throws IllegalArgumentException se a transação for inválida (valor negativo, data futura, etc.)
     */
    public void adicionar(Transacao transacao) {
        log.info("Recebendo transação: valor={}, dataHora={}", transacao.getValor(), transacao.getDataHora());

        validar(transacao);

        transacoes.add(transacao);
        log.info("Transação aceita e armazenada. Total em memória: {}", transacoes.size());
    }

    /**
     * Remove todas as transações da memória.
     */
    public void limpar() {
        int total = transacoes.size();
        transacoes.clear();
        log.info("Todas as transações foram removidas. Total removido: {}", total);
    }

    /**
     * Calcula estatísticas das transações dentro da janela de tempo configurada.
     *
     * @return Estatistica com count, sum, avg, min e max (todos zeros se não houver transações)
     */
    public Estatistica calcularEstatisticas() {
        long inicio = System.nanoTime();

        OffsetDateTime agora = OffsetDateTime.now();
        OffsetDateTime limiteInferior = agora.minusSeconds(janelaSegundos);

        // Filtra apenas transações dentro da janela de tempo
        DoubleSummaryStatistics stats = transacoes.stream()
                .filter(t -> t.getDataHora().isAfter(limiteInferior) && !t.getDataHora().isAfter(agora))
                .mapToDouble(t -> t.getValor().doubleValue())
                .summaryStatistics();

        long duracaoNs = System.nanoTime() - inicio;
        log.info("Estatísticas calculadas em {} ns. Transações na janela: {}", duracaoNs, stats.getCount());

        if (stats.getCount() == 0) {
            return new Estatistica(); // retorna tudo zerado
        }

        return new Estatistica(
                stats.getCount(),
                stats.getSum(),
                stats.getAverage(),
                stats.getMin(),
                stats.getMax()
        );
    }

    // -----------------------------------------------------------------------
    // Validações internas
    // -----------------------------------------------------------------------

    private void validar(Transacao transacao) {
        OffsetDateTime agora = OffsetDateTime.now();

        if (transacao.getDataHora().isAfter(agora)) {
            log.warn("Transação rejeitada: dataHora no futuro ({})", transacao.getDataHora());
            throw new IllegalArgumentException("A dataHora não pode estar no futuro");
        }

        // Valor negativo já é barrado pela anotação @PositiveOrZero no modelo,
        // mas validamos novamente aqui por segurança
        if (transacao.getValor().doubleValue() < 0) {
            log.warn("Transação rejeitada: valor negativo ({})", transacao.getValor());
            throw new IllegalArgumentException("O valor não pode ser negativo");
        }
    }
}
