package edu.sst.homerepairservicehub.dto;

import tools.jackson.databind.JsonNode;

public record RepairRequestPatchRequest(
        JsonNode title,
        JsonNode description,
        JsonNode tags,
        JsonNode ownerId
) {
}
