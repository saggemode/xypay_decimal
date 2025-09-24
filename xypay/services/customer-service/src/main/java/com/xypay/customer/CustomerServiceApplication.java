package com.xypay.customer;

import com.xypay.customer.config.AuthProperties;
import com.xypay.customer.config.CorporateProperties;
import com.xypay.customer.config.EventProperties;
import com.xypay.customer.config.JwtProperties;
import com.xypay.customer.config.KycProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.kafka.annotation.EnableKafka;

@SpringBootApplication
@EnableDiscoveryClient
@EnableKafka
@EnableConfigurationProperties({JwtProperties.class, KycProperties.class, AuthProperties.class, CorporateProperties.class, EventProperties.class})
public class CustomerServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(CustomerServiceApplication.class, args);
    }
}