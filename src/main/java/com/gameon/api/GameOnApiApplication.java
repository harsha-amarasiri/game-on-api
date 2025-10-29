package com.gameon.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
public class GameOnApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(GameOnApiApplication.class, args);
    }

}
