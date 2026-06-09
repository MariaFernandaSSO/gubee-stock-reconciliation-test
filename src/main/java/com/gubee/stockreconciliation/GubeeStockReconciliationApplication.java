package com.gubee.stockreconciliation;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.retry.annotation.EnableRetry;

@SpringBootApplication
@EnableRetry
public class GubeeStockReconciliationApplication {

    public static void main(String[] args) {
        SpringApplication.run(GubeeStockReconciliationApplication.class, args);
    }
}

