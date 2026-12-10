package com.arturoller.ghproxy.controller;

import com.arturoller.ghproxy.dto.GithubRepoDto;
import com.arturoller.ghproxy.service.GithubService;
import com.arturoller.ghproxy.service.LocalGithubService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Github Proxy", description = "Proxy for GitHub API")
@RestController
@RequestMapping("/repositories")
@RequiredArgsConstructor
public class GithubController {
    private final GithubService githubService;
    private final LocalGithubService localGithubService;

    @Operation(summary = "Get repository from specified owner and name",
            description = "Return details of repository")
    @GetMapping("/{owner}/{repository-name}")
    @ResponseStatus(HttpStatus.OK)
    public GithubRepoDto getRepo(
            @Parameter(description = "Owner", example = "octocat") @PathVariable String owner,
            @Parameter(description = "Repository name", example = "Hello-World") @PathVariable("repository-name") String repositoryName
    ) {
        return githubService.getRepo(owner, repositoryName);
    }

    @Operation(summary = "Save repository to local database",
            description = "Fetches repository from GitHub and stores it locally")
    @PostMapping("/{owner}/{repository-name}")
    @ResponseStatus(HttpStatus.CREATED)
    public GithubRepoDto saveRepo(
        @Parameter(description = "Owner", example = "octocat") @PathVariable String owner,
        @Parameter(description = "Repository name", example = "Hello-World") @PathVariable("repository-name") String repositoryName
    ) {
        return localGithubService.save(owner, repositoryName);
    }
}
