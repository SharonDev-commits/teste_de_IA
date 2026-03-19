package com.itau.desafio.controller;

import com.itau.desafio.model.Estatistica;
import com.itau.desafio.service.TransacaoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controller responsável pelo endpoint de Estatísticas.
 */
@RestController
@RequestMapping("/estatistica")
@Tag(name = "Estatística", description = "Retorna estatísticas das transações recentes")
public class EstatisticaController {

    private static final Logger log = LoggerFactory.getLogger(EstatisticaController.class);

    private final TransacaoService transacaoService;

    public EstatisticaController(TransacaoService transacaoService) {
        this.transacaoService = transacaoService;
    }

    /**
     * GET /estatistica — retorna estatísticas dos últimos 60 segundos (configurável).
     */
    @GetMapping
    @Operation(
        summary = "Calcular estatísticas",
        description = "Retorna count, sum, avg, min e max das transações na janela de tempo configurada"
    )
    @ApiResponse(responseCode = "200", description = "Estatísticas calculadas com sucesso")
    public ResponseEntity<Estatistica> calcularEstatisticas() {
        log.info("GET /estatistica");
        Estatistica estatistica = transacaoService.calcularEstatisticas();
        return ResponseEntity.ok(estatistica);
    }
}
