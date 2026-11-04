package dev.stocknest.model.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class AccountDTO {

    private String id;
    private String name;
    private long deposit;

    @Min(value = 1, message = "시드머니는 1원 이상이어야 합니다")
    private long seedMoney;

    @NotBlank(message = "고객 ID는 필수입니다")
    private String customerId;

    private long sumTotalNowPrice;
}
