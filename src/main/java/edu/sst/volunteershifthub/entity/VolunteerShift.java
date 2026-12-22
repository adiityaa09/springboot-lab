package edu.sst.volunteershifthub.entity;

import jakarta.persistence.*;
import java.util.*;

@Entity
public class VolunteerShift {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, length = 4000)
  private String title;

  @Column(nullable = false, length = 4000)
  private String description;

  @ElementCollection
  @Column(name = "tag", nullable = false)
  private Set<String> tags = new LinkedHashSet<>();

  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  @JoinColumn(name = "owner_id", nullable = false)
  private OrganizerProfile owner;

  public Long getId() {
    return id;
  }

  public void setId(Long value) {
    this.id = value;
  }

  public String getTitle() {
    return title;
  }

  public void setTitle(String value) {
    this.title = value;
  }

  public String getDescription() {
    return description;
  }

  public void setDescription(String value) {
    this.description = value;
  }

  public Set<String> getTags() {
    return tags;
  }

  public void setTags(Set<String> value) {
    this.tags = value;
  }

  public OrganizerProfile getOwner() {
    return owner;
  }

  public void setOwner(OrganizerProfile value) {
    this.owner = value;
  }
}
