package com.desafio.cupom.controller;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.desafio.cupom.dto.AtualizarCupomRequisicao;
import com.desafio.cupom.dto.CriarCupomRequisicao;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class CupomControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void deveCriarCupomERetornarCabecalhoLocation() throws Exception {
        CriarCupomRequisicao requisicao = new CriarCupomRequisicao(
                "in-10@a1",
                new BigDecimal("10"),
                LocalDate.now().plusDays(20)
        );

        mockMvc.perform(post("/cupons")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requisicao)))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.codigo").value("IN10A1"))
                .andExpect(jsonPath("$.valorDesconto").value(10.00))
                .andExpect(jsonPath("$.excluido").value(false));
    }

    @Test
    void deveRejeitarRequisicaoInvalidaComErrosDeCampo() throws Exception {
        CriarCupomRequisicao requisicao = new CriarCupomRequisicao(
                "",
                BigDecimal.ZERO,
                LocalDate.now().minusDays(1)
        );

        mockMvc.perform(post("/cupons")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requisicao)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Falha de validacao"))
                .andExpect(jsonPath("$.errosDeCampo[*].campo", hasItem("codigo")))
                .andExpect(jsonPath("$.errosDeCampo[*].campo", hasItem("valorDesconto")))
                .andExpect(jsonPath("$.errosDeCampo[*].campo", hasItem("dataExpiracao")));
    }

    @Test
    void deveBuscarApenasCuponsAtivosAposExclusaoLogica() throws Exception {
        long id = criarCupomERetornarId("dl-20@a2");

        mockMvc.perform(delete("/cupons/{id}", id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/cupons/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensagem").value("Cupom nao encontrado"));
    }

    @Test
    void deveAtualizarCupom() throws Exception {
        long id = criarCupomERetornarId("up-30@a3");
        AtualizarCupomRequisicao requisicao = new AtualizarCupomRequisicao(
                "up-31@b4",
                new BigDecimal("31.5"),
                LocalDate.now().plusDays(30)
        );

        mockMvc.perform(put("/cupons/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requisicao)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.codigo").value("UP31B4"))
                .andExpect(jsonPath("$.valorDesconto").value(31.50));
    }

    @Test
    void deveListarCupons() throws Exception {
        criarCupomERetornarId("ls-40@a4");

        mockMvc.perform(get("/cupons"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(org.hamcrest.Matchers.greaterThanOrEqualTo(1))));
    }

    @Test
    void deveExporDocumentacaoOpenApi() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title").value("API de Cupons"));
    }

    private long criarCupomERetornarId(String codigo) throws Exception {
        CriarCupomRequisicao requisicao = new CriarCupomRequisicao(
                codigo,
                new BigDecimal("10"),
                LocalDate.now().plusDays(20)
        );

        MvcResult resultado = mockMvc.perform(post("/cupons")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requisicao)))
                .andExpect(status().isCreated())
                .andReturn();

        JsonNode json = objectMapper.readTree(resultado.getResponse().getContentAsString());
        return json.get("id").asLong();
    }
}
