package dev.stocknest.controller;

import dev.stocknest.model.dto.TradeHistoryDTO;
import dev.stocknest.service.TradeHistoryService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/trade-history")
public class TradeHistoryController {

    private final TradeHistoryService tradeHistoryService;

    public TradeHistoryController(TradeHistoryService tradeHistoryService) {
        this.tradeHistoryService = tradeHistoryService;
    }

    @GetMapping
    public ResponseEntity<Page<TradeHistoryDTO>> getTradeHistory(
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        String customerId = authentication.getName();
        Page<TradeHistoryDTO> histories = tradeHistoryService.findByCustomerId(customerId, PageRequest.of(page, size));
        return ResponseEntity.ok(histories);
    }

    @PostMapping
    public ResponseEntity<?> getTradeHistoryLegacy(@RequestBody java.util.Map<String, String> body) {
        try {
            String customerId = body.get("customerId");
            List<TradeHistoryDTO> histories = tradeHistoryService.findByCustomerId(customerId);
            return ResponseEntity.ok().body(histories);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
