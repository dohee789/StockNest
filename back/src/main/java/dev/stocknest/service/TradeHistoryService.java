package dev.stocknest.service;

import dev.stocknest.model.dto.TradeHistoryDTO;
import dev.stocknest.model.entity.TradeHistory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface TradeHistoryService {
    void save(TradeHistory tradeHistory);
    List<TradeHistoryDTO> findByCustomerId(String customerId);
    Page<TradeHistoryDTO> findByCustomerId(String customerId, Pageable pageable);
}
