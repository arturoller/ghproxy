package com.arturoller.ghproxy.controller;

import com.arturoller.ghproxy.dto.GithubRepoDto;
import com.arturoller.ghproxy.exception.RepositoryAlreadySavedException;
import com.arturoller.ghproxy.service.GithubService;
import com.arturoller.ghproxy.service.LocalGithubService;
import feign.FeignException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(GithubController.class)
class GithubControllerTest {
    @Autowired
    MockMvc mockMvc;

    @MockBean
    GithubService githubService;

    @MockBean
    LocalGithubService localGithubService;

    @Test
    void getRepo_RepositoryExists_Returns200AndRepository() throws Exception {
        // given
        when(githubService.getRepo("octocat", "Hello-World")).thenReturn(repoDto());

        // when
        ResultActions result = mockMvc.perform(get("/repositories/octocat/Hello-World"));

        // then
        result.andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName").value("octocat/Hello-World"))
                .andExpect(jsonPath("$.description").value("My first repository"))
                .andExpect(jsonPath("$.cloneUrl").value("https://github.com/octocat/Hello-World.git"))
                .andExpect(jsonPath("$.stars").value(42))
                .andExpect(jsonPath("$.createdAt").value("2011-01-26T19:01:12Z"));
    }

    @Test
    void getRepo_RepositoryNotFoundOnGithub_Returns404() throws Exception {
        // given
        when(githubService.getRepo("octocat", "unknown")).thenThrow(mock(FeignException.NotFound.class));

        // when
        ResultActions result = mockMvc.perform(get("/repositories/octocat/unknown"));

        // then
        result.andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Repository not found on GitHub"))
                .andExpect(jsonPath("$.status").value("NOT_FOUND"));
    }

    @Test
    void getRepo_GithubError_Returns502() throws Exception {
        // given
        when(githubService.getRepo("octocat", "Hello-World")).thenThrow(mock(FeignException.Forbidden.class));

        // when
        ResultActions result = mockMvc.perform(get("/repositories/octocat/Hello-World"));

        // then
        result.andExpect(status().isBadGateway())
                .andExpect(jsonPath("$.message").value("GitHub API error"))
                .andExpect(jsonPath("$.status").value("BAD_GATEWAY"));
    }

    @Test
    void saveRepo_RepositoryNotSaved_Returns201AndRepository() throws Exception {
        // given
        when(localGithubService.save("octocat", "Hello-World")).thenReturn(repoDto());

        // when
        ResultActions result = mockMvc.perform(post("/repositories/octocat/Hello-World"));

        // then
        result.andExpect(status().isCreated())
                .andExpect(jsonPath("$.fullName").value("octocat/Hello-World"))
                .andExpect(jsonPath("$.stars").value(42));
    }

    @Test
    void saveRepo_RepositoryAlreadySaved_Returns409() throws Exception {
        // given
        when(localGithubService.save("octocat", "Hello-World"))
                .thenThrow(new RepositoryAlreadySavedException("Repository already saved: octocat/Hello-World"));

        // when
        ResultActions result = mockMvc.perform(post("/repositories/octocat/Hello-World"));

        // then
        result.andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Repository already saved: octocat/Hello-World"))
                .andExpect(jsonPath("$.status").value("CONFLICT"));
    }

    private static GithubRepoDto repoDto() {
        return new GithubRepoDto("octocat/Hello-World", "My first repository",
                "https://github.com/octocat/Hello-World.git", 42, "2011-01-26T19:01:12Z");
    }
}
