package com.bank.receipt;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class BankReceiptApplication {

    public static void main(String[] args) {
        SpringApplication.run(BankReceiptApplication.class, args);
    }
}
