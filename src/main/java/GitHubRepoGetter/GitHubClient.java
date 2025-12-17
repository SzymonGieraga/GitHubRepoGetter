package GitHubRepoGetter;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;

@Component
class GitHubClient {

    private final RestClient restClient;

    GitHubClient(RestClient restClient) {
        this.restClient = restClient;
    }

    /**
     * Fetches all repositories for a given user without pagination.
     */
    List<GitHubRepoResponse> getUserRepos(String username) {
        return restClient.get()
                .uri("/users/{username}/repos", username)
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});
    }

    /**
     * Fetches all branches for a specific repository.
     * Returns an empty list if the response body is null to avoid NPEs in logic.
     */
    List<GitHubBranchResponse> getRepoBranches(String username, String repoName) {
        List<GitHubBranchResponse> branches = restClient.get()
                .uri("/repos/{owner}/{repo}/branches", username, repoName)
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});

        return branches != null ? branches : List.of();
    }
}

// Internal records for mapping external GitHub API responses.
// Kept private in package scope to minimize visibility.
record GitHubRepoResponse(String name, boolean fork, Owner owner) {}
record Owner(String login) {}

record GitHubBranchResponse(String name, Commit commit) {}
record Commit(String sha) {}