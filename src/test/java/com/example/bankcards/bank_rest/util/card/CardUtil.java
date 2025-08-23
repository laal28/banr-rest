package com.example.bankcards.bank_rest.util.card;

import com.example.bankcards.bank_rest.dto.CreateCardRequestDto;
import com.example.bankcards.bank_rest.dto.CreateCardResponseDto;
import com.example.bankcards.bank_rest.entity.User;
import com.example.bankcards.bank_rest.service.UserService;
import com.example.bankcards.bank_rest.util.security.login.LoginUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestComponent;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.LinkedList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@TestComponent
public class CardUtil
{
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private LoginUtil loginUtil;
    @Autowired
    private UserService userService;

    private final ObjectMapper objectMapper = new ObjectMapper()
                                                      .registerModule(new JavaTimeModule());

    private String admin_username = "admin";
    private String admin_password = "admin";

    public List<CreateCardResponseDto> createCardsForUser(String ownerUsername, int count) throws Exception
    {
        User user1 = userService.findUserByUsername(ownerUsername);
        List<CreateCardResponseDto> cards = new LinkedList<>();
        for(int i = 0; i < count; i++)
            mockMvc.perform(
                    post(
                            "/api/v1/card/management/create"
                    )
                            .header(HttpHeaders.AUTHORIZATION,
                                    "Bearer " + loginUtil.obtainJwt(admin_username, admin_password))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(
                                    objectMapper.writeValueAsString(
                                            new CreateCardRequestDto(
                                                    user1.getUuid()
                                            )
                                    )
                            )
            ).andExpect(status().isOk()).andDo(result ->
                                               {
                                                   var card = objectMapper.readValue(
                                                           result.getResponse().getContentAsString(),
                                                           CreateCardResponseDto.class
                                                   );
                                                   assertNotNull(card);
                                                   assertNotNull(card.cardNumber());
                                                   assertEquals(card.ownerUuid(), user1.getUuid());
                                                   cards.add(card);
                                               });

        return cards;
    }
}
