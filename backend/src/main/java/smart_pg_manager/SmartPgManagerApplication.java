package smart_pg_manager;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class SmartPgManagerApplication {

    public static void main(String[] args) {
        SpringApplication.run(
                SmartPgManagerApplication.class,
                args
        );
    }
}