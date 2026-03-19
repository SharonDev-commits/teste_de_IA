package com.itau.desafio;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.OffsetDateTime;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class TransacaoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @BeforeEach
    void limpar() throws Exception {
        mockMvc.perform(delete("/transacao"));
    }

    // ------------------------------------------------------------------
    // POST /transacao
    // ------------------------------------------------------------------

    @Test
    @DisplayName("POST /transacao → 201 com transação válida")
    void postTransacaoValida() throws Exception {
        String json = """
            {
              "valor": 123.45,
              "dataHora": "%s"
            }
            """.formatted(OffsetDateTime.now().minusSeconds(5));

        mockMvc.perform(post("/transacao")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isCreated());
    }

    @Test
    @DisplayName("POST /transacao → 422 com dataHora no futuro")
    void postTransacaoFutura() throws Exception {
        String json = """
            {
              "valor": 50.00,
              "dataHora": "%s"
            }
            """.formatted(OffsetDateTime.now().plusHours(1));

        mockMvc.perform(post("/transacao")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    @DisplayName("POST /transacao → 422 com valor negativo")
    void postTransacaoValorNegativo() throws Exception {
        String json = """
            {
              "valor": -10.00,
              "dataHora": "%s"
            }
            """.formatted(OffsetDateTime.now().minusSeconds(5));

        mockMvc.perform(post("/transacao")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    @DisplayName("POST /transacao → 422 com campos ausentes")
    void postTransacaoCamposAusentes() throws Exception {
        String json = "{}";

        mockMvc.perform(post("/transacao")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    @DisplayName("POST /transacao → 400 com JSON malformado")
    void postTransacaoJsonInvalido() throws Exception {
        mockMvc.perform(post("/transacao")
                .contentType(MediaType.APPLICATION_JSON)
                .content("isso-nao-e-json"))
                .andExpect(status().isBadRequest());
    }

    // ------------------------------------------------------------------
    // DELETE /transacao
    // ------------------------------------------------------------------

    @Test
    @DisplayName("DELETE /transacao → 200 OK")
    void deleteTransacao() throws Exception {
        mockMvc.perform(delete("/transacao"))
                .andExpect(status().isOk());
    }

    // ------------------------------------------------------------------
    // GET /estatistica
    // ------------------------------------------------------------------

    @Test
    @DisplayName("GET /estatistica → 200 com todos os campos")
    void getEstatisticaRetornaCampos() throws Exception {
        mockMvc.perform(get("/estatistica"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.count").exists())
                .andExpect(jsonPath("$.sum").exists())
                .andExpect(jsonPath("$.avg").exists())
                .andExpect(jsonPath("$.min").exists())
                .andExpect(jsonPath("$.max").exists());
    }

    @Test
    @DisplayName("GET /estatistica → count=0 quando sem transações")
    void getEstatisticaVazia() throws Exception {
        mockMvc.perform(get("/estatistica"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.count").value(0))
                .andExpect(jsonPath("$.sum").value(0.0))
                .andExpect(jsonPath("$.avg").value(0.0));
    }
}
