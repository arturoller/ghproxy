package com.arturoller.ghproxy.service;

import com.arturoller.ghproxy.dto.GithubRepoDto;
import com.arturoller.ghproxy.dto.GithubRepoResponse;
import com.arturoller.ghproxy.exception.RepositoryAlreadySavedException;
import com.arturoller.ghproxy.exception.RepositoryNotFoundException;
import com.arturoller.ghproxy.mapper.LocalGithubMapper;
import com.arturoller.ghproxy.model.RepositoryDetails;
import com.arturoller.ghproxy.repository.GithubRepository;
import com.arturoller.ghproxy.repository.LocalGithubRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.springframework.http.HttpStatus;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class LocalGithubServiceTest {
    private GithubRepository githubRepository;
    private LocalGithubRepository localGithubRepository;
    private LocalGithubService localGithubService;

    @BeforeEach
    void setup() {
        githubRepository = mock(GithubRepository.class);
        localGithubRepository = mock(LocalGithubRepository.class);
        localGithubService = new LocalGithubService(githubRepository, localGithubRepository,
                Mappers.getMapper(LocalGithubMapper.class));
    }

    @Test
    void save_RepositoryNotSaved_FetchesFromGithubAndSaves() {
        // given
        when(localGithubRepository.existsByFullNameIgnoreCase("octocat/Hello-World")).thenReturn(false);
        when(githubRepository.getRepo("octocat", "Hello-World")).thenReturn(githubResponse());
        when(localGithubRepository.save(any(RepositoryDetails.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // when
        GithubRepoDto result = localGithubService.save("octocat", "Hello-World");

        // then
        assertAll(
                () -> assertEquals("octocat/Hello-World", result.fullName()),
                () -> assertEquals("My first repository", result.description()),
                () -> assertEquals("https://github.com/octocat/Hello-World.git", result.cloneUrl()),
                () -> assertEquals(42, result.stars()),
                () -> assertEquals("2011-01-26T19:01:12Z", result.createdAt())
        );
        verify(localGithubRepository).save(any(RepositoryDetails.class));
    }

    @Test
    void save_RepositoryAlreadySaved_ThrowsRepositoryAlreadySavedException() {
        // given
        when(localGithubRepository.existsByFullNameIgnoreCase("octocat/Hello-World")).thenReturn(true);

        // when
        RepositoryAlreadySavedException exception = assertThrows(RepositoryAlreadySavedException.class,
                () -> localGithubService.save("octocat", "Hello-World"));

        // then
        assertEquals(HttpStatus.CONFLICT, exception.getStatus());
        verify(githubRepository, never()).getRepo(any(), any());
        verify(localGithubRepository, never()).save(any());
    }

    @Test
    void get_RepositorySaved_ReturnsGithubRepoDto() {
        // given
        when(localGithubRepository.findByFullNameIgnoreCase("octocat/Hello-World"))
                .thenReturn(Optional.of(RepositoryDetails.from(githubResponse())));

        // when
        GithubRepoDto result = localGithubService.get("octocat", "Hello-World");

        // then
        assertAll(
                () -> assertEquals("octocat/Hello-World", result.fullName()),
                () -> assertEquals("My first repository", result.description()),
                () -> assertEquals(42, result.stars())
        );
    }

    @Test
    void get_RepositoryNotSaved_ThrowsRepositoryNotFoundException() {
        // given
        when(localGithubRepository.findByFullNameIgnoreCase("octocat/Hello-World")).thenReturn(Optional.empty());

        // when
        RepositoryNotFoundException exception = assertThrows(RepositoryNotFoundException.class,
                () -> localGithubService.get("octocat", "Hello-World"));

        // then
        assertEquals("Repository not found locally: octocat/Hello-World", exception.getMessage());
    }

    private static GithubRepoResponse githubResponse() {
        return new GithubRepoResponse("octocat/Hello-World", "My first repository",
                "https://github.com/octocat/Hello-World.git", 42, "2011-01-26T19:01:12Z");
    }
}
