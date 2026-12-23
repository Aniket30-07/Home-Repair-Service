package edu.sst.homerepairservicehub.dto;

import tools.jackson.databind.JsonNode;

public record CustomerProfilePatchRequest(
        JsonNode name,
        JsonNode email,
        JsonNode description,
        JsonNode tags
) {
}
