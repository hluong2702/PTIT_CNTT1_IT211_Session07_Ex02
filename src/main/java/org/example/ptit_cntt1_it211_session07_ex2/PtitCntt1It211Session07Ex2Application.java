package org.example.ptit_cntt1_it211_session07_ex2;

import org.example.ptit_cntt1_it211_session07_ex2.service.ProductService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class PtitCntt1It211Session07Ex2Application {

    public static void main(String[] args) {
        SpringApplication.run(PtitCntt1It211Session07Ex2Application.class, args);
    }

    @Bean
    public CommandLineRunner runner(ProductService service){
        return args -> {
            service.addProduct("Laptop", 15000000);
        };
    }
}
