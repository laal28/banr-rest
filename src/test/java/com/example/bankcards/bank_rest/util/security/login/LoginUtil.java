package com.example.bankcards.bank_rest.util.security.login;

import com.example.bankcards.bank_rest.dto.GetTokenRequestDto;
import com.example.bankcards.bank_rest.dto.GetTokenResponseDto;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestComponent;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.web.servlet.MockMvc;

import java.util.HashMap;
import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@TestComponent
public class LoginUtil
{

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper()
                                                      .registerModule(new JavaTimeModule());

    private final Map<String, String> tokenCache = new HashMap<>();

    public String obtainJwt(String username, String password) throws Exception
    {
        if(tokenCache.containsKey(username))
            return tokenCache.get(username);

        MockHttpServletResponse mapResponseEntity =
                mockMvc.perform(
                        post(
                                "/api/v1/authenticate"
                        )
                                .contentType(MediaType.APPLICATION_JSON_VALUE)
                                .content(
                                        objectMapper.writeValueAsString(
                                                new GetTokenRequestDto(username, password)
                                        )
                                )
                ).andExpect(status().isOk()).andReturn().getResponse();

        String token = objectMapper.readValue(mapResponseEntity.getContentAsString(), GetTokenResponseDto.class).jwt();

        tokenCache.put(username, token);

        return token;
    }
}
