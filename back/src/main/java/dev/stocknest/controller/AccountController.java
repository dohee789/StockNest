package dev.stocknest.controller;

import dev.stocknest.model.dto.AccountDTO;
import dev.stocknest.model.dto.ApiResponse;
import dev.stocknest.model.dto.MyStockDTO;
import dev.stocknest.model.entity.Account;
import dev.stocknest.service.AccountService;
import dev.stocknest.service.MyStockService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService;
    private final MyStockService myStockService;

    @PostMapping("/account")
    public ResponseEntity<ApiResponse<AccountDTO>> insertAccount(@RequestBody AccountDTO accountDTO) {
        accountService.insertAccount(accountDTO);
        return ResponseEntity.ok(ApiResponse.ok("계좌 생성 성공", accountDTO));
    }

    @PostMapping("/info/account")
    public ResponseEntity<ApiResponse<AccountDTO>> getAccountInfo(@RequestBody AccountDTO account) {
        Account acc = accountService.findByCustomerId(account);
        List<MyStockDTO> mystock = myStockService.findAllMyStockByCustomerId(account.getCustomerId());

        long sumTotalNowPrice = mystock.stream()
                .mapToLong(s -> s.getNowPrice() * s.getAmount())
                .sum();

        if (acc == null || acc.getSeedMoney() == 0) {
            return ResponseEntity.status(404).body(ApiResponse.error("계좌가 없습니다"));
        }
        return ResponseEntity.ok(ApiResponse.ok(AccountDTO.builder()
                .id(acc.getId())
                .name(acc.getName())
                .deposit(acc.getDeposit())
                .seedMoney(acc.getSeedMoney())
                .sumTotalNowPrice(sumTotalNowPrice)
                .build()));
    }

    @PutMapping("/info/account")
    public ResponseEntity<ApiResponse<Void>> updateAccount(@RequestBody AccountDTO account) {
        accountService.updateAccount(account);
        return ResponseEntity.ok(ApiResponse.ok("계좌 수정 성공"));
    }

    @DeleteMapping("/info/account")
    public ResponseEntity<ApiResponse<Void>> deleteAccount(@RequestBody AccountDTO account) {
        accountService.deleteAccount(account);
        return ResponseEntity.ok(ApiResponse.ok("계좌 삭제 성공"));
    }

    @PostMapping("/account/reset")
    public ResponseEntity<ApiResponse<Void>> resetAccount(@RequestBody AccountDTO account) {
        accountService.resetAccount(account.getCustomerId());
        return ResponseEntity.ok(ApiResponse.ok("계좌 초기화 성공"));
    }
}
