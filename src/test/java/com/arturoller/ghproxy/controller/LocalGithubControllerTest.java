package com.arturoller.ghproxy.controller;

import com.arturoller.ghproxy.dto.GithubRepoDto;
import com.arturoller.ghproxy.exception.RepositoryNotFoundException;
import com.arturoller.ghproxy.service.LocalGithubService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(LocalGithubController.class)
class LocalGithubControllerTest {
    @Autowired
    MockMvc mockMvc;

    @MockBean
    LocalGithubService localGithubService;

    @Test
    void getRepo_RepositorySaved_Returns200AndRepository() throws Exception {
        // given
        when(localGithubService.get("octocat", "Hello-World")).thenReturn(new GithubRepoDto(
                "octocat/Hello-World", "My first repository", "https://github.com/octocat/Hello-World.git",
                42, "2011-01-26T19:01:12Z"));

        // when
        ResultActions result = mockMvc.perform(get("/local/repositories/octocat/Hello-World"));

        // then
        result.andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName").value("octocat/Hello-World"))
                .andExpect(jsonPath("$.description").value("My first repository"))
                .andExpect(jsonPath("$.cloneUrl").value("https://github.com/octocat/Hello-World.git"))
                .andExpect(jsonPath("$.stars").value(42))
                .andExpect(jsonPath("$.createdAt").value("2011-01-26T19:01:12Z"));
    }

    @Test
    void getRepo_RepositoryNotSaved_Returns404() throws Exception {
        // given
        when(localGithubService.get("octocat", "Hello-World"))
                .thenThrow(new RepositoryNotFoundException("Repository not found locally: octocat/Hello-World"));

        // when
        ResultActions result = mockMvc.perform(get("/local/repositories/octocat/Hello-World"));

        // then
        result.andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Repository not found locally: octocat/Hello-World"))
                .andExpect(jsonPath("$.status").value("NOT_FOUND"));
    }
}
