package dev.stocknest.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class TokenResponseDTO {

    private String accessToken;
    private String refreshToken;
    private String customerId;
    private String name;
    private String email;
}
