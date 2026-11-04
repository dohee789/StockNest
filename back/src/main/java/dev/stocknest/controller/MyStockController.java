package dev.stocknest.controller;

import dev.stocknest.model.dto.ApiResponse;
import dev.stocknest.model.dto.MyStockDTO;
import dev.stocknest.service.MyStockService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/stocks")
@RequiredArgsConstructor
public class MyStockController {

    private final MyStockService myStockService;

    @PostMapping("/buy-stock")
    public ResponseEntity<ApiResponse<Void>> buyStock(@Valid @RequestBody MyStockDTO myStockDTO) {
        myStockService.buyStock(myStockDTO);
        return ResponseEntity.ok(ApiResponse.ok("매수 성공"));
    }

    @PostMapping("/sell-stock")
    public ResponseEntity<ApiResponse<Void>> sellStock(@Valid @RequestBody MyStockDTO myStockDTO) {
        myStockService.sellStock(myStockDTO);
        return ResponseEntity.ok(ApiResponse.ok("매도 성공"));
    }

    @PostMapping("/my-stock")
    public ResponseEntity<ApiResponse<List<MyStockDTO>>> getMyStocks(@RequestBody MyStockDTO myStock) {
        List<MyStockDTO> myStocks = myStockService.findAllMyStockByCustomerId(myStock.getCustomerId());
        return ResponseEntity.ok(ApiResponse.ok(myStocks));
    }
}
