package dev.stocknest.service;

import dev.stocknest.component.StockDataComponent;
import dev.stocknest.exception.AccountNotFoundException;
import dev.stocknest.model.dto.MyStockDTO;
import dev.stocknest.model.entity.Account;
import dev.stocknest.model.entity.Customer;
import dev.stocknest.model.entity.MyStock;
import dev.stocknest.model.entity.TradeHistory;
import dev.stocknest.repository.AccountRepository;
import dev.stocknest.repository.CustomerRepository;
import dev.stocknest.repository.MyStockRepository;
import dev.stocknest.repository.TradeHistoryRepository;
import io.micrometer.core.instrument.Counter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.*;

@ExtendWith(MockitoExtension.class)
class MyStockServiceImplTest {

    @InjectMocks
    private MyStockServiceImpl myStockService;

    @Mock private MyStockRepository myStockRepository;
    @Mock private CustomerRepository customerRepository;
    @Mock private AccountRepository accountRepository;
    @Mock private StockDataComponent stockDataComponent;
    @Mock private TradeHistoryRepository tradeHistoryRepository;
    @Mock private NotificationService notificationService;
    @Mock private Counter tradeCounter;

    private Customer customer;
    private Account account;

    @BeforeEach
    void setUp() {
        // 장 시간 체크 우회 (테스트용 이메일 면제)
        ReflectionTestUtils.setField(myStockService, "exemptEmailsConfig", "test@test.com");

        customer = Customer.builder()
                .id("cust-1").name("테스트").email("test@test.com").password("pw").build();
        account = Account.builder()
                .id("acc-1").deposit(10_000_000L).seedMoney(10_000_000L).customer(customer).build();
    }

    @Test
    @DisplayName("매수 성공 - 신규 종목")
    void buyStock_newStock() {
        given(customerRepository.findById("cust-1")).willReturn(Optional.of(customer));
        given(accountRepository.findByCustomerId("cust-1")).willReturn(Optional.of(account));
        given(myStockRepository.findByCustomerIdAndStockCode("cust-1", "005930")).willReturn(Optional.empty());
        given(myStockRepository.save(any(MyStock.class))).willAnswer(i -> i.getArgument(0));
        given(accountRepository.save(any(Account.class))).willAnswer(i -> i.getArgument(0));
        given(tradeHistoryRepository.save(any(TradeHistory.class))).willAnswer(i -> i.getArgument(0));

        MyStockDTO dto = MyStockDTO.builder()
                .customerId("cust-1").stockCode("005930").name("삼성전자")
                .amount(10).buyPrice(700_000L).build();

        myStockService.buyStock(dto);

        // 계좌 잔액 차감 확인
        assertThat(account.getDeposit()).isEqualTo(9_300_000L);

        // MyStock 저장 확인
        ArgumentCaptor<MyStock> stockCaptor = ArgumentCaptor.forClass(MyStock.class);
        then(myStockRepository).should().save(stockCaptor.capture());
        MyStock savedStock = stockCaptor.getValue();
        assertThat(savedStock.getAmount()).isEqualTo(10);
        assertThat(savedStock.getTotalBuyPrice()).isEqualTo(700_000L);

        // 거래 내역 저장 확인
        then(tradeHistoryRepository).should().save(any(TradeHistory.class));

        // 알림 발송 확인
        then(notificationService).should().sendTradeNotification(
                eq(customer), eq("BUY"), eq("MARKET"),
                eq("삼성전자"), eq(10), eq(70_000L), eq(700_000L));
    }

    @Test
    @DisplayName("매수 성공 - 기존 보유 종목 추가매수")
    void buyStock_additionalBuy() {
        MyStock existing = MyStock.builder()
                .id("ms-1").amount(5).totalBuyPrice(350_000L)
                .stockCode("005930").stockName("삼성전자").customer(customer).build();

        given(customerRepository.findById("cust-1")).willReturn(Optional.of(customer));
        given(accountRepository.findByCustomerId("cust-1")).willReturn(Optional.of(account));
        given(myStockRepository.findByCustomerIdAndStockCode("cust-1", "005930")).willReturn(Optional.of(existing));
        given(myStockRepository.save(any(MyStock.class))).willAnswer(i -> i.getArgument(0));
        given(accountRepository.save(any(Account.class))).willAnswer(i -> i.getArgument(0));
        given(tradeHistoryRepository.save(any(TradeHistory.class))).willAnswer(i -> i.getArgument(0));

        MyStockDTO dto = MyStockDTO.builder()
                .customerId("cust-1").stockCode("005930").name("삼성전자")
                .amount(5).buyPrice(400_000L).build();

        myStockService.buyStock(dto);

        assertThat(existing.getAmount()).isEqualTo(10);
        assertThat(existing.getTotalBuyPrice()).isEqualTo(750_000L);
        assertThat(account.getDeposit()).isEqualTo(9_600_000L);
    }

