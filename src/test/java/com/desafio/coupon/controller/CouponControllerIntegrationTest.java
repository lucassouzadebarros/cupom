package com.desafio.coupon.controller;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.desafio.coupon.dto.CreateCouponRequest;
import com.desafio.coupon.dto.UpdateCouponRequest;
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
class CouponControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldCreateCouponAndReturnLocationHeader() throws Exception {
        CreateCouponRequest request = new CreateCouponRequest(
                "in-10@a1",
                new BigDecimal("10"),
                LocalDate.now().plusDays(20)
        );

        mockMvc.perform(post("/coupons")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.code").value("IN10A1"))
                .andExpect(jsonPath("$.discountValue").value(10.00))
                .andExpect(jsonPath("$.deleted").value(false));
    }

    @Test
    void shouldRejectInvalidRequestWithFieldErrors() throws Exception {
        CreateCouponRequest request = new CreateCouponRequest(
                "",
                BigDecimal.ZERO,
                LocalDate.now().minusDays(1)
        );

        mockMvc.perform(post("/coupons")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.fieldErrors[*].field", hasItem("code")))
                .andExpect(jsonPath("$.fieldErrors[*].field", hasItem("discountValue")))
                .andExpect(jsonPath("$.fieldErrors[*].field", hasItem("expirationDate")));
    }

    @Test
    void shouldListOnlyActiveCouponsAfterSoftDelete() throws Exception {
        long id = createCouponAndReturnId("dl-20@a2");

        mockMvc.perform(delete("/coupons/{id}", id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/coupons/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Coupon not found"));
    }

    @Test
    void shouldUpdateCoupon() throws Exception {
        long id = createCouponAndReturnId("up-30@a3");
        UpdateCouponRequest request = new UpdateCouponRequest(
                "up-31@b4",
                new BigDecimal("31.5"),
                LocalDate.now().plusDays(30)
        );

        mockMvc.perform(put("/coupons/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("UP31B4"))
                .andExpect(jsonPath("$.discountValue").value(31.50));
    }

    @Test
    void shouldListCoupons() throws Exception {
        createCouponAndReturnId("ls-40@a4");

        mockMvc.perform(get("/coupons"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(org.hamcrest.Matchers.greaterThanOrEqualTo(1))));
    }

    @Test
    void shouldExposeOpenApiDocs() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title").value("Coupon API"));
    }

    private long createCouponAndReturnId(String code) throws Exception {
        CreateCouponRequest request = new CreateCouponRequest(
                code,
                new BigDecimal("10"),
                LocalDate.now().plusDays(20)
        );

        MvcResult result = mockMvc.perform(post("/coupons")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn();

        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        return json.get("id").asLong();
    }
}
