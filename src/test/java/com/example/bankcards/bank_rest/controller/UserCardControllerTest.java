package com.example.bankcards.bank_rest.controller;

import com.example.bankcards.bank_rest.dto.CreateCardResponseDto;
import com.example.bankcards.bank_rest.dto.RestPageImpl;
import com.example.bankcards.bank_rest.dto.UserGetCardInfoResponseDto;
import com.example.bankcards.bank_rest.service.UserService;
import com.example.bankcards.bank_rest.util.card.CardUtil;
import com.example.bankcards.bank_rest.util.security.login.LoginUtil;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.type.TypeFactory;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.nimbusds.jwt.SignedJWT;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.json.JsonParserFactory;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@ComponentScan("com.example")
@AutoConfigureMockMvc
class UserCardControllerTest
{
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private LoginUtil loginUtil;
    @Autowired
    private UserService userService;
    @Autowired
    private CardUtil cardUtil;

    private final ObjectMapper objectMapper = new ObjectMapper()
                                                      .registerModule(new JavaTimeModule());

    private String user1_username = "user1";
    private String user1_password = "user1";
    private String user2_username = "user2";
    private String user2_password = "user2";

    @Test
    @Order(Integer.MIN_VALUE)
    void getCardsListForEmptyDatabase() throws Exception
    {
        mockMvc.perform(
                get(
                    "/api/v1/cards/list"
                )
                        .param("page", String.valueOf(0))
                        .param("size", String.valueOf(100))
                        .contentType(MediaType.APPLICATION_JSON)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + loginUtil.obtainJwt(user1_username, user1_password))
        ).andExpect(status().isOk()).andExpect(jsonPath("$.content", hasSize(0)));
    }

    @Test
    void getCardsListAsUnauthorized() throws Exception
    {
        mockMvc.perform(
                get(
                    "/api/v1/cards/list"
                )
                        .contentType(MediaType.APPLICATION_JSON)
        ).andExpect(status().isUnauthorized());
    }

    @Test
    void getCardsListForNonEmptyDatabase() throws Exception
    {
        List<CreateCardResponseDto> cards = cardUtil.createCardsForUser(user1_username, 10);

        mockMvc.perform(
                get(
                        "/api/v1/cards/list"
                )
                        .param("page", String.valueOf(0))
                        .param("size", String.valueOf(100))
                        .contentType(MediaType.APPLICATION_JSON)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + loginUtil.obtainJwt(user1_username, user1_password))
        ).andExpect(status().isOk()).andExpect(jsonPath("$.content", hasSize(10)));
    }

    @Test
    void getCardInfo() throws Exception
    {
        List<CreateCardResponseDto> cards = cardUtil.createCardsForUser(user1_username, 10);

        mockMvc.perform(
                get(
                        "/api/v1/cards/" + cards.get(0).cardNumber()
                )
                        .contentType(MediaType.APPLICATION_JSON)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + loginUtil.obtainJwt(user1_username, user1_password))
        ).andExpect(status().isOk()).andDo(result ->
                                           {
                                               assertEquals(
                                                       cards.get(0).cardNumber(),
                                                       objectMapper.readValue(
                                                               result.getResponse().getContentAsString(),
                                                               UserGetCardInfoResponseDto.class
                                                       ).number()
                                               );
                                           });
    }

    @Test
    void getCardInfoUnauthorized() throws Exception
    {
        List<CreateCardResponseDto> cards = cardUtil.createCardsForUser(user1_username, 10);

        mockMvc.perform(
                get(
                        "/api/v1/cards/" + cards.get(0).cardNumber()
                )
                .contentType(MediaType.APPLICATION_JSON)
        ).andExpect(status().isUnauthorized());
    }

    @Test
    void getCardInfoAsOtherUser() throws Exception
    {
        List<CreateCardResponseDto> cards = cardUtil.createCardsForUser(user1_username, 10);

        mockMvc.perform(
                get(
                        "/api/v1/cards/" + cards.get(0).cardNumber()
                )
                .contentType(MediaType.APPLICATION_JSON)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + loginUtil.obtainJwt(user2_username, user2_password))
        ).andExpect(status().isForbidden());
    }

    @Test
    void getCardInfoForNonExistentCard() throws Exception
    {
        mockMvc.perform(
                get(
                        "/api/v1/cards/1234123412341234"
                )
                .contentType(MediaType.APPLICATION_JSON)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + loginUtil.obtainJwt(user2_username, user2_password))
        ).andExpect(status().isNotFound());
    }

    @Test
    void getCardInfoWithJwtWithInvalidSignature() throws Exception
    {
        mockMvc.perform(
                get(
                        "/api/v1/cards/1234123412341234"
                )
                .contentType(MediaType.APPLICATION_JSON)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " +
                                                           loginUtil.obtainSelfSignedJWT(user1_username)
                )
        ).andExpect(status().isUnauthorized());
    }
}