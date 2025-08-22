package com.example.bankcards.bank_rest.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "JWT response")
public record GetTokenResponseDto(
        @Schema(description = "JWT", example = "eyJhbGciOiJIUzI1NiJ9.eyJpc3MiOiJzZWN1cml0eS5qd3QuaXNzdWVyLXVybCIsInN1YiI6ImFkbWluIiwiZXhwIjoxNzU1ODc3MTYyLCJpYXQiOjE3NTU4NzM1NjIsInNjb3BlIjpbIkFETUlOIl19.TfjPXfjxJva-NPw5T-HgI28lLI86fQ1uImJ9zH-D3eQ")
        String jwt
){}
