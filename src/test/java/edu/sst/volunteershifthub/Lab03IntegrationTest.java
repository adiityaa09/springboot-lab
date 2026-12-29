package edu.sst.volunteershifthub;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.node.ObjectNode;
import edu.sst.volunteershifthub.repository.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:lab3;DB_CLOSE_DELAY=-1")
@AutoConfigureMockMvc
class Lab03IntegrationTest {
  @Autowired MockMvc mvc;
  @Autowired ObjectMapper json;
  @Autowired VolunteerShiftRepository listings;
  @Autowired OrganizerProfileRepository profiles;

  @BeforeEach
  void clean() {
    listings.deleteAll();
    profiles.deleteAll();
  }

  ObjectNode profile(String email) {
    ObjectNode body = json.createObjectNode();
    body.put("organizationName", "River Cleanup Collective");
    body.put("email", email);
    body.put("mission", "Organizes riverside cleanups");
    body.putArray("tags").add("cleanup");
    return body;
  }

  ObjectNode listing(long owner) {
    ObjectNode body = json.createObjectNode();
    body.put("title", "Riverside sorting shift");
    body.put("description", "Saturday 09:00 at the east entrance");
    body.put("ownerId", owner);
    body.putArray("tags").add("cleanup");
    return body;
  }

  long create(String route, ObjectNode body) throws Exception {
    return json.readTree(
            mvc.perform(post(route).contentType("application/json").content(body.toString()))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString())
        .get("id")
        .asLong();
  }

  @Test
  void allFiveRoutesPageFilterAndSortInDatabase() throws Exception {
    long owner = create("/api/profiles", profile("first@example.test"));
    long second = create("/api/profiles", profile("second@example.test"));
    ObjectNode unmatched = profile("third@example.test");
    unmatched.putArray("tags").add("other");
    create("/api/profiles", unmatched);
    long firstListing = create("/api/listings", listing(owner));
    long secondListing = create("/api/listings", listing(owner));
    ObjectNode other = listing(second);
    other.putArray("tags").add("other");
    create("/api/listings", other);
    String[] routes = {
      "/api/profiles",
      "/api/profiles/search?tag=ClEaNuP",
      "/api/listings",
      "/api/listings/search?tag=ClEaNuP",
      "/api/listings/by-owner/" + owner
    };
    for (String route : routes) {
      int total = route.contains("search") || route.contains("by-owner") ? 2 : 3;
      String separator = route.contains("?") ? "&" : "?";
      mvc.perform(get(route + separator + "page=1&size=1"))
          .andExpect(status().isOk())
          .andExpect(jsonPath("$.page").value(1))
          .andExpect(jsonPath("$.size").value(1))
          .andExpect(jsonPath("$.totalElements").value(total))
          .andExpect(jsonPath("$.totalPages").value(total))
          .andExpect(jsonPath("$.content.length()").value(1))
          .andExpect(
              jsonPath("$.content[0].id")
                  .value(route.startsWith("/api/profiles") ? second : secondListing))
          .andExpect(jsonPath("$.first").value(false))
          .andExpect(jsonPath("$.last").value(total == 2));
      mvc.perform(get(route + separator + "page=99&size=1"))
          .andExpect(status().isOk())
          .andExpect(jsonPath("$.content").isEmpty())
          .andExpect(jsonPath("$.totalElements").value(total))
          .andExpect(jsonPath("$.last").value(true));
    }
    assertThat(firstListing).isLessThan(secondListing);
  }

