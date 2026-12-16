package dev.stocknest.service;

import dev.stocknest.config.JwtConfig;
import dev.stocknest.exception.DuplicationException;
import dev.stocknest.exception.IdNotFoundException;
import dev.stocknest.model.dto.CustomerDTO;
import dev.stocknest.model.dto.TokenResponseDTO;
import dev.stocknest.model.entity.Customer;
import dev.stocknest.model.entity.RefreshToken;
import dev.stocknest.repository.CustomerRepository;
import dev.stocknest.repository.KakaoRepository;
import dev.stocknest.repository.RefreshTokenRepository;
import dev.stocknest.security.JwtUtil;
import io.micrometer.core.instrument.Counter;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.*;

@ExtendWith(MockitoExtension.class)
class CustomerServiceImplTest {

    @InjectMocks
    private CustomerServiceImpl customerService;

    @Mock private CustomerRepository customerRepository;
    @Mock private KakaoRepository kakaoRepository;
    @Mock private RefreshTokenRepository refreshTokenRepository;
    @Mock private JwtUtil jwtUtil;
    @Mock private JwtConfig jwtConfig;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private Counter loginCounter;

    @Test
    @DisplayName("로그인 성공 - 올바른 이메일/비밀번호")
    void login_success() {
        Customer customer = Customer.builder()
                .id("cust-1").name("테스트").email("test@test.com").password("encoded").build();

        given(customerRepository.findByEmail("test@test.com")).willReturn(Optional.of(customer));
        given(passwordEncoder.matches("rawPw", "encoded")).willReturn(true);
        given(jwtUtil.generateAccessToken("cust-1", "test@test.com")).willReturn("access-token");
        given(jwtUtil.generateRefreshToken("cust-1")).willReturn("refresh-token");
        given(jwtConfig.getRefreshTokenExpiration()).willReturn(604800000L);
        given(refreshTokenRepository.save(any(RefreshToken.class))).willAnswer(i -> i.getArgument(0));

        CustomerDTO dto = new CustomerDTO();
        dto.setEmail("test@test.com");
        dto.setPassword("rawPw");

        TokenResponseDTO result = customerService.login(dto);

        assertThat(result.getAccessToken()).isEqualTo("access-token");
        assertThat(result.getRefreshToken()).isEqualTo("refresh-token");
        assertThat(result.getCustomerId()).isEqualTo("cust-1");
    }

    @Test
    @DisplayName("로그인 실패 - 존재하지 않는 이메일")
    void login_fail_emailNotFound() {
        given(customerRepository.findByEmail("wrong@test.com")).willReturn(Optional.empty());

        CustomerDTO dto = new CustomerDTO();
        dto.setEmail("wrong@test.com");
        dto.setPassword("pw");

        assertThatThrownBy(() -> customerService.login(dto))
                .isInstanceOf(IdNotFoundException.class);
    }

    @Test
    @DisplayName("로그인 실패 - 비밀번호 불일치")
    void login_fail_wrongPassword() {
        Customer customer = Customer.builder()
                .id("cust-1").email("test@test.com").password("encoded").build();

        given(customerRepository.findByEmail("test@test.com")).willReturn(Optional.of(customer));
        given(passwordEncoder.matches("wrongPw", "encoded")).willReturn(false);

        CustomerDTO dto = new CustomerDTO();
        dto.setEmail("test@test.com");
        dto.setPassword("wrongPw");

        assertThatThrownBy(() -> customerService.login(dto))
                .isInstanceOf(IdNotFoundException.class);
    }

    @Test
    @DisplayName("회원가입 성공")
    void createAndLogin_success() {
        given(customerRepository.findByEmail("new@test.com")).willReturn(Optional.empty());
        given(passwordEncoder.encode("rawPw")).willReturn("encodedPw");
        given(customerRepository.save(any(Customer.class))).willAnswer(i -> {
            Customer c = i.getArgument(0);
            c.setId("new-id");
            return c;
        });
        given(jwtUtil.generateAccessToken(any(), any())).willReturn("at");
        given(jwtUtil.generateRefreshToken(any())).willReturn("rt");
        given(jwtConfig.getRefreshTokenExpiration()).willReturn(604800000L);
        given(refreshTokenRepository.save(any(RefreshToken.class))).willAnswer(i -> i.getArgument(0));

        Customer newCustomer = Customer.builder()
                .name("신규").email("new@test.com").password("rawPw").build();

        TokenResponseDTO result = customerService.createAndLogin(newCustomer);

        assertThat(result).isNotNull();
        then(passwordEncoder).should().encode("rawPw");
        then(customerRepository).should().save(newCustomer);
    }

    @Test
    @DisplayName("회원가입 실패 - 이메일 중복")
    void createAndLogin_fail_duplicateEmail() {
        given(customerRepository.findByEmail("dup@test.com")).willReturn(Optional.of(new Customer()));

        Customer c = Customer.builder().email("dup@test.com").password("pw").build();

        assertThatThrownBy(() -> customerService.createAndLogin(c))
                .isInstanceOf(DuplicationException.class);
    }

    @Test
    @DisplayName("회원 조회 - 존재하지 않는 ID")
    void findById_notFound() {
        given(customerRepository.findById("none")).willReturn(Optional.empty());

        assertThatThrownBy(() -> customerService.findById("none"))
                .isInstanceOf(IdNotFoundException.class);
    }

    @Test
    @DisplayName("회원 삭제 - Soft Delete 확인")
    void deleteCustomer_softDelete() {
        Customer customer = Customer.builder()
                .id("cust-1").name("테스트").email("test@test.com").password("pw").build();

        given(customerRepository.findById("cust-1")).willReturn(Optional.of(customer));
        given(customerRepository.save(any(Customer.class))).willAnswer(i -> i.getArgument(0));

        CustomerDTO dto = new CustomerDTO();
        dto.setId("cust-1");

        customerService.deleteCustomerInfO(dto);

        assertThat(customer.isDeleted()).isTrue();
        assertThat(customer.getDeletedAt()).isNotNull();
        then(customerRepository).should().save(customer);
        then(refreshTokenRepository).should().deleteByCustomerId("cust-1");
    }
}
