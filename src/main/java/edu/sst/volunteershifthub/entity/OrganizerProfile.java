package edu.sst.volunteershifthub.entity;

import jakarta.persistence.*;
import java.util.*;

@Entity
public class OrganizerProfile {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, length = 4000)
  private String organizationName;

  @Column(nullable = false, unique = true, length = 4000)
  private String email;

  @Column(nullable = false, length = 4000)
  private String mission;

  @ElementCollection
  @Column(name = "tag", nullable = false)
  private Set<String> tags = new LinkedHashSet<>();

  public Long getId() {
    return id;
  }

  public void setId(Long value) {
    this.id = value;
  }

  public String getOrganizationName() {
    return organizationName;
  }

  public void setOrganizationName(String value) {
    this.organizationName = value;
  }

  public String getEmail() {
    return email;
  }

  public void setEmail(String value) {
    this.email = value;
  }

  public String getMission() {
    return mission;
  }

  public void setMission(String value) {
    this.mission = value;
  }

  public Set<String> getTags() {
    return tags;
  }

  public void setTags(Set<String> value) {
    this.tags = value;
  }
}
