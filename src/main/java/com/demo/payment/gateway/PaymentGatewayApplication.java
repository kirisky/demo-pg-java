package com.demo.payment.gateway;

import com.demo.payment.gateway.configuration.AcquiringBankProps;
import com.demo.payment.gateway.configuration.RestClientProps;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties({
    AcquiringBankProps.class,
    RestClientProps.class,
})
public class PaymentGatewayApplication {

  static void main(String[] args) {
    SpringApplication.run(PaymentGatewayApplication.class, args);
  }

}
