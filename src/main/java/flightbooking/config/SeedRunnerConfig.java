package flightbooking.config;

import flightbooking.shared.util.DataLoader;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
@Profile({"h2", "dev", "test"})
public class SeedRunnerConfig {
    @Bean
    @ConditionalOnProperty(name = "seed.csv.enabled", havingValue = "true")
    CommandLineRunner csvSeeder(DataLoader importer) {
        return args -> importer.importAll();
    }
}
