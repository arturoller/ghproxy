package com.arturoller.ghproxy.repository;

import com.arturoller.ghproxy.client.GithubClient;
import com.arturoller.ghproxy.exception.RepositoryNotFoundException;
import com.arturoller.ghproxy.mapper.LocalGithubRepoMapper;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class GithubFallbackFactory implements FallbackFactory<GithubClient> {
    private final LocalGithubRepository localGithubService;
    private final LocalGithubRepoMapper localGithubRepoMapper;

    @Override
    public GithubClient create(Throwable cause) {
        return (owner, repositoryName) -> {
            if (cause instanceof FeignException.NotFound) {
                throw new RepositoryNotFoundException("Repository not found on GitHub: " + owner + "/" + repositoryName);
            }
            if (cause instanceof FeignException.FeignClientException e) {
                throw e;
            }
            log.warn("GitHub API failed, trying to fetch from local: {}", owner + "/" + repositoryName);
            String fullName = owner + "/" + repositoryName;
            return localGithubService.findByFullNameIgnoreCase(fullName)
                    .map(localGithubRepoMapper::toResponse)
                    .orElseThrow(() -> new RepositoryNotFoundException("Repository not found locally: " + fullName));
        };
    }
}
