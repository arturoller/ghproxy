package com.arturoller.ghproxy.service;

import com.arturoller.ghproxy.dto.GithubRepoDto;
import com.arturoller.ghproxy.mapper.GithubRepoMapper;
import com.arturoller.ghproxy.repository.GithubRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class GithubService {
    private final GithubRepository githubRepository;
    private final GithubRepoMapper githubRepoMapper;

    public GithubRepoDto getRepo(String owner, String repo) {
        return githubRepoMapper.toDto(githubRepository.getRepo(owner, repo));
    }
}
