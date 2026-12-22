package edu.sst.volunteershifthub.dto;

import jakarta.validation.constraints.*;
import java.util.Set;

public record VolunteerShiftReplaceRequest(
    @NotBlank @Size(max = 4000) String title,
    @NotBlank @Size(max = 4000) String description,
    @NotNull Set<@NotBlank @Size(max = 100) String> tags,
    @NotNull @Positive Long ownerId) {}
