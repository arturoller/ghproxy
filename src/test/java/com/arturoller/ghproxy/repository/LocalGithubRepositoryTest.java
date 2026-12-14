package com.arturoller.ghproxy.repository;

import com.arturoller.ghproxy.dto.GithubRepoResponse;
import com.arturoller.ghproxy.model.RepositoryDetails;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class LocalGithubRepositoryTest {
    @Autowired
    LocalGithubRepository localGithubRepository;

    @Test
    void findByFullName_RepositorySaved_ReturnsRepository() {
        // given
        localGithubRepository.save(repositoryDetails("octocat/Hello-World"));

        // when
        Optional<RepositoryDetails> result = localGithubRepository.findByFullNameIgnoreCase("octocat/Hello-World");

        // then
        assertTrue(result.isPresent());
        assertAll(
                () -> assertNotNull(result.get().getId()),
                () -> assertEquals("octocat/Hello-World", result.get().getFullName()),
                () -> assertEquals("My first repository", result.get().getDescription()),
                () -> assertEquals(42, result.get().getStars())
        );
    }

    @Test
    void findByFullName_RepositoryNotSaved_ReturnsEmpty() {
        // when
        Optional<RepositoryDetails> result = localGithubRepository.findByFullNameIgnoreCase("octocat/Hello-World");

        // then
        assertTrue(result.isEmpty());
    }

    @Test
    void existsByFullNameIgnoreCase_DifferentLetterCase_ReturnsTrue() {
        // given
        localGithubRepository.save(repositoryDetails("octocat/Hello-World"));

        // when
        boolean result = localGithubRepository.existsByFullNameIgnoreCase("OCTOCAT/hello-world");

        // then
        assertTrue(result);
    }

    @Test
    void saveAndFlush_DuplicateFullName_ThrowsDataIntegrityViolationException() {
        // given
        localGithubRepository.saveAndFlush(repositoryDetails("octocat/Hello-World"));
        RepositoryDetails duplicate = repositoryDetails("octocat/Hello-World");

        // then
        assertThrows(DataIntegrityViolationException.class, () -> localGithubRepository.saveAndFlush(duplicate));
    }

    private static RepositoryDetails repositoryDetails(String fullName) {
        return RepositoryDetails.from(new GithubRepoResponse(fullName, "My first repository",
                "https://github.com/" + fullName + ".git", 42, "2011-01-26T19:01:12Z"));
    }
}
