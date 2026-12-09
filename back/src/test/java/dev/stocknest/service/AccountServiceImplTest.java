package dev.stocknest.service;

import dev.stocknest.model.dto.AccountDTO;
import dev.stocknest.model.entity.Account;
import dev.stocknest.model.entity.Customer;
import dev.stocknest.repository.AccountRepository;
import dev.stocknest.repository.TradeHistoryRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.*;

@ExtendWith(MockitoExtension.class)
class AccountServiceImplTest {

    @InjectMocks
    private AccountServiceImpl accountService;

    @Mock private AccountRepository accountRepository;
    @Mock private CustomerService customerService;
    @Mock private MyStockService myStockService;
    @Mock private TradeHistoryRepository tradeHistoryRepository;

    @Test
    @DisplayName("계좌 개설 - 신규 생성")
    void insertAccount_new() {
        Customer customer = Customer.builder().id("cust-1").name("테스트").build();
        given(customerService.findById("cust-1")).willReturn(customer);
        given(accountRepository.findByCustomerId("cust-1")).willReturn(Optional.empty());
        given(accountRepository.save(any(Account.class))).willAnswer(i -> i.getArgument(0));

        AccountDTO dto = new AccountDTO();
        dto.setCustomerId("cust-1");
        dto.setName("테스트 계좌");
        dto.setDeposit(10_000_000);
        dto.setSeedMoney(10_000_000);

        accountService.insertAccount(dto);

        then(accountRepository).should().save(any(Account.class));
    }

    @Test
    @DisplayName("계좌 개설 - 시드머니 0인 기존 계좌 업데이트")
    void insertAccount_updateExistingZeroSeed() {
        Customer customer = Customer.builder().id("cust-1").build();
        Account existing = Account.builder().id("acc-1").name("old").deposit(0).seedMoney(0).customer(customer).build();

        given(customerService.findById("cust-1")).willReturn(customer);
        given(accountRepository.findByCustomerId("cust-1")).willReturn(Optional.of(existing));
        given(accountRepository.save(any(Account.class))).willAnswer(i -> i.getArgument(0));

        AccountDTO dto = new AccountDTO();
        dto.setCustomerId("cust-1");
        dto.setName("업데이트 계좌");
        dto.setDeposit(5_000_000);
        dto.setSeedMoney(5_000_000);

        accountService.insertAccount(dto);

        assertThat(existing.getName()).isEqualTo("업데이트 계좌");
        assertThat(existing.getDeposit()).isEqualTo(5_000_000);
    }

    @Test
    @DisplayName("계좌 초기화 - 예수금을 시드머니로 복원")
    void resetAccount_success() {
        Account account = Account.builder()
                .id("acc-1").deposit(1_000_000).seedMoney(10_000_000).build();

        given(accountRepository.findByCustomerId("cust-1")).willReturn(Optional.of(account));
        given(accountRepository.save(any(Account.class))).willAnswer(i -> i.getArgument(0));

        accountService.resetAccount("cust-1");

        assertThat(account.getDeposit()).isEqualTo(10_000_000);
        then(myStockService).should().deleteByCustomerId("cust-1");
        then(tradeHistoryRepository).should().deleteAllByCustomerId("cust-1");
    }

    @Test
    @DisplayName("계좌 초기화 - 계좌 없을 때 예외")
    void resetAccount_notFound() {
        given(accountRepository.findByCustomerId("none")).willReturn(Optional.empty());

        assertThatThrownBy(() -> accountService.resetAccount("none"))
                .isInstanceOf(RuntimeException.class);
    }

    @Test
    @DisplayName("계좌 조회 - 없을 때 null 반환")
    void findByCustomerId_returnsNull() {
        given(accountRepository.findByCustomerId("none")).willReturn(Optional.empty());

        AccountDTO dto = new AccountDTO();
        dto.setCustomerId("none");

        Account result = accountService.findByCustomerId(dto);
        assertThat(result).isNull();
    }
}
