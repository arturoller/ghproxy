package com.arturoller.ghproxy.repository;

import com.arturoller.ghproxy.model.RepositoryDetails;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface LocalGithubRepository extends JpaRepository<RepositoryDetails, Long> {
    Optional<RepositoryDetails> findByFullNameIgnoreCase(String fullName);
    boolean existsByFullNameIgnoreCase(String fullName);
}
