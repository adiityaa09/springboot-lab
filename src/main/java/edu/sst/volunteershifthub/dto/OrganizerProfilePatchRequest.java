package edu.sst.volunteershifthub.dto;

import com.fasterxml.jackson.annotation.*;
import edu.sst.volunteershifthub.validation.TrimmedText;
import jakarta.validation.constraints.*;
import java.util.List;

public class OrganizerProfilePatchRequest {
  @TrimmedText(min = 2, max = 100)
  private String organizationName;

  public String organizationName() {
    return organizationName;
  }

  @JsonSetter(value = "organizationName", nulls = Nulls.FAIL)
  public void setOrganizationName(String value) {
    this.organizationName = value;
  }

  @Email
  @Size(max = 254)
  @TrimmedText(max = 254)
  private String email;

  public String email() {
    return email;
  }

  @JsonSetter(value = "email", nulls = Nulls.FAIL)
  public void setEmail(String value) {
    this.email = value;
  }

  @TrimmedText(min = 5, max = 1000)
  private String mission;

  public String mission() {
    return mission;
  }

  @JsonSetter(value = "mission", nulls = Nulls.FAIL)
  public void setMission(String value) {
    this.mission = value;
  }

  @Size(max = 10)
  private List<@NotNull @TrimmedText String> tags;

  public List<@NotNull @TrimmedText String> tags() {
    return tags;
  }

  @JsonSetter(value = "tags", nulls = Nulls.FAIL)
  public void setTags(List<@NotNull @TrimmedText String> value) {
    this.tags = value;
  }
}
