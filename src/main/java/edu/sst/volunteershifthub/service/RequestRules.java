package edu.sst.volunteershifthub.service;

import edu.sst.volunteershifthub.exception.InvalidRequestException;
import jakarta.validation.Validator;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Component;

@Component
public class RequestRules {
  private final Validator validator;

  public RequestRules(Validator validator) {
    this.validator = validator;
  }

  public void validate(Object request) {
    if (request == null) throw new InvalidRequestException("Request is required");
    var errors = validator.validate(request);
    if (!errors.isEmpty()) throw new InvalidRequestException(errors.iterator().next().getMessage());
  }

  public void id(Long id) {
    if (id == null || id <= 0) throw new InvalidRequestException("ID must be positive");
  }

  public String tag(String tag) {
    if (tag == null || tag.trim().isBlank() || tag.trim().length() > 40)
      throw new InvalidRequestException("Tag must contain 1 to 40 characters");
    return tag.trim();
  }

  public Pageable paging(int page, int size) {
    if (page < 0 || size < 1 || size > 100)
      throw new InvalidRequestException("Page must be nonnegative and size must be 1 to 100");
    return PageRequest.of(page, size, Sort.by("id").ascending());
  }
}
