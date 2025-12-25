package GitHubRepoGetter;

import org.wiremock.spring.EnableWireMock;
import org.wiremock.spring.ConfigureWireMock;

import com.github.tomakehurst.wiremock.client.WireMock;
import static com.github.tomakehurst.wiremock.client.WireMock.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import org.apache.commons.lang3.time.StopWatch;

import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc(addFilters = false)
@EnableWireMock(@ConfigureWireMock())
class TaskApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    /**
     * Overrides the 'gitHub.api.url' property to point to the local WireMock server
     * instead of the real GitHub API.
     */
    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("github.api.url", () -> "http://localhost:${wiremock.server.port}");
    }

    @Test
    void shouldReturnNonForkRepositoriesWithBranchesConcurrently() throws Exception {
        // GIVEN: A user 'user1' with one fork and two regular repositories
        String username = "user1";

        // Stub: /users/{username}/repos
        // With fixed time of 1000ms for the request answer
        stubFor(WireMock.get(urlEqualTo("/users/" + username + "/repos"))
                .willReturn(aResponse()
                        .withFixedDelay(1000)
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                            [
                                {"name": "NotForked1", "fork": false, "owner": {"login": "user1"}},
                                {"name": "NotForked2", "fork": false, "owner": {"login": "user1"}},
                                {"name": "Forked", "fork": true, "owner": {"login": "user1"}}
                            ]
                            """)));

        // Stub: /repos/{owner}/{repo}/branches (only for the non-fork repos)
        // With fixed time of 1000ms for each request answer
        stubFor(WireMock.get(urlEqualTo("/repos/" + username + "/NotForked1/branches"))
                .willReturn(aResponse()
                        .withFixedDelay(1000)
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                            [
                                {"name": "master", "commit": {"sha": "6dcb09b5b57875f334f61aebed695e2e4193db5e"}},
                                {"name": "main", "commit": {"sha": "25kfanaok4i2kq4b2b523k5dn23k5b23b5523k53t"}}
                            ]
                            """)));


        stubFor(WireMock.get(urlEqualTo("/repos/" + username + "/NotForked2/branches"))
                .willReturn(aResponse()
                        .withFixedDelay(1000)
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                            [
                                {"name": "development", "commit": {"sha": "2i8hsgn23ugjsnvsopb"}}
                            ]
                            """)));
        //Starting stopWatch to check the time-length of the 3 requests
        StopWatch stopWatch = new StopWatch();
        stopWatch.start();
        // WHEN: Calling the API
        // THEN: Expect 200 OK, filtering applied, correct structure
        mockMvc.perform(get("/api/repos/" + username)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].repositoryName").value("NotForked1"))
                .andExpect(jsonPath("$[0].ownerLogin").value("user1"))
                .andExpect(jsonPath("$[0].branches", hasSize(2)))
                .andExpect(jsonPath("$[0].branches[0].name").value("master"))
                .andExpect(jsonPath("$[0].branches[0].lastCommitSha").value("6dcb09b5b57875f334f61aebed695e2e4193db5e"))
                .andExpect(jsonPath("$[0].branches[1].name").value("main"))
                .andExpect(jsonPath("$[0].branches[1].lastCommitSha").value("25kfanaok4i2kq4b2b523k5dn23k5b23b5523k53t"))
                .andExpect(jsonPath("$[1].repositoryName").value("NotForked2"))
                .andExpect(jsonPath("$[1].ownerLogin").value("user1"))
                .andExpect(jsonPath("$[1].branches", hasSize(1)))
                .andExpect(jsonPath("$[1].branches[0].name").value("development"))
                .andExpect(jsonPath("$[1].branches[0].lastCommitSha").value("2i8hsgn23ugjsnvsopb"));

        stopWatch.stop();
        long totalTimeMillis = stopWatch.getTime();

        verify(3, getRequestedFor(urlMatching(".*")));

        assertTrue(totalTimeMillis >= 2000, "Execution time too short: " + totalTimeMillis + "ms");
        assertTrue(totalTimeMillis <= 3000, "Execution time too long: " + totalTimeMillis + "ms");
    }

    @Test
    void shouldReturn404JsonWhenUserNotFound() throws Exception {
        // GIVEN: GitHub returns 404 for a non-existent user
        String username = "non-existent-user";

        stubFor(WireMock.get(urlEqualTo("/users/" + username + "/repos"))
                .willReturn(aResponse()
                        .withStatus(404)
                        .withBody("{\"message\": \"Not Found\"}")));

        // WHEN: Calling the API
        // THEN: Expect 404 status and specific error JSON format required by the task
        mockMvc.perform(get("/api/repos/" + username)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("User not found"));
    }
}