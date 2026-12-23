package edu.sst.homerepairservicehub.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.Set;

public record CustomerProfileReplaceRequest(
        @NotBlank String name,
        @NotBlank @Email String email,
        @NotBlank String description,
        @NotEmpty Set<@NotBlank String> tags
) {
}
