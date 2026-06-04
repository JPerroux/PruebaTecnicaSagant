package com.sagant.pruebatecnica;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class PruebaTecnicaSagantApplication {

    public static void main(String[] args) {
        SpringApplication.run(PruebaTecnicaSagantApplication.class, args);
    }
}
