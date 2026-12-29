package edu.sst.volunteershifthub.dto;

import edu.sst.volunteershifthub.validation.TrimmedText;
import jakarta.validation.constraints.*;
import java.util.List;

public record OrganizerProfileReplaceRequest(
    @NotNull @TrimmedText(min = 2, max = 100) String organizationName,
    @NotNull @NotBlank @Email @Size(max = 254) String email,
    @NotNull @TrimmedText(min = 5, max = 1000) String mission,
    @NotNull @Size(max = 10) List<@NotNull @TrimmedText String> tags) {}
