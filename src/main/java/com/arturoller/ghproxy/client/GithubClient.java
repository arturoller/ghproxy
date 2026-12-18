package com.arturoller.ghproxy.client;

import com.arturoller.ghproxy.config.GithubFeignConfig;
import com.arturoller.ghproxy.dto.GithubRepoResponse;
import com.arturoller.ghproxy.repository.GithubFallbackFactory;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "githubrepository", url = "${github.api.url}",
        configuration = GithubFeignConfig.class,
        fallbackFactory = GithubFallbackFactory.class)
public interface GithubClient {
    @GetMapping("/repos/{owner}/{repo}")
    GithubRepoResponse getRepo(@PathVariable("owner") String owner, @PathVariable("repo") String repo);
}
