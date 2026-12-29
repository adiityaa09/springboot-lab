package edu.sst.volunteershifthub.service;

import edu.sst.volunteershifthub.dto.*;
import edu.sst.volunteershifthub.entity.*;
import edu.sst.volunteershifthub.exception.*;
import edu.sst.volunteershifthub.repository.*;
import java.util.*;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class VolunteerShiftService {
  private final VolunteerShiftRepository repository;
  private final RequestRules rules;
  private final OrganizerProfileRepository owners;

  public VolunteerShiftService(
      VolunteerShiftRepository repository, OrganizerProfileRepository owners, RequestRules rules) {
    this.repository = repository;
    this.rules = rules;
    this.owners = owners;
  }

  private VolunteerShift require(Long id) {
    rules.id(id);
    return repository
        .findById(id)
        .orElseThrow(() -> new VolunteerShiftNotFoundException("VolunteerShift not found: " + id));
  }

  private String text(String value) {
    if (value == null || value.isBlank())
      throw new InvalidRequestException("Text must not be blank");
    return value.trim();
  }

  private Set<String> tags(List<String> values) {
    if (values == null) throw new InvalidRequestException("Tags are required");
    Set<String> result = new LinkedHashSet<>();
    for (String value : values) result.add(text(value).toLowerCase(Locale.ROOT));
    return result;
  }

  private OrganizerProfile owner(Long id) {
    rules.id(id);
    return owners
        .findById(id)
        .orElseThrow(() -> new OrganizerProfileNotFoundException("Owner not found: " + id));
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
    rules.validate(request);
    VolunteerShift v = new VolunteerShift();
    v.setTitle(text(request.title()));
    v.setDescription(text(request.description()));
    v.setTags(tags(request.tags()));
    v.setOwner(owner(request.ownerId()));
    return save(v);
  }

  public VolunteerShiftResponse replace(Long id, VolunteerShiftReplaceRequest request) {
    rules.validate(request);
    VolunteerShift v = require(id);
    v.setTitle(text(request.title()));
    v.setDescription(text(request.description()));
    v.setTags(tags(request.tags()));
    v.setOwner(owner(request.ownerId()));
    return save(v);
  }

  public VolunteerShiftResponse patch(Long id, VolunteerShiftPatchRequest request) {
    rules.validate(request);
    VolunteerShift v = require(id);
    if (request.title() != null) v.setTitle(text(request.title()));
    if (request.description() != null) v.setDescription(text(request.description()));
    if (request.tags() != null) v.setTags(tags(request.tags()));
    if (request.ownerId() != null) v.setOwner(owner(request.ownerId()));
    return save(v);
  }

  private VolunteerShiftPageResponse page(Page<VolunteerShift> result) {
    return new VolunteerShiftPageResponse(
        result.getContent().stream().map(this::response).toList(),
        result.getNumber(),
        result.getSize(),
        result.getTotalElements(),
        result.getTotalPages(),
        result.getTotalElements() == 0 || result.isFirst(),
        result.getTotalElements() == 0 || result.isLast());
  }

  public VolunteerShiftPageResponse findAll(int page, int size) {
    return page(repository.findAll(rules.paging(page, size)));
  }

  public VolunteerShiftResponse findById(Long id) {
    return response(require(id));
  }

  public VolunteerShiftPageResponse searchByTag(String tag, int page, int size) {
    return page(repository.findDistinctByTag(rules.tag(tag), rules.paging(page, size)));
  }

  public VolunteerShiftPageResponse findByOwnerId(Long ownerId, int page, int size) {
    var pageable = rules.paging(page, size);
    owner(ownerId);
    return page(repository.findByOwner_Id(ownerId, pageable));
  }
}
