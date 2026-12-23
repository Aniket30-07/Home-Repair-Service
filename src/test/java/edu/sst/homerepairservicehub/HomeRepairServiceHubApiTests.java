package edu.sst.homerepairservicehub;

import edu.sst.homerepairservicehub.repository.CustomerProfileRepository;
import edu.sst.homerepairservicehub.repository.RepairRequestRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class HomeRepairServiceHubApiTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private RepairRequestRepository repairRequestRepository;

    @Autowired
    private CustomerProfileRepository customerProfileRepository;

    @BeforeEach
    void clearDatabase() {
        repairRequestRepository.deleteAll();
        customerProfileRepository.deleteAll();
    }

    @Test
    void createsAndSearchesProfileAndListingAndPatchPreservesOtherFields() throws Exception {
        String profile = """
                {
                  "name": "Sam Patel",
                  "email": "sam@example.test",
                  "description": "Customer in North District",
                  "tags": ["north-district"]
                }
                """;

        String profileResponse = mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(profile))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.name").value("Sam Patel"))
                .andReturn().getResponse().getContentAsString();
        long ownerId = tools.jackson.databind.json.JsonMapper.builder().build()
                .readTree(profileResponse).get("id").asLong();

        mockMvc.perform(get("/api/profiles/search").param("tag", "NORTH-DISTRICT"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].email").value("sam@example.test"));

        String listing = """
                {
                  "title": "Leaking kitchen tap",
                  "description": "Kitchen tap leaks at the base",
                  "tags": ["plumbing"],
                  "ownerId": %d
                }
                """.formatted(ownerId);
        String listingResponse = mockMvc.perform(post("/api/listings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(listing))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.ownerId").value(ownerId))
                .andExpect(jsonPath("$.description").value("Kitchen tap leaks at the base"))
                .andReturn().getResponse().getContentAsString();
        long listingId = tools.jackson.databind.json.JsonMapper.builder().build()
                .readTree(listingResponse).get("id").asLong();

        mockMvc.perform(get("/api/listings/search").param("tag", "PLUMBING"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
        mockMvc.perform(get("/api/listings/by-owner/{ownerId}", ownerId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(listingId));

        mockMvc.perform(patch("/api/listings/{id}", listingId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Tap repair needed\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Tap repair needed"))
                .andExpect(jsonPath("$.description").value("Kitchen tap leaks at the base"))
                .andExpect(jsonPath("$.ownerId").value(ownerId));
        mockMvc.perform(get("/api/listings/{id}", listingId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Tap repair needed"));
    }

    @Test
    void rejectsInvalidInputAndDuplicateEmailAndReturnsNotFoundOrEmptyResults() throws Exception {
        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\",\"email\":\"bad\",\"description\":\"x\",\"tags\":[]}"))
                .andExpect(status().isBadRequest());

        String profile = """
                {
                  "name": "Sam Patel",
                  "email": "sam@example.test",
                  "description": "Customer in North District",
                  "tags": ["north-district"]
                }
                """;
        mockMvc.perform(post("/api/profiles").contentType(MediaType.APPLICATION_JSON).content(profile))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(profile.replace("sam@example.test", "SAM@example.test")))
                .andExpect(status().isConflict());

        mockMvc.perform(get("/api/profiles/search").param("tag", "missing"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
        mockMvc.perform(get("/api/profiles/{id}", 999999))
                .andExpect(status().isNotFound());
        mockMvc.perform(get("/api/listings/by-owner/{ownerId}", 999999))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value(containsString("Customer profile not found")));
        mockMvc.perform(patch("/api/profiles/{id}", 999999)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"description\":null}"))
                .andExpect(status().isNotFound());
    }
}
