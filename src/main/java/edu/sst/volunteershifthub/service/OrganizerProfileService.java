package edu.sst.volunteershifthub.service;

import edu.sst.volunteershifthub.dto.*;
import edu.sst.volunteershifthub.entity.*;
import edu.sst.volunteershifthub.repository.*;
import java.util.*;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class OrganizerProfileService {
  private final OrganizerProfileRepository repository;

  public OrganizerProfileService(OrganizerProfileRepository repository) {
    this.repository = repository;
  }

  private OrganizerProfile require(Long id) {
    return repository
        .findById(id)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Record not found"));
  }

  private String text(String value) {
    if (value == null || value.isBlank())
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Text must not be blank");
    return value.trim();
  }

  private Set<String> tags(Set<String> values) {
    if (values == null)
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tags are required");
    Set<String> result = new LinkedHashSet<>();
    for (String value : values) result.add(text(value).toLowerCase(Locale.ROOT));
    return result;
  }

  private OrganizerProfileResponse response(OrganizerProfile v) {
    return new OrganizerProfileResponse(
        v.getId(),
        v.getOrganizationName(),
        v.getEmail(),
        v.getMission(),
        new LinkedHashSet<>(v.getTags()));
  }

  private OrganizerProfileResponse save(OrganizerProfile v) {
    repository
        .findByEmailIgnoreCase(v.getEmail())
        .filter(other -> !Objects.equals(other.getId(), v.getId()))
        .ifPresent(
            other -> {
              throw new ResponseStatusException(
                  HttpStatus.CONFLICT, "Contact email already exists");
            });
    try {
      return response(repository.saveAndFlush(v));
    } catch (DataIntegrityViolationException ex) {
      throw new ResponseStatusException(HttpStatus.CONFLICT, "Contact email already exists");
    }
  }

  public OrganizerProfileResponse create(OrganizerProfileCreateRequest request) {
    OrganizerProfile v = new OrganizerProfile();
    v.setOrganizationName(text(request.organizationName()));
    v.setEmail(text(request.email()).toLowerCase(Locale.ROOT));
    v.setMission(text(request.mission()));
    v.setTags(tags(request.tags()));
    return save(v);
  }

  public OrganizerProfileResponse replace(Long id, OrganizerProfileReplaceRequest request) {
    OrganizerProfile v = require(id);
    v.setOrganizationName(text(request.organizationName()));
    v.setEmail(text(request.email()).toLowerCase(Locale.ROOT));
    v.setMission(text(request.mission()));
    v.setTags(tags(request.tags()));
    return save(v);
  }

  public OrganizerProfileResponse patch(Long id, OrganizerProfilePatchRequest request) {
    OrganizerProfile v = require(id);
    if (request.organizationName() != null) v.setOrganizationName(text(request.organizationName()));
    if (request.email() != null) v.setEmail(text(request.email()).toLowerCase(Locale.ROOT));
    if (request.mission() != null) v.setMission(text(request.mission()));
    if (request.tags() != null) v.setTags(tags(request.tags()));
    return save(v);
  }

  public List<OrganizerProfileResponse> findAll() {
    return repository.findAll().stream().map(this::response).toList();
  }

  public OrganizerProfileResponse findById(Long id) {
    return response(require(id));
  }

  public List<OrganizerProfileResponse> searchByTag(String tag) {
    return repository.findDistinctByTag(text(tag)).stream().map(this::response).toList();
  }
}
