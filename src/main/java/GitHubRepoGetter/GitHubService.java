package GitHubRepoGetter;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

@Service
class GitHubService {

    private final GitHubClient gitHubClient;
    private final Executor executor;

    GitHubService(GitHubClient gitHubClient) {
        this.gitHubClient = gitHubClient;
        this.executor = Executors.newFixedThreadPool(10);
    }

    /**
     * Orchestrates the fetching and filtering process.
     * Logic:
     * 1. Fetch user repositories.
     * 2. Filter out forks (task requirement).
     * 3. For each remaining repo, fetch its branches CONCURRENTLY.
     * 4. Map to the final response format.
     */
    List<RepositoryResponse> getUserRepositories(String username) {
        // 1. Fetch and filter repositories
        List<GitHubRepoResponse> nonForkRepos = gitHubClient.getUserRepos(username).stream()
                .filter(repo -> !repo.fork()) // Requirement: list only repositories, which are not fork
                .toList();

        // 2. Fetch branches concurrently for each repository
        List<CompletableFuture<RepositoryResponse>> futures = nonForkRepos.stream()
                .map(repo -> CompletableFuture.supplyAsync(
                        () -> fetchRepoWithBranches(username, repo),
                        executor
                ))
                .toList();

        // 3. Wait for all results and collect
        return futures.stream()
                .map(CompletableFuture::join)
                .toList();
    }

    private RepositoryResponse fetchRepoWithBranches(String username, GitHubRepoResponse repo) {
        List<BranchResponse> branches = gitHubClient.getRepoBranches(username, repo.name())
                .stream()
                .map(b -> new BranchResponse(b.name(), b.commit().sha()))
                .toList();

        return new RepositoryResponse(repo.name(), repo.owner().login(), branches);
    }
}