# GitHub Repo Getter
## A REST API application acting as a proxy for the GitHub service. It enables fetching aggregated information about a user's repositories in a single request, excluding projects that are forks.

### Project Goal
The main objective of the application is to solve the problem of requiring multiple GitHub API requests to retrieve the full structure of repositories along with their branches.

### The application implements the following process:

Retrieves a list of all repositories for a specified user.

Filters data: removes repositories that are forks (copies of other projects) from the list.

For each remaining repository, it parallels fetches the list of its branches (name and SHA checksum of the last commit).

Returns the aggregated result in JSON format.

Handles errors, including a specific response format for a non-existent user (404).

## Technologies
Java 25 (Preview features enabled)

Spring Boot 4.0.0

Spring Web (RestClient) – for communication with the GitHub API.

WireMock – for integration tests (stubbing external API).

Maven – dependency management.

## Data Flow (Diagram)
### The diagram below illustrates the logic of the /api/repos/{username} endpoint:

```mermaid
sequenceDiagram
    actor Client as API Client
    participant Controller as GitHubController
    participant Service as GitHubService
    participant GitHub as GitHub API

    Client->>Controller: GET /api/repos/{username}
    Controller->>Service: getUserRepositories(username)
    
    rect rgb(0, 0, 0)
    note right of Service: Step 1: Fetch repositories
    Service->>GitHub: GET /users/{username}/repos
    GitHub-->>Service: List of repositories (JSON)
    end

    Service->>Service: Filtering (only NON-forks)

    rect rgb(0, 0, 0)
    note right of Service: Step 2: Fetch branches (Concurrently)
    par For each repository (Not Fork)
        Service->>GitHub: GET /repos/{owner}/{repo}/branches
        GitHub-->>Service: List of branches (name + last commit SHA) (JSON)
    end
    end

    Service->>Service: Data Aggregation
    Service-->>Controller: List of RepositoryResponse Objects
    Controller-->>Client: Finalny JSON (200 OK)
    
    opt User doesn't exist
        GitHub-->>Service: 404 Not Found
        Service-->>Controller: Exception
        Controller-->>Client: JSON Error (404, "User not found")
    end
```
## How to Run
Clone the repository. Run the application using the Maven wrapper:

Bash
./mvnw spring-boot:run
The API will be available at: http://localhost:8080.

## API Documentation
### 1. Fetch user repositories
Request: GET http://localhost:8080/api/repos/{username}

Example Response (200 OK):

[<br>
&emsp;{<br>
&emsp;&emsp;"repositoryName": "Hello-World",<br>
&emsp;&emsp;"ownerLogin": "octocat",<br>
&emsp;&emsp;"branches": [<br>
&emsp;&emsp;&emsp;{<br>
&emsp;&emsp;&emsp;&emsp;"name": "master",<br>
&emsp;&emsp;&emsp;&emsp;"lastCommitSha": "c5b97d5ae6c19d5c5df71a34c7fbe5a47"<br>
&emsp;&emsp;&emsp;}<br>
&emsp;&emsp;]<br>
&emsp;},<br>
&emsp;{<br>
&emsp;&emsp;"repositoryName": "Project-X",<br>
&emsp;&emsp;"ownerLogin": "octocat",<br>
&emsp;&emsp;"branches": [<br>
&emsp;&emsp;&emsp;{<br>
&emsp;&emsp;&emsp;&emsp;"name": "main",<br>
&emsp;&emsp;&emsp;&emsp;"lastCommitSha": "8a3242e8210342341234123412341234"<br>
&emsp;&emsp;&emsp;},<br>
&emsp;&emsp;&emsp;{<br>
&emsp;&emsp;&emsp;&emsp;"name": "dev",<br>
&emsp;&emsp;&emsp;&emsp;"lastCommitSha": "9b121231231231231231231231231231"<br>
&emsp;&emsp;&emsp;}<br>
&emsp;&emsp;]<br>
&emsp;}<br>
]
### 2. Error handling (User not found)
If the specified user does not exist on GitHub, the API returns a dedicated error message.

Request: GET http://localhost:8080/api/repos/non-existent-user

Response (404 Not Found):

JSON
{
"status": 404,
"message": "User not found"
}
