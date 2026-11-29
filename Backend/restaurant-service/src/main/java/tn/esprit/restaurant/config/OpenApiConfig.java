package tn.esprit.restaurant.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI restaurantServiceOpenApi() {
        return new OpenAPI().info(new Info()
                .title("Nomade - Restaurant Service")
                .description("Restaurants VIP : menus, plats, tables, réservations, soirées à thème, room service et avis")
                .version("1.0"));
    }
}