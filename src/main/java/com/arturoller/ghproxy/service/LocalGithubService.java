package com.arturoller.ghproxy.service;

import com.arturoller.ghproxy.dto.GithubRepoDto;
import com.arturoller.ghproxy.dto.GithubRepoResponse;
import com.arturoller.ghproxy.exception.RepositoryAlreadySavedException;
import com.arturoller.ghproxy.exception.RepositoryNotFoundException;
import com.arturoller.ghproxy.mapper.LocalGithubRepoMapper;
import com.arturoller.ghproxy.model.RepositoryDetails;
import com.arturoller.ghproxy.client.GithubClient;
import com.arturoller.ghproxy.repository.LocalGithubRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class LocalGithubService {
    private final GithubClient githubClient;
    private final LocalGithubRepository localGithubService;
    private final LocalGithubRepoMapper localGithubRepoMapper;

    public List<GithubRepoDto> list() {
        return localGithubService.findAll().stream()
                .map(localGithubRepoMapper::toDto)
                .toList();
    }

    public GithubRepoDto save(String owner, String repositoryName) {
        String fullName = owner + "/" + repositoryName;
        if (localGithubService.existsByFullNameIgnoreCase(fullName)) {
            throw new RepositoryAlreadySavedException("Repository already saved: " + fullName);
        }
        GithubRepoResponse response = githubClient.getRepo(owner, repositoryName);
        RepositoryDetails saved = localGithubService.save(RepositoryDetails.from(response));
        return localGithubRepoMapper.toDto(saved);
    }

    public GithubRepoDto get(String owner, String repositoryName) {
        String fullName = owner + "/" + repositoryName;
        return localGithubService.findByFullNameIgnoreCase(fullName)
                .map(localGithubRepoMapper::toDto)
                .orElseThrow(() -> new RepositoryNotFoundException("Repository not found locally: " + fullName));
    }
}
