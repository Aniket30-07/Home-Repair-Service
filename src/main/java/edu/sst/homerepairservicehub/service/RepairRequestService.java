package edu.sst.homerepairservicehub.service;

import tools.jackson.databind.JsonNode;
import edu.sst.homerepairservicehub.dto.RepairRequestCreateRequest;
import edu.sst.homerepairservicehub.dto.RepairRequestPatchRequest;
import edu.sst.homerepairservicehub.dto.RepairRequestReplaceRequest;
import edu.sst.homerepairservicehub.dto.RepairRequestResponse;
import edu.sst.homerepairservicehub.entity.CustomerProfile;
import edu.sst.homerepairservicehub.entity.RepairRequest;
import edu.sst.homerepairservicehub.repository.CustomerProfileRepository;
import edu.sst.homerepairservicehub.repository.RepairRequestRepository;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
@Transactional
public class RepairRequestService {

    private final RepairRequestRepository repository;
    private final CustomerProfileRepository profileRepository;

    public RepairRequestService(RepairRequestRepository repository, CustomerProfileRepository profileRepository) {
        this.repository = repository;
        this.profileRepository = profileRepository;
    }

    public RepairRequestResponse create(RepairRequestCreateRequest request) {
        RepairRequest repairRequest = new RepairRequest();
        repairRequest.setTitle(request.title().trim());
        repairRequest.setDescription(request.description().trim());
        repairRequest.setTags(normalizeTags(request.tags()));
        repairRequest.setOwner(getOwner(request.ownerId()));
        return response(repository.save(repairRequest));
    }

    @Transactional(Transactional.TxType.SUPPORTS)
    public List<RepairRequestResponse> findAll() {
        return repository.findAll().stream().map(this::response).toList();
    }

    @Transactional(Transactional.TxType.SUPPORTS)
    public RepairRequestResponse findById(Long id) {
        return response(getRequest(id));
    }

    public RepairRequestResponse replace(Long id, RepairRequestReplaceRequest request) {
        RepairRequest repairRequest = getRequest(id);
        repairRequest.setTitle(request.title().trim());
        repairRequest.setDescription(request.description().trim());
        repairRequest.setTags(normalizeTags(request.tags()));
        repairRequest.setOwner(getOwner(request.ownerId()));
        return response(repository.save(repairRequest));
    }

    public RepairRequestResponse patch(Long id, RepairRequestPatchRequest request) {
        RepairRequest repairRequest = getRequest(id);
        requireAnyPatchField(request.title(), request.description(), request.tags(), request.ownerId());

        if (request.title() != null) {
            repairRequest.setTitle(PatchValues.requiredText(request.title(), "title"));
        }
        if (request.description() != null) {
            repairRequest.setDescription(PatchValues.requiredText(request.description(), "description"));
        }
        if (request.tags() != null) {
            repairRequest.setTags(PatchValues.tags(request.tags()));
        }
        if (request.ownerId() != null) {
            long ownerId = PatchValues.positiveId(request.ownerId(), "ownerId");
            repairRequest.setOwner(getOwner(ownerId));
        }
        return response(repository.save(repairRequest));
    }

    @Transactional(Transactional.TxType.SUPPORTS)
    public List<RepairRequestResponse> searchByTag(String tag) {
        String queryTag = requiredTag(tag);
        return repository.findDistinctByTag(queryTag).stream().map(this::response).toList();
    }

    @Transactional(Transactional.TxType.SUPPORTS)
    public List<RepairRequestResponse> findByOwnerId(Long ownerId) {
        if (!profileRepository.existsById(ownerId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer profile not found");
        }
        return repository.findByOwner_Id(ownerId).stream().map(this::response).toList();
    }

    private RepairRequest getRequest(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Repair request not found"));
    }

    private CustomerProfile getOwner(Long ownerId) {
        return profileRepository.findById(ownerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer profile not found"));
    }

    private static Set<String> normalizeTags(Set<String> tags) {
        return tags.stream().map(String::trim)
                .collect(java.util.stream.Collectors.toCollection(LinkedHashSet::new));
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

    private RepairRequestResponse response(RepairRequest repairRequest) {
        return new RepairRequestResponse(repairRequest.getId(), repairRequest.getTitle(),
                repairRequest.getDescription(), Set.copyOf(repairRequest.getTags()),
                repairRequest.getOwner().getId());
    }
}
