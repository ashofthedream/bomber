package ashes.of.bomber.example.carrier;

import ashes.of.bomber.carrier.BomberCarrier;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@BomberCarrier
@SpringBootApplication
public class ExampleCarrierApp {

    public static void main(String... args) {
        SpringApplication.run(ExampleCarrierApp.class, args);
    }
}
