package GitHubRepoGetter;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.client.RestClient;

@SpringBootApplication
public class TaskApplication {

    static void main(String[] args) {
        SpringApplication.run(TaskApplication.class, args);
    }

    /**
     * Configures RestClient as the primary HTTP client.
     * The base URL is moved to properties to allow switching between
     * the GitHub API and WireMock during integration testing.
     */
    @Bean
    RestClient gitHubRestClient(@Value("${github.api.url:https://api.github.com}") String baseUrl) {
        return RestClient.builder()
                .baseUrl(baseUrl)
                .defaultHeader("Accept", "application/vnd.github.v3+json")
                .build();
    }
}