package edu.sst.volunteershifthub;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:tests;DB_CLOSE_DELAY=-1")
@AutoConfigureMockMvc
@Transactional
class ApiIntegrationTest {
  @Autowired MockMvc mvc;
  @Autowired ObjectMapper json;
  String profile =
      "{\"organizationName\":\"River Cleanup"
          + " Collective\",\"email\":\"river-team@example.test\",\"mission\":\"Organizes riverside"
          + " cleanups\",\"tags\":[\"environment\"]}";

  long createProfile() throws Exception {
    return json.readTree(
            mvc.perform(post("/api/profiles").contentType("application/json").content(profile))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString())
        .get("id")
        .asLong();
  }

  @Test
  void profilesLifecycle() throws Exception {
    long id = createProfile();
    mvc.perform(get("/api/profiles"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content[0].email").value("river-team@example.test"));
    mvc.perform(get("/api/profiles/{id}", id))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.organizationName").value("River Cleanup Collective"));
    mvc.perform(get("/api/profiles/search?tag=EnViRoNmEnT"))
        .andExpect(jsonPath("$.content.length()").value(1));
    mvc.perform(get("/api/profiles/search?tag=env")).andExpect(jsonPath("$.content").isEmpty());
    mvc.perform(
            patch("/api/profiles/{id}", id)
                .contentType("application/json")
                .content("{\"mission\":\"New mission\"}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.email").value("river-team@example.test"))
        .andExpect(jsonPath("$.mission").value("New mission"));
    mvc.perform(put("/api/profiles/{id}", id).contentType("application/json").content(profile))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(id))
        .andExpect(jsonPath("$.mission").value("Organizes riverside cleanups"));
  }

  @Test
  void profilesErrors() throws Exception {
    createProfile();
    mvc.perform(
            post("/api/profiles")
                .contentType("application/json")
                .content(profile.replace("river-team", "RIVER-TEAM")))
        .andExpect(status().isConflict());
    mvc.perform(post("/api/profiles").contentType("application/json").content("{}"))
        .andExpect(status().isBadRequest());
    mvc.perform(get("/api/profiles/999999")).andExpect(status().isNotFound());
    mvc.perform(get("/api/profiles/search?tag= ")).andExpect(status().isBadRequest());
  }

  @Test
  void listingsLifecycle() throws Exception {
    long owner = createProfile();
    String body =
        "{\"title\":\"Riverside sorting shift\",\"description\":\"Saturday 09:00 at the east"
            + " entrance\",\"tags\":[\"cleanup\"],\"ownerId\":"
            + owner
            + "}";
    long id =
        json.readTree(
                mvc.perform(post("/api/listings").contentType("application/json").content(body))
                    .andExpect(status().isCreated())
                    .andReturn()
                    .getResponse()
                    .getContentAsString())
            .get("id")
            .asLong();
    mvc.perform(get("/api/listings"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content.length()").value(1));
    mvc.perform(get("/api/listings/{id}", id))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.ownerId").value(owner))
        .andExpect(jsonPath("$.owner").doesNotExist());
    mvc.perform(get("/api/listings/search?tag=ClEaNuP"))
        .andExpect(jsonPath("$.content.length()").value(1));
    mvc.perform(get("/api/listings/search?tag=clean")).andExpect(jsonPath("$.content").isEmpty());
    mvc.perform(get("/api/listings/by-owner/{id}", owner))
        .andExpect(jsonPath("$.content.length()").value(1));
    mvc.perform(
            patch("/api/listings/{id}", id)
                .contentType("application/json")
                .content("{\"title\":\"Updated\"}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.description").value("Saturday 09:00 at the east entrance"))
        .andExpect(jsonPath("$.ownerId").value(owner));
    mvc.perform(put("/api/listings/{id}", id).contentType("application/json").content(body))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(id));
    mvc.perform(
            put("/api/listings/{id}", id)
                .contentType("application/json")
                .content("{\"title\":\"Incomplete\"}"))
        .andExpect(status().isBadRequest());
    mvc.perform(
            patch("/api/listings/{id}", id)
                .contentType("application/json")
                .content("{\"ownerId\":999999}"))
        .andExpect(status().isNotFound());
  }

  @Test
  void emptyOwnerAndListingErrors() throws Exception {
    long owner = createProfile();
    mvc.perform(get("/api/listings/by-owner/{id}", owner))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content").isEmpty());
    mvc.perform(get("/api/listings/by-owner/999999")).andExpect(status().isNotFound());
    mvc.perform(get("/api/listings/999999")).andExpect(status().isNotFound());
    mvc.perform(
            post("/api/listings")
                .contentType("application/json")
                .content(
                    "{\"title\":\"Test\",\"description\":\"Meet"
                        + " here\",\"tags\":[],\"ownerId\":999999}"))
        .andExpect(status().isNotFound());
    mvc.perform(post("/api/listings").contentType("application/json").content("{}"))
        .andExpect(status().isBadRequest());
  }
}
