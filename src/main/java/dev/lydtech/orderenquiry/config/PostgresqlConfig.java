package dev.lydtech.orderenquiry.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@Configuration
@EnableJpaRepositories(basePackages = "dev.lydtech.orderenquiry.postgresql")
public class PostgresqlConfig {
}
