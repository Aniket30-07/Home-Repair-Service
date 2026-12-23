package edu.sst.homerepairservicehub.service;

import tools.jackson.databind.JsonNode;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.LinkedHashSet;
import java.util.Set;

final class PatchValues {

    private PatchValues() {
    }

    static String requiredText(JsonNode value, String field) {
        if (value == null || !value.isTextual() || value.asText().isBlank()) {
            throw invalid(field + " must be a non-empty string");
        }
        return value.asText().trim();
    }

    static Set<String> tags(JsonNode value) {
        if (value == null || !value.isArray() || value.isEmpty()) {
            throw invalid("tags must be a non-empty array of strings");
        }

        Set<String> tags = new LinkedHashSet<>();
        for (JsonNode tag : value) {
            if (!tag.isTextual() || tag.asText().isBlank()) {
                throw invalid("tags must contain only non-empty strings");
            }
            tags.add(tag.asText().trim());
        }
        return tags;
    }

    static long positiveId(JsonNode value, String field) {
        if (value == null || !value.isIntegralNumber() || !value.canConvertToLong() || value.longValue() <= 0) {
            throw invalid(field + " must be a positive integer");
        }
        return value.longValue();
    }

    static ResponseStatusException invalid(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}
