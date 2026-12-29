package edu.sst.volunteershifthub;

import static org.assertj.core.api.Assertions.assertThat;

import edu.sst.volunteershifthub.dto.*;
import edu.sst.volunteershifthub.service.*;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.builder.SpringApplicationBuilder;

class PersistenceRestartTest {
  @TempDir Path directory;

  @Test
  void recordsSurviveApplicationRestart() {
    String url =
        "jdbc:h2:file:"
            + directory.resolve("restart").toAbsolutePath().toString().replace('\\', '/');
    String[] args = {"--spring.datasource.url=" + url, "--server.port=0"};
    Long profileId;
    Long listingId;
    try (var context = new SpringApplicationBuilder(VolunteerShiftHubApplication.class).run(args)) {
      profileId =
          context
              .getBean(OrganizerProfileService.class)
              .create(
                  new OrganizerProfileCreateRequest(
                      "River Cleanup Collective",
                      "river-team@example.test",
                      "Organizes riverside cleanups",
                      List.of("environment")))
              .id();
      listingId =
          context
              .getBean(VolunteerShiftService.class)
              .create(
                  new VolunteerShiftCreateRequest(
                      "Riverside sorting shift",
                      "Saturday 09:00 at the east entrance",
                      List.of("cleanup"),
                      profileId))
              .id();
    }
    try (var context = new SpringApplicationBuilder(VolunteerShiftHubApplication.class).run(args)) {
      assertThat(context.getBean(OrganizerProfileService.class).findById(profileId).email())
          .isEqualTo("river-team@example.test");
      assertThat(context.getBean(VolunteerShiftService.class).findById(listingId).ownerId())
          .isEqualTo(profileId);
      assertThat(
              context.getBean(VolunteerShiftService.class).searchByTag("CLEANUP", 0, 10).content())
          .hasSize(1);
    }
  }
}
