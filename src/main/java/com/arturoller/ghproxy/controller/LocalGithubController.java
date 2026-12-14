package com.arturoller.ghproxy.controller;

import com.arturoller.ghproxy.dto.GithubRepoDto;
import com.arturoller.ghproxy.service.LocalGithubService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Local repositories", description = "Repositories saved in local database")
@RestController
@RequestMapping("/local/repositories")
@RequiredArgsConstructor
public class LocalGithubController {
    private final LocalGithubService localGithubService;

    @Operation(summary = "Get repository from local database")
    @GetMapping("/{owner}/{repository-name}")
    @ResponseStatus(HttpStatus.OK)
    public GithubRepoDto getRepo(
            @Parameter(description = "Owner", example = "octocat") @PathVariable String owner,
            @Parameter(description = "Repository name", example = "Hello-World") @PathVariable("repository-name") String repositoryName
    ) {
        return localGithubService.get(owner, repositoryName);
    }
}
