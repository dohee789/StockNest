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
public class MyStockDTO {

    private String id;
    private long totalBuyPrice;

    @Min(value = 1, message = "수량은 1 이상이어야 합니다")
    private int amount;

    @NotBlank(message = "고객 ID는 필수입니다")
    private String customerId;

    @NotBlank(message = "종목 코드는 필수입니다")
    private String stockCode;

    private long buyPrice;
    private String name;
    private long nowPrice;
    private long sellPrice;
    private String orderType;
}