  @Test
  void emptyPageDefaultsAndNoMatches() throws Exception {
    for (String route :
        new String[] {
          "/api/profiles",
          "/api/listings",
          "/api/profiles/search?tag=cleanup",
          "/api/listings/search?tag=cleanup"
        }) {
      mvc.perform(get(route))
          .andExpect(status().isOk())
          .andExpect(jsonPath("$.content").isEmpty())
          .andExpect(jsonPath("$.page").value(0))
          .andExpect(jsonPath("$.size").value(10))
          .andExpect(jsonPath("$.totalElements").value(0))
          .andExpect(jsonPath("$.totalPages").value(0))
          .andExpect(jsonPath("$.first").value(true))
          .andExpect(jsonPath("$.last").value(true));
    }
    long owner = create("/api/profiles", profile("empty@example.test"));
    mvc.perform(get("/api/listings/by-owner/" + owner + "?page=50"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.first").value(true))
        .andExpect(jsonPath("$.last").value(true));
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "/api/profiles/0",
        "/api/profiles/-1",
        "/api/listings/0",
        "/api/listings/nope",
        "/api/listings/by-owner/0",
        "/api/profiles?page=-1",
        "/api/listings?size=0",
        "/api/profiles?size=101",
        "/api/listings?page=nope",
        "/api/profiles/search",
        "/api/listings/search?tag=",
        "/api/profiles/search?tag=   ",
        "/api/listings/search?tag=cleanup&size=101",
        "/api/listings/by-owner/1?page=-1"
      })
  void invalidParametersHaveStructuredErrors(String route) throws Exception {
    mvc.perform(get(route))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.status").value(400))
        .andExpect(jsonPath("$.message").isString())
        .andExpect(jsonPath("$.path").isString())
        .andExpect(jsonPath("$.errors").isNotEmpty());
  }

  @Test
  void explicitNullRejectedOmittedFieldsPreservedAndEmptyPatchValid() throws Exception {
    long owner = create("/api/profiles", profile("patch@example.test"));
    long shift = create("/api/listings", listing(owner));
    for (String field : new String[] {"organizationName", "email", "mission", "tags"})
      mvc.perform(
              patch("/api/profiles/" + owner)
                  .contentType("application/json")
                  .content("{\"" + field + "\":null}"))
          .andExpect(status().isBadRequest())
          .andExpect(jsonPath("$.errors." + field).exists());
    for (String field : new String[] {"title", "description", "tags", "ownerId"})
      mvc.perform(
              patch("/api/listings/" + shift)
                  .contentType("application/json")
                  .content("{\"" + field + "\":null}"))
          .andExpect(status().isBadRequest())
          .andExpect(jsonPath("$.errors." + field).exists());
    mvc.perform(patch("/api/profiles/" + owner).contentType("application/json").content("{}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.email").value("patch@example.test"));
    mvc.perform(patch("/api/listings/" + shift).contentType("application/json").content("{}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.title").value("Riverside sorting shift"));
    mvc.perform(
            patch("/api/listings/" + shift)
                .contentType("application/json")
                .content("{\"tags\":[]}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.tags").isEmpty())
        .andExpect(jsonPath("$.ownerId").value(owner));
  }

  @Test
  void trimmedBoundariesAndTagLimit() throws Exception {
    ObjectNode body = profile("bounds@example.test");
    body.put("organizationName", "  AB  ");
    body.put("mission", "  ABCDE  ");
    body.putArray("tags").add("  " + "x".repeat(40) + "  ");
    long owner = create("/api/profiles", body);
    mvc.perform(get("/api/profiles/" + owner))
        .andExpect(jsonPath("$.organizationName").value("AB"))
        .andExpect(jsonPath("$.mission").value("ABCDE"));
    for (String name : new String[] {" A ", "x".repeat(101), "   "}) {
      body.put("organizationName", name);
      mvc.perform(
              put("/api/profiles/" + owner)
                  .contentType("application/json")
                  .content(body.toString()))
          .andExpect(status().isBadRequest())
          .andExpect(jsonPath("$.errors.organizationName").exists());
    }
    body.put("organizationName", "Valid name");
    body.putArray("tags").add("x".repeat(41));
    mvc.perform(
            put("/api/profiles/" + owner).contentType("application/json").content(body.toString()))
        .andExpect(status().isBadRequest());
    var tags = body.putArray("tags");
    for (int i = 0; i < 11; i++) tags.add("same");
    mvc.perform(
            put("/api/profiles/" + owner).contentType("application/json").content(body.toString()))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.errors.tags").exists());
    mvc.perform(get("/api/profiles/search").param("tag", "x".repeat(41)))
        .andExpect(status().isBadRequest());
  }

  @Test
  void invalidListingBodiesDoNotCreateOrUpdate() throws Exception {
    long owner = create("/api/profiles", profile("valid@example.test"));
    long shift = create("/api/listings", listing(owner));
    for (String body :
        new String[] {
          "{}",
          "{\"title\":\"x\"}",
          "{\"description\":\"tiny\"}",
          "{\"tags\":[null]}",
          "{\"tags\":[\" \"]}",
          "{\"ownerId\":0}"
        }) {
      mvc.perform(post("/api/listings").contentType("application/json").content(body))
          .andExpect(status().isBadRequest());
      mvc.perform(put("/api/listings/" + shift).contentType("application/json").content(body))
          .andExpect(status().isBadRequest());
      if (!body.equals("{}"))
        mvc.perform(patch("/api/listings/" + shift).contentType("application/json").content(body))
            .andExpect(status().isBadRequest());
    }
    mvc.perform(get("/api/listings/" + shift))
        .andExpect(jsonPath("$.title").value("Riverside sorting shift"));
    assertThat(listings.count()).isEqualTo(1);
  }

  @Test
  void duplicateUpdateAndMissingOwnerRollBackEveryChange() throws Exception {
    long owner = create("/api/profiles", profile("one@example.test"));
    long other = create("/api/profiles", profile("two@example.test"));
    mvc.perform(
            patch("/api/profiles/" + other)
                .contentType("application/json")
                .content("{\"organizationName\":\"Changed name\",\"email\":\"ONE@example.test\"}"))
        .andExpect(status().isConflict())
        .andExpect(jsonPath("$.status").value(409))
        .andExpect(jsonPath("$.errors").isEmpty());
    mvc.perform(get("/api/profiles/" + other))
        .andExpect(jsonPath("$.organizationName").value("River Cleanup Collective"))
        .andExpect(jsonPath("$.email").value("two@example.test"));
    long shift = create("/api/listings", listing(owner));
    mvc.perform(
            patch("/api/listings/" + shift)
                .contentType("application/json")
                .content("{\"title\":\"Changed title\",\"ownerId\":999999}"))
        .andExpect(status().isNotFound());
    mvc.perform(get("/api/listings/" + shift))
        .andExpect(jsonPath("$.title").value("Riverside sorting shift"));
  }

  @Test
  void malformedBodiesAndFrameworkStatuses() throws Exception {
    for (String body : new String[] {"{", "", "{\"ownerId\":\"abc\"}", "{\"ownerId\":1.5}", "[]"})
      mvc.perform(post("/api/listings").contentType("application/json").content(body))
          .andExpect(status().isBadRequest())
          .andExpect(jsonPath("$.errors").isNotEmpty());
    mvc.perform(delete("/api/profiles"))
        .andExpect(status().isMethodNotAllowed())
        .andExpect(jsonPath("$.status").value(405));
    mvc.perform(post("/api/profiles").contentType("text/plain").content("text"))
        .andExpect(status().isUnsupportedMediaType())
        .andExpect(jsonPath("$.status").value(415));
    mvc.perform(get("/api/profiles/999999"))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.path").value("/api/profiles/999999"));
  }

  @Test
  void profileInvalidUpdatesAndUpperBoundaries() throws Exception {
    ObjectNode body = profile("limits@example.test");
    body.put("organizationName", "x".repeat(100));
    body.put("mission", "x".repeat(1000));
    var tags = body.putArray("tags");
    for (int i = 0; i < 10; i++) tags.add("tag" + i);
    long id = create("/api/profiles", body);
    for (String field : new String[] {"organizationName", "email", "mission", "tags"}) {
      ObjectNode missing = body.deepCopy();
      missing.remove(field);
      mvc.perform(post("/api/profiles").contentType("application/json").content(missing.toString()))
          .andExpect(status().isBadRequest());
      mvc.perform(
              put("/api/profiles/" + id)
                  .contentType("application/json")
                  .content(missing.toString()))
          .andExpect(status().isBadRequest());
    }
    ObjectNode bad = json.createObjectNode();
    bad.put("mission", "tiny");
    mvc.perform(
            patch("/api/profiles/" + id).contentType("application/json").content(bad.toString()))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.errors.mission").exists());
    bad.removeAll();
    bad.put("email", "not-an-email");
    mvc.perform(
            patch("/api/profiles/" + id).contentType("application/json").content(bad.toString()))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.errors.email").exists());
    bad.put("email", "x".repeat(250) + "@example.test");
    mvc.perform(
            patch("/api/profiles/" + id).contentType("application/json").content(bad.toString()))
        .andExpect(status().isBadRequest());
    mvc.perform(get("/api/profiles/" + id))
        .andExpect(jsonPath("$.mission").value("x".repeat(1000)))
        .andExpect(jsonPath("$.email").value("limits@example.test"));
  }
}
