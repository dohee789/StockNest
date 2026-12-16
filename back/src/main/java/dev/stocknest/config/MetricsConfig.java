package dev.stocknest.config;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MetricsConfig {

    @Bean
    public Counter tradeCounter(MeterRegistry registry) {
        return Counter.builder("stocknest.trades.total")
                .description("총 매매 체결 건수")
                .register(registry);
    }

    @Bean
    public Counter futuresOpenCounter(MeterRegistry registry) {
        return Counter.builder("stocknest.futures.open")
                .description("선물 포지션 오픈 건수")
                .register(registry);
    }

    @Bean
    public Counter futuresCloseCounter(MeterRegistry registry) {
        return Counter.builder("stocknest.futures.close")
                .description("선물 포지션 청산 건수")
                .register(registry);
    }

    @Bean
    public Counter loginCounter(MeterRegistry registry) {
        return Counter.builder("stocknest.auth.login")
                .description("로그인 횟수")
                .register(registry);
    }
}
