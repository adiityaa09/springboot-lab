package edu.sst.volunteershifthub.service;

import edu.sst.volunteershifthub.dto.*;
import edu.sst.volunteershifthub.entity.*;
import edu.sst.volunteershifthub.repository.*;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class VolunteerShiftService {
  private final VolunteerShiftRepository repository;
  private final OrganizerProfileRepository owners;

  public VolunteerShiftService(
      VolunteerShiftRepository repository, OrganizerProfileRepository owners) {
    this.repository = repository;
    this.owners = owners;
  }

  private VolunteerShift require(Long id) {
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

  private OrganizerProfile owner(Long id) {
    if (id == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Owner is required");
    return owners
        .findById(id)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Owner not found"));
  }

  private VolunteerShiftResponse response(VolunteerShift v) {
    return new VolunteerShiftResponse(
        v.getId(),
        v.getTitle(),
        v.getDescription(),
        new LinkedHashSet<>(v.getTags()),
        v.getOwner().getId());
  }

  private VolunteerShiftResponse save(VolunteerShift v) {
    return response(repository.saveAndFlush(v));
  }

  public VolunteerShiftResponse create(VolunteerShiftCreateRequest request) {
    VolunteerShift v = new VolunteerShift();
    v.setTitle(text(request.title()));
    v.setDescription(text(request.description()));
    v.setTags(tags(request.tags()));
    v.setOwner(owner(request.ownerId()));
    return save(v);
  }

  public VolunteerShiftResponse replace(Long id, VolunteerShiftReplaceRequest request) {
    VolunteerShift v = require(id);
    v.setTitle(text(request.title()));
    v.setDescription(text(request.description()));
    v.setTags(tags(request.tags()));
    v.setOwner(owner(request.ownerId()));
    return save(v);
  }

  public VolunteerShiftResponse patch(Long id, VolunteerShiftPatchRequest request) {
    VolunteerShift v = require(id);
    if (request.title() != null) v.setTitle(text(request.title()));
    if (request.description() != null) v.setDescription(text(request.description()));
    if (request.tags() != null) v.setTags(tags(request.tags()));
    if (request.ownerId() != null) v.setOwner(owner(request.ownerId()));
    return save(v);
  }

  public List<VolunteerShiftResponse> findAll() {
    return repository.findAll().stream().map(this::response).toList();
  }

  public VolunteerShiftResponse findById(Long id) {
    return response(require(id));
  }

  public List<VolunteerShiftResponse> searchByTag(String tag) {
    return repository.findDistinctByTag(text(tag)).stream().map(this::response).toList();
  }

  public List<VolunteerShiftResponse> findByOwnerId(Long ownerId) {
    owner(ownerId);
    return repository.findByOwner_Id(ownerId).stream().map(this::response).toList();
  }
}
