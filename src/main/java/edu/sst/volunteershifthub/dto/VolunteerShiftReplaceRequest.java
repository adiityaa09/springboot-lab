package edu.sst.volunteershifthub.dto;

import edu.sst.volunteershifthub.validation.TrimmedText;
import jakarta.validation.constraints.*;
import java.util.List;

public record VolunteerShiftReplaceRequest(
    @NotNull @TrimmedText(min = 2, max = 100) String title,
    @NotNull @TrimmedText(min = 5, max = 1000) String description,
    @NotNull @Size(max = 10) List<@NotNull @TrimmedText String> tags,
    @NotNull @Positive Long ownerId) {}
