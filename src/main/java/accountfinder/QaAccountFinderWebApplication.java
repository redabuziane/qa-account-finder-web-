package accountfinder;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan("com.team.accountfinder")
public class QaAccountFinderWebApplication {

    public static void main(String[] args) {
        SpringApplication.run(QaAccountFinderWebApplication.class, args);
    }
}