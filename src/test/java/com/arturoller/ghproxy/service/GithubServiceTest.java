package com.arturoller.ghproxy.service;

import com.arturoller.ghproxy.dto.GithubRepoDto;
import com.arturoller.ghproxy.dto.GithubRepoResponse;
import com.arturoller.ghproxy.mapper.GithubRepoMapper;
import com.arturoller.ghproxy.repository.GithubRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GithubServiceTest {
    private GithubRepository githubRepository;
    private GithubService githubService;

    @BeforeEach
    void setup() {
        githubRepository = mock(GithubRepository.class);
        githubService = new GithubService(githubRepository, Mappers.getMapper(GithubRepoMapper.class));
    }

    @Test
    void getRepo_RepositoryExists_ReturnsGithubRepoDto() {
        // given
        when(githubRepository.getRepo("octocat", "Hello-World")).thenReturn(new GithubRepoResponse(
                "octocat/Hello-World", "My first repository", "https://github.com/octocat/Hello-World.git",
                42, "2011-01-26T19:01:12Z"));

        // when
        GithubRepoDto result = githubService.getRepo("octocat", "Hello-World");

        // then
        assertAll(
                () -> assertEquals("octocat/Hello-World", result.fullName()),
                () -> assertEquals("My first repository", result.description()),
                () -> assertEquals("https://github.com/octocat/Hello-World.git", result.cloneUrl()),
                () -> assertEquals(42, result.stars()),
                () -> assertEquals("2011-01-26T19:01:12Z", result.createdAt())
        );
    }
}
