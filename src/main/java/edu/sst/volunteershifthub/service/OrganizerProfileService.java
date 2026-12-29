package edu.sst.volunteershifthub.service;

import edu.sst.volunteershifthub.dto.*;
import edu.sst.volunteershifthub.entity.*;
import edu.sst.volunteershifthub.exception.*;
import edu.sst.volunteershifthub.repository.*;
import java.util.*;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class OrganizerProfileService {
  private final OrganizerProfileRepository repository;
  private final RequestRules rules;

  public OrganizerProfileService(OrganizerProfileRepository repository, RequestRules rules) {
    this.repository = repository;
    this.rules = rules;
  }

  private OrganizerProfile require(Long id) {
    rules.id(id);
    return repository
        .findById(id)
        .orElseThrow(
            () -> new OrganizerProfileNotFoundException("OrganizerProfile not found: " + id));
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

  private OrganizerProfileResponse response(OrganizerProfile v) {
    return new OrganizerProfileResponse(
        v.getId(),
        v.getOrganizationName(),
        v.getEmail(),
        v.getMission(),
        new LinkedHashSet<>(v.getTags()));
  }

  private OrganizerProfileResponse save(OrganizerProfile v) {
    try {
      repository
          .findByEmailIgnoreCase(v.getEmail())
          .filter(other -> !Objects.equals(other.getId(), v.getId()))
          .ifPresent(
              other -> {
                throw new DuplicateOrganizerProfileEmailException("Contact email already exists");
              });
      return response(repository.saveAndFlush(v));
    } catch (DataIntegrityViolationException ex) {
      Throwable cause = ex;
      boolean duplicate = false;
      while (cause != null) {
        if (cause instanceof java.sql.SQLException sql && "23505".equals(sql.getSQLState()))
          duplicate = true;
        cause = cause.getCause();
      }
      if (!duplicate) throw ex;
      throw new DuplicateOrganizerProfileEmailException("Contact email already exists");
    }
  }

  public OrganizerProfileResponse create(OrganizerProfileCreateRequest request) {
    rules.validate(request);
    OrganizerProfile v = new OrganizerProfile();
    v.setOrganizationName(text(request.organizationName()));
    v.setEmail(text(request.email()).toLowerCase(Locale.ROOT));
    v.setMission(text(request.mission()));
    v.setTags(tags(request.tags()));
    return save(v);
  }

  public OrganizerProfileResponse replace(Long id, OrganizerProfileReplaceRequest request) {
    rules.validate(request);
    OrganizerProfile v = require(id);
    v.setOrganizationName(text(request.organizationName()));
    v.setEmail(text(request.email()).toLowerCase(Locale.ROOT));
    v.setMission(text(request.mission()));
    v.setTags(tags(request.tags()));
    return save(v);
  }

  public OrganizerProfileResponse patch(Long id, OrganizerProfilePatchRequest request) {
    rules.validate(request);
    OrganizerProfile v = require(id);
    if (request.organizationName() != null) v.setOrganizationName(text(request.organizationName()));
    if (request.email() != null) v.setEmail(text(request.email()).toLowerCase(Locale.ROOT));
    if (request.mission() != null) v.setMission(text(request.mission()));
    if (request.tags() != null) v.setTags(tags(request.tags()));
    return save(v);
  }

  private OrganizerProfilePageResponse page(Page<OrganizerProfile> result) {
    return new OrganizerProfilePageResponse(
        result.getContent().stream().map(this::response).toList(),
        result.getNumber(),
        result.getSize(),
        result.getTotalElements(),
        result.getTotalPages(),
        result.getTotalElements() == 0 || result.isFirst(),
        result.getTotalElements() == 0 || result.isLast());
  }

  public OrganizerProfilePageResponse findAll(int page, int size) {
    return page(repository.findAll(rules.paging(page, size)));
  }

  public OrganizerProfileResponse findById(Long id) {
    return response(require(id));
  }

  public OrganizerProfilePageResponse searchByTag(String tag, int page, int size) {
    return page(repository.findDistinctByTag(rules.tag(tag), rules.paging(page, size)));
  }
}
