package GitHubRepoGetter;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
class GitHubService {

    private final GitHubClient gitHubClient;

    GitHubService(GitHubClient gitHubClient) {
        this.gitHubClient = gitHubClient;
    }

    /**
     * Orchestrates the fetching and filtering process.
     * Logic:
     * 1. Fetch user repositories.
     * 2. Filter out forks (task requirement).
     * 3. For each remaining repo, fetch its branches.
     * 4. Map to the final response format.
     */
    List<RepositoryResponse> getUserRepositories(String username) {
        return gitHubClient.getUserRepos(username).stream()
                .filter(repo -> !repo.fork()) // Requirement: list only repositories, which are not fork
                .map(repo -> {
                    List<BranchResponse> branches = gitHubClient.getRepoBranches(username, repo.name())
                            .stream()
                            .map(b -> new BranchResponse(b.name(), b.commit().sha()))
                            .toList();

                    return new RepositoryResponse(repo.name(), repo.owner().login(), branches);
                })
                .toList();
    }
}