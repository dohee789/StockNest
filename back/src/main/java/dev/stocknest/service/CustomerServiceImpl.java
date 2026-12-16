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
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;
    private final KakaoRepository kakaoRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtUtil jwtUtil;
    private final JwtConfig jwtConfig;
    private final PasswordEncoder passwordEncoder;
    private final Counter loginCounter;

    @Override
    public TokenResponseDTO login(CustomerDTO dto) {
        Customer customer = customerRepository.findByEmail(dto.getEmail())
                .orElseThrow(() -> new IdNotFoundException("이메일 또는 비밀번호가 틀렸습니다."));

        if (!passwordEncoder.matches(dto.getPassword(), customer.getPassword())) {
            throw new IdNotFoundException("이메일 또는 비밀번호가 틀렸습니다.");
        }

        loginCounter.increment();
        return generateTokenResponse(customer);
    }

    @Override
    @Transactional
    public TokenResponseDTO createAndLogin(Customer c) {
        if (customerRepository.findByEmail(c.getEmail()).isPresent()) {
            throw new DuplicationException("이미 사용 중인 이메일입니다.");
        }
        c.setPassword(passwordEncoder.encode(c.getPassword()));
        Customer saved = customerRepository.save(c);
        return generateTokenResponse(saved);
    }

    @Override
    public Customer findById(String id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new IdNotFoundException("존재하지 않는 회원입니다."));
    }

    @Override
    public Customer updateCustomerInfo(CustomerDTO dto) {
        Customer customer = findById(dto.getId());
        customer.setName(dto.getName());
        return customerRepository.save(customer);
    }

    @Override
    @Transactional
    public void deleteCustomerInfO(CustomerDTO dto) {
        Customer customer = findById(dto.getId());
        refreshTokenRepository.deleteByCustomerId(dto.getId());
        kakaoRepository.deleteById(dto.getId());
        customer.softDelete();
        customerRepository.save(customer);
    }

    @Override
    @Transactional
    public TokenResponseDTO generateTokenResponse(Customer customer) {
        String accessToken = jwtUtil.generateAccessToken(customer.getId(), customer.getEmail());
        String refreshToken = jwtUtil.generateRefreshToken(customer.getId());

        refreshTokenRepository.deleteByCustomerId(customer.getId());
        refreshTokenRepository.save(RefreshToken.builder()
                .customerId(customer.getId())
                .token(refreshToken)
                .expiresAt(LocalDateTime.now().plusSeconds(jwtConfig.getRefreshTokenExpiration() / 1000))
                .build());

        return TokenResponseDTO.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .customerId(customer.getId())
                .name(customer.getName())
                .email(customer.getEmail())
                .build();
    }
}
