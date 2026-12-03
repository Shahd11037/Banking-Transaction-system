package com.bank;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.Arrays;

/**
 * Spring Boot web entry point for the Banking System.
 * Launches the interactive console UI when invoked with {@code --console},
 * or starts the Spring Boot web server by default.
 */
@SpringBootApplication
public class BankApplication {

    /**
     * Application entry point.
     *
     * @param args CLI flags (pass {@code --console} to launch console mode)
     */
    public static void main(String[] args) {
        if (args != null && Arrays.asList(args).contains("--console")) {
            Main.main(args);
            return;
        }
        SpringApplication.run(BankApplication.class, args);
    }
}
