package edu.sst.homerepairservicehub.service;

import tools.jackson.databind.JsonNode;
import edu.sst.homerepairservicehub.dto.CustomerProfileCreateRequest;
import edu.sst.homerepairservicehub.dto.CustomerProfilePatchRequest;
import edu.sst.homerepairservicehub.dto.CustomerProfileReplaceRequest;
import edu.sst.homerepairservicehub.dto.CustomerProfileResponse;
import edu.sst.homerepairservicehub.entity.CustomerProfile;
import edu.sst.homerepairservicehub.repository.CustomerProfileRepository;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
@Transactional
public class CustomerProfileService {

    private final CustomerProfileRepository repository;

    public CustomerProfileService(CustomerProfileRepository repository) {
        this.repository = repository;
    }

    public CustomerProfileResponse create(CustomerProfileCreateRequest request) {
        ensureEmailAvailable(request.email(), null);
        CustomerProfile profile = new CustomerProfile();
        profile.setName(request.name().trim());
        profile.setEmail(normalizeEmail(request.email()));
        profile.setDescription(request.description().trim());
        profile.setTags(normalizeTags(request.tags()));
        return response(repository.save(profile));
    }

    @Transactional(Transactional.TxType.SUPPORTS)
    public List<CustomerProfileResponse> findAll() {
        return repository.findAll().stream().map(this::response).toList();
    }

    @Transactional(Transactional.TxType.SUPPORTS)
    public CustomerProfileResponse findById(Long id) {
        return response(getProfile(id));
    }

    public CustomerProfileResponse replace(Long id, CustomerProfileReplaceRequest request) {
        CustomerProfile profile = getProfile(id);
        ensureEmailAvailable(request.email(), id);
        profile.setName(request.name().trim());
        profile.setEmail(normalizeEmail(request.email()));
        profile.setDescription(request.description().trim());
        profile.setTags(normalizeTags(request.tags()));
        return response(repository.save(profile));
    }

    public CustomerProfileResponse patch(Long id, CustomerProfilePatchRequest request) {
        CustomerProfile profile = getProfile(id);
        requireAnyPatchField(request.name(), request.email(), request.description(), request.tags());

        if (request.name() != null) {
            profile.setName(PatchValues.requiredText(request.name(), "name"));
        }
        if (request.email() != null) {
            String email = PatchValues.requiredText(request.email(), "email");
            if (!email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
                throw PatchValues.invalid("email must be a valid email address");
            }
            ensureEmailAvailable(email, id);
            profile.setEmail(normalizeEmail(email));
        }
        if (request.description() != null) {
            profile.setDescription(PatchValues.requiredText(request.description(), "description"));
        }
        if (request.tags() != null) {
            profile.setTags(PatchValues.tags(request.tags()));
        }
        return response(repository.save(profile));
    }

    @Transactional(Transactional.TxType.SUPPORTS)
    public List<CustomerProfileResponse> searchByTag(String tag) {
        String queryTag = requiredTag(tag);
        return repository.findDistinctByTag(queryTag).stream().map(this::response).toList();
    }

    private CustomerProfile getProfile(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer profile not found"));
    }

    private void ensureEmailAvailable(String email, Long currentId) {
        repository.findByEmailIgnoreCase(email.trim()).ifPresent(existing -> {
            if (!existing.getId().equals(currentId)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Contact email is already in use");
            }
        });
    }

    private static String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private static Set<String> normalizeTags(Set<String> tags) {
        return tags.stream().map(String::trim)
                .collect(java.util.stream.Collectors.toCollection(java.util.LinkedHashSet::new));
    }

    private static String requiredTag(String tag) {
        if (tag == null || tag.isBlank()) {
            throw PatchValues.invalid("tag must not be blank");
        }
        return tag.trim();
    }

    private static void requireAnyPatchField(JsonNode... fields) {
        for (JsonNode field : fields) {
            if (field != null) {
                return;
            }
        }
        throw PatchValues.invalid("patch must include at least one field");
    }

    private CustomerProfileResponse response(CustomerProfile profile) {
        return new CustomerProfileResponse(profile.getId(), profile.getName(), profile.getEmail(),
                profile.getDescription(), Set.copyOf(profile.getTags()));
    }
}
