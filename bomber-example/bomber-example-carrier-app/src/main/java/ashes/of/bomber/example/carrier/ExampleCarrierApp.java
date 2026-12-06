package ashes.of.bomber.example.carrier;

import ashes.of.bomber.builders.ProviderBuilder;
import ashes.of.bomber.carrier.BomberCarrier;
import ashes.of.bomber.example.users.client.UsersClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@BomberCarrier
@SpringBootApplication
@Configuration
public class ExampleCarrierApp {

    @Bean
    @Qualifier("bomberProvider")
    public ProviderBuilder bomberProvider() {
        return new ProviderBuilder().add(UsersClient.class, () -> new UsersClient(
                System.getenv().getOrDefault("BOMBER_EXAMPLE_APP_URL", "bomber-example-gateway-app:8081")));
    }

    public static void main(String... args) {
        SpringApplication.run(ExampleCarrierApp.class, args);
    }
}
