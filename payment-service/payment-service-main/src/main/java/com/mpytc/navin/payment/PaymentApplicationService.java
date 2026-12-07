package com.mpytc.navin.payment;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@EnableJpaRepositories(basePackages = "com.mpytc.navin.payment.persistence")
@EntityScan(basePackages = "com.mpytc.navin.payment.persistence")

@SpringBootApplication
@EnableDiscoveryClient
public class PaymentApplicationService {
    static void main(String[] args) {
        SpringApplication.run(PaymentApplicationService.class, args);
    }
}
