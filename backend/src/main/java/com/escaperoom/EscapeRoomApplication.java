package com.escaperoom;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class EscapeRoomApplication {
    public static void main(String[] args) {
        SpringApplication.run(EscapeRoomApplication.class, args);
    }
}
