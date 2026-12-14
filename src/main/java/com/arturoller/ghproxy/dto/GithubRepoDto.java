package com.arturoller.ghproxy.dto;

public record GithubRepoDto(
        String fullName,
        String description,
        String cloneUrl,
        Integer stars,
        String createdAt
) {
}
