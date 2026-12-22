package edu.sst.volunteershifthub.dto;

import jakarta.validation.constraints.*;
import java.util.Set;

public record OrganizerProfilePatchRequest(
    @Size(max = 4000) String organizationName,
    @Email @Size(max = 4000) String email,
    @Size(max = 4000) String mission,
    Set<@NotBlank @Size(max = 100) String> tags) {}
