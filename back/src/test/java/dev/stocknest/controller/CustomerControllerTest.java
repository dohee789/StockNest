package dev.stocknest.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.stocknest.config.SecurityConfig;
import dev.stocknest.exception.IdNotFoundException;
import dev.stocknest.model.dto.CustomerDTO;
import dev.stocknest.model.dto.TokenResponseDTO;
import dev.stocknest.model.entity.Customer;
import dev.stocknest.security.JwtUtil;
import dev.stocknest.service.AccountService;
import dev.stocknest.service.CustomerService;
import dev.stocknest.service.WatchStockService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CustomerController.class)
@Import(SecurityConfig.class)
class CustomerControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;

    @MockBean private CustomerService customerService;
    @MockBean private AccountService accountService;
    @MockBean private WatchStockService watchStockService;
    @MockBean private JwtUtil jwtUtil;

    @Test
    @DisplayName("POST /login - 로그인 성공")
    void login_success() throws Exception {
        TokenResponseDTO tokenResponse = TokenResponseDTO.builder()
                .accessToken("access-token").refreshToken("refresh-token")
                .customerId("cust-1").name("테스트").email("test@test.com").build();

        given(customerService.login(any(CustomerDTO.class))).willReturn(tokenResponse);

        CustomerDTO loginDto = CustomerDTO.builder()
                .email("test@test.com").password("password123").build();

        mockMvc.perform(post("/login")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").value("access-token"))
                .andExpect(jsonPath("$.customerId").value("cust-1"));
    }

    @Test
    @DisplayName("POST /login - 로그인 실패")
    void login_fail() throws Exception {
        given(customerService.login(any(CustomerDTO.class)))
                .willThrow(new IdNotFoundException("이메일 또는 비밀번호가 틀렸습니다."));

        CustomerDTO loginDto = CustomerDTO.builder()
                .email("wrong@test.com").password("wrong").build();

        mockMvc.perform(post("/login")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginDto)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /join - 회원가입 성공")
    void join_success() throws Exception {
        TokenResponseDTO tokenResponse = TokenResponseDTO.builder()
                .accessToken("at").refreshToken("rt")
                .customerId("new-id").name("신규").email("new@test.com").build();

        given(customerService.createAndLogin(any(Customer.class))).willReturn(tokenResponse);

        CustomerDTO joinDto = CustomerDTO.builder()
                .name("신규").email("new@test.com").password("password123").build();

        mockMvc.perform(post("/join")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(joinDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customerId").value("new-id"));
    }

    @Test
    @WithMockUser(username = "cust-1")
    @DisplayName("POST /info/customer - 인증된 사용자 정보 조회")
    void getCustomerInfo_authenticated() throws Exception {
        Customer customer = Customer.builder()
                .id("cust-1").name("테스트").email("test@test.com").build();
        given(customerService.findById("cust-1")).willReturn(customer);

        mockMvc.perform(post("/info/customer").with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("테스트"))
                .andExpect(jsonPath("$.email").value("test@test.com"));
    }

    @Test
    @DisplayName("POST /info/customer - 비인증 접근 거부")
    void getCustomerInfo_unauthenticated() throws Exception {
        mockMvc.perform(post("/info/customer").with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "cust-1")
    @DisplayName("DELETE /info/customer - 회원 탈퇴")
    void deleteCustomer() throws Exception {
        Customer customer = Customer.builder().id("cust-1").name("테스트").build();
        given(customerService.findById("cust-1")).willReturn(customer);

        mockMvc.perform(delete("/info/customer").with(csrf()))
                .andExpect(status().isOk());

        then(accountService).should().deleteAllAccount(customer);
        then(watchStockService).should().deleteAllWatchList(customer);
        then(customerService).should().deleteCustomerInfO(any(CustomerDTO.class));
    }
}
