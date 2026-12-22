package edu.sst.volunteershifthub.dto;

import jakarta.validation.constraints.*;
import java.util.Set;

public record VolunteerShiftResponse(
    Long id,
    @Size(max = 4000) String title,
    @Size(max = 4000) String description,
    Set<@NotBlank @Size(max = 100) String> tags,
    @Positive Long ownerId) {}
