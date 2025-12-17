package GitHubRepoGetter;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.HttpClientErrorException;

import java.util.List;

@RestController
@RequestMapping("/api/repos")
class GitHubController {

    private final GitHubService gitHubService;

    GitHubController(GitHubService gitHubService) {
        this.gitHubService = gitHubService;
    }

    @GetMapping(value = "/{username}", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<List<RepositoryResponse>> getUserRepositories(@PathVariable String username) {
        return ResponseEntity.ok(gitHubService.getUserRepositories(username));
    }

    /**
     * Handles 404 errors specifically from the GitHub API (e.g., user not found).
     * Maps the exception to the required JSON format:
     * {
     *     “status”: ${responseCode}
     *     “message”: ${whyHasItHappened}
     * }
     */
    @ExceptionHandler(HttpClientErrorException.NotFound.class)
    ResponseEntity<ErrorResponse> handleNotFound(HttpClientErrorException.NotFound ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ErrorResponse(HttpStatus.NOT_FOUND.value(), "User not found"));
    }
}

// Final API response models.
// Kept private in package scope to minimize visibility.
record RepositoryResponse(String repositoryName, String ownerLogin, List<BranchResponse> branches) {}
record BranchResponse(String name, String lastCommitSha) {}
record ErrorResponse(int status, String message) {}