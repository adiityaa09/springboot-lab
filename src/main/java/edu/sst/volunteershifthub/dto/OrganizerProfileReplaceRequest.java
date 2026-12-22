package edu.sst.volunteershifthub.dto;

import jakarta.validation.constraints.*;
import java.util.Set;

public record OrganizerProfileReplaceRequest(
    @NotBlank @Size(max = 4000) String organizationName,
    @NotBlank @Email @Size(max = 4000) String email,
    @NotBlank @Size(max = 4000) String mission,
    @NotNull Set<@NotBlank @Size(max = 100) String> tags) {}
