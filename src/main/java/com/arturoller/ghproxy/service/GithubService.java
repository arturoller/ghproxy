package com.arturoller.ghproxy.service;

import com.arturoller.ghproxy.dto.GithubRepoDto;
import com.arturoller.ghproxy.mapper.GithubRepoMapper;
import com.arturoller.ghproxy.client.GithubClient;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class GithubService {
    private final GithubClient githubClient;
    private final GithubRepoMapper githubRepoMapper;

    public GithubRepoDto getRepo(String owner, String repo) {
        return githubRepoMapper.toDto(githubClient.getRepo(owner, repo));
    }
}
