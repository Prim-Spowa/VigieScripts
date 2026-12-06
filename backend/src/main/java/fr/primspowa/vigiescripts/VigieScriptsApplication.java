package fr.primspowa.vigiescripts;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class VigieScriptsApplication {
    public static void main(String[] args) {
        SpringApplication.run(VigieScriptsApplication.class, args);
    }
}
