package edu.sst.homerepairservicehub.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.Set;

public record RepairRequestReplaceRequest(
        @NotBlank String title,
        @NotBlank String description,
        @NotEmpty Set<@NotBlank String> tags,
        @NotNull Long ownerId
) {
}
