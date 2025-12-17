# GitHub Repositories Proxy Task

Application acts as a proxy for GitHub API to retrieve non-fork repositories along with their branch details.

## Technologies
- Java 25
- Spring Boot 4.0.0
- WireMock (Integration Testing)

## How to run
1. Clone the repository.
2. Run `./mvnw spring-boot:run`
3. API is available at: `GET http://localhost:8080/api/repos/{username}`

## Requirements fulfilled
- Filtering out forked repositories.
- Custom 404 error handling for non-existing users.
- Flat package structure as requested.
- Integration tests using WireMock.