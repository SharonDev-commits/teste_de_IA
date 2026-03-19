package com.itau.desafio.controller;

import com.itau.desafio.model.Transacao;
import com.itau.desafio.service.TransacaoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controller responsável pelos endpoints de Transação.
 */
@RestController
@RequestMapping("/transacao")
@Tag(name = "Transação", description = "Operações relacionadas a transações financeiras")
public class TransacaoController {

    private static final Logger log = LoggerFactory.getLogger(TransacaoController.class);

    private final TransacaoService transacaoService;

    public TransacaoController(TransacaoService transacaoService) {
        this.transacaoService = transacaoService;
    }

    /**
     * POST /transacao — recebe e valida uma transação.
     */
    @PostMapping
    @Operation(summary = "Receber transação", description = "Recebe e armazena uma transação válida")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Transação aceita"),
        @ApiResponse(responseCode = "422", description = "Transação inválida (valor negativo, data futura, etc.)"),
        @ApiResponse(responseCode = "400", description = "JSON malformado ou campos ausentes")
    })
    public ResponseEntity<Void> receberTransacao(@Valid @RequestBody Transacao transacao) {
        log.info("POST /transacao");
        try {
            transacaoService.adicionar(transacao);
            return ResponseEntity.status(201).build();
        } catch (IllegalArgumentException e) {
            log.warn("Transação rejeitada: {}", e.getMessage());
            return ResponseEntity.unprocessableEntity().build();
        }
    }

    /**
     * DELETE /transacao — apaga todas as transações.
     */
    @DeleteMapping
    @Operation(summary = "Limpar transações", description = "Remove todas as transações armazenadas em memória")
    @ApiResponse(responseCode = "200", description = "Transações removidas com sucesso")
    public ResponseEntity<Void> limparTransacoes() {
        log.info("DELETE /transacao");
        transacaoService.limpar();
        return ResponseEntity.ok().build();
    }
}
