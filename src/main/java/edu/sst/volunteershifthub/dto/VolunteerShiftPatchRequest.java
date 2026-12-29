package edu.sst.volunteershifthub.dto;

import com.fasterxml.jackson.annotation.*;
import edu.sst.volunteershifthub.validation.TrimmedText;
import jakarta.validation.constraints.*;
import java.util.List;

public class VolunteerShiftPatchRequest {
  @TrimmedText(min = 2, max = 100)
  private String title;

  public String title() {
    return title;
  }

  @JsonSetter(value = "title", nulls = Nulls.FAIL)
  public void setTitle(String value) {
    this.title = value;
  }

  @TrimmedText(min = 5, max = 1000)
  private String description;

  public String description() {
    return description;
  }

  @JsonSetter(value = "description", nulls = Nulls.FAIL)
  public void setDescription(String value) {
    this.description = value;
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

  @Positive private Long ownerId;

  public Long ownerId() {
    return ownerId;
  }

  @JsonSetter(value = "ownerId", nulls = Nulls.FAIL)
  public void setOwnerId(Long value) {
    this.ownerId = value;
  }
}
