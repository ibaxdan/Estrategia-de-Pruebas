package com.example.arqpruebaslab;

import org.springframework.boot.SpringApplication;

public class TestArqPruebasLabApplication {

    public static void main(String[] args) {
        SpringApplication.from(ArqPruebasLabApplication::main).with(TestcontainersConfiguration.class).run(args);
    }

}
