package com.arturoller.ghproxy.service;

import com.arturoller.ghproxy.dto.GithubRepoDto;
import com.arturoller.ghproxy.dto.GithubRepoResponse;
import com.arturoller.ghproxy.exception.RepositoryAlreadySavedException;
import com.arturoller.ghproxy.exception.RepositoryNotFoundException;
import com.arturoller.ghproxy.mapper.LocalGithubMapper;
import com.arturoller.ghproxy.model.RepositoryDetails;
import com.arturoller.ghproxy.repository.GithubRepository;
import com.arturoller.ghproxy.repository.LocalGithubRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class LocalGithubService {
    private final GithubRepository githubRepository;
    private final LocalGithubRepository localGithubService;
    private final LocalGithubMapper localGithubMapper;

    @Transactional(readOnly = true)
    public List<GithubRepoDto> list() {
        return localGithubService.findAll().stream()
                .map(localGithubMapper::toDto)
                .toList();
    }

    @Transactional
    public GithubRepoDto save(String owner, String repositoryName) {
        String fullName = owner + "/" + repositoryName;
        if (localGithubService.existsByFullNameIgnoreCase(fullName)) {
            throw new RepositoryAlreadySavedException("Repository already saved: " + fullName);
        }
        GithubRepoResponse response = githubRepository.getRepo(owner, repositoryName);
        RepositoryDetails saved = localGithubService.save(RepositoryDetails.from(response));
        return localGithubMapper.toDto(saved);
    }

    @Transactional(readOnly = true)
    public GithubRepoDto get(String owner, String repositoryName) {
        String fullName = owner + "/" + repositoryName;
        return localGithubService.findByFullNameIgnoreCase(fullName)
                .map(localGithubMapper::toDto)
                .orElseThrow(() -> new RepositoryNotFoundException("Repository not found locally: " + fullName));
    }
}
