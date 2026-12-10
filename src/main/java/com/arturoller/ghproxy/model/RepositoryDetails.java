package com.arturoller.ghproxy.model;

import com.arturoller.ghproxy.dto.GithubRepoResponse;
import jakarta.persistence.*;
import lombok.*;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Entity
@Table(name = "repository_details")
public class RepositoryDetails {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Setter(AccessLevel.NONE)
    private Long id;

    @Column(nullable = false, unique = true)
    private String fullName;
    @Column(length = 1000)
    private String description;
    private String cloneUrl;
    private Integer stars;
    private String createdAt;

    public static RepositoryDetails from(GithubRepoResponse response) {
        return new RepositoryDetails(
                null,
                response.fullName(),
                response.description(),
                response.cloneUrl(),
                response.stars(),
                response.createdAt()
        );
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof RepositoryDetails other)) return false;
        return id != null && id.equals(other.getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