    @Test
    @DisplayName("매수 실패 - 잔액 부족")
    void buyStock_insufficientBalance() {
        account.setDeposit(100L); // 잔액 부족

        given(customerRepository.findById("cust-1")).willReturn(Optional.of(customer));
        given(accountRepository.findByCustomerId("cust-1")).willReturn(Optional.of(account));

        MyStockDTO dto = MyStockDTO.builder()
                .customerId("cust-1").stockCode("005930")
                .amount(10).buyPrice(700_000L).build();

        assertThatThrownBy(() -> myStockService.buyStock(dto))
                .isInstanceOf(AccountNotFoundException.class)
                .hasMessageContaining("잔액이 부족");
    }

    @Test
    @DisplayName("매수 실패 - 유효하지 않은 주문 (가격 0)")
    void buyStock_invalidPrice() {
        given(customerRepository.findById("cust-1")).willReturn(Optional.of(customer));

        MyStockDTO dto = MyStockDTO.builder()
                .customerId("cust-1").stockCode("005930")
                .amount(10).buyPrice(0L).build();

        assertThatThrownBy(() -> myStockService.buyStock(dto))
                .isInstanceOf(AccountNotFoundException.class)
                .hasMessageContaining("유효하지 않은 주문");
    }

    @Test
    @DisplayName("매도 성공 - 일부 매도")
    void sellStock_partial() {
        MyStock myStock = MyStock.builder()
                .id("ms-1").amount(10).totalBuyPrice(700_000L)
                .stockCode("005930").stockName("삼성전자").customer(customer).build();

        given(customerRepository.findById("cust-1")).willReturn(Optional.of(customer));
        given(accountRepository.findByCustomerId("cust-1")).willReturn(Optional.of(account));
        given(myStockRepository.findByCustomerIdAndStockCode("cust-1", "005930")).willReturn(Optional.of(myStock));
        given(myStockRepository.save(any(MyStock.class))).willAnswer(i -> i.getArgument(0));
        given(accountRepository.save(any(Account.class))).willAnswer(i -> i.getArgument(0));
        given(tradeHistoryRepository.save(any(TradeHistory.class))).willAnswer(i -> i.getArgument(0));

        MyStockDTO dto = MyStockDTO.builder()
                .customerId("cust-1").stockCode("005930")
                .amount(5).sellPrice(400_000L).build();

        myStockService.sellStock(dto);

        assertThat(myStock.getAmount()).isEqualTo(5);
        assertThat(account.getDeposit()).isEqualTo(10_400_000L);
        then(myStockRepository).should().save(myStock);
        then(myStockRepository).should(never()).delete(any());
    }

    @Test
    @DisplayName("매도 성공 - 전량 매도 시 종목 삭제")
    void sellStock_fullSell_deletesStock() {
        MyStock myStock = MyStock.builder()
                .id("ms-1").amount(10).totalBuyPrice(700_000L)
                .stockCode("005930").stockName("삼성전자").customer(customer).build();

        given(customerRepository.findById("cust-1")).willReturn(Optional.of(customer));
        given(accountRepository.findByCustomerId("cust-1")).willReturn(Optional.of(account));
        given(myStockRepository.findByCustomerIdAndStockCode("cust-1", "005930")).willReturn(Optional.of(myStock));
        given(accountRepository.save(any(Account.class))).willAnswer(i -> i.getArgument(0));
        given(tradeHistoryRepository.save(any(TradeHistory.class))).willAnswer(i -> i.getArgument(0));

        MyStockDTO dto = MyStockDTO.builder()
                .customerId("cust-1").stockCode("005930")
                .amount(10).sellPrice(800_000L).build();

        myStockService.sellStock(dto);

        then(myStockRepository).should().delete(myStock);
        assertThat(account.getDeposit()).isEqualTo(10_800_000L);
    }

    @Test
    @DisplayName("매도 실패 - 보유 수량 부족")
    void sellStock_insufficientAmount() {
        MyStock myStock = MyStock.builder()
                .id("ms-1").amount(3).totalBuyPrice(210_000L)
                .stockCode("005930").stockName("삼성전자").customer(customer).build();

        given(customerRepository.findById("cust-1")).willReturn(Optional.of(customer));
        given(accountRepository.findByCustomerId("cust-1")).willReturn(Optional.of(account));
        given(myStockRepository.findByCustomerIdAndStockCode("cust-1", "005930")).willReturn(Optional.of(myStock));

        MyStockDTO dto = MyStockDTO.builder()
                .customerId("cust-1").stockCode("005930")
                .amount(10).sellPrice(700_000L).build();

        assertThatThrownBy(() -> myStockService.sellStock(dto))
                .isInstanceOf(AccountNotFoundException.class)
                .hasMessageContaining("보유 수량이 부족");
    }

    @Test
    @DisplayName("매도 실패 - 미보유 종목")
    void sellStock_stockNotOwned() {
        given(customerRepository.findById("cust-1")).willReturn(Optional.of(customer));
        given(accountRepository.findByCustomerId("cust-1")).willReturn(Optional.of(account));
        given(myStockRepository.findByCustomerIdAndStockCode("cust-1", "005930")).willReturn(Optional.empty());

        MyStockDTO dto = MyStockDTO.builder()
                .customerId("cust-1").stockCode("005930")
                .amount(5).sellPrice(350_000L).build();

        assertThatThrownBy(() -> myStockService.sellStock(dto))
                .isInstanceOf(AccountNotFoundException.class)
                .hasMessageContaining("보유하지 않습니다");
    }
}
