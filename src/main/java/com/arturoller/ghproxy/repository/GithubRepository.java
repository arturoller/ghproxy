package com.arturoller.ghproxy.repository;

import com.arturoller.ghproxy.dto.GithubRepoResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "githubrepository", url = "https://api.github.com")
public interface GithubRepository {

    @GetMapping("/repos/{owner}/{repo}")
    GithubRepoResponse getRepo(@PathVariable("owner") String owner, @PathVariable("repo") String repo);
}
