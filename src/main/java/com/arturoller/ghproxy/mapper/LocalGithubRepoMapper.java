package com.arturoller.ghproxy.mapper;

import com.arturoller.ghproxy.dto.GithubRepoDto;
import com.arturoller.ghproxy.dto.GithubRepoResponse;
import com.arturoller.ghproxy.model.RepositoryDetails;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface LocalGithubRepoMapper {
    GithubRepoDto toDto(RepositoryDetails repo);
    GithubRepoResponse toResponse(RepositoryDetails repo);
}
