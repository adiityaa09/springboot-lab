package edu.sst.volunteershifthub.repository;

import edu.sst.volunteershifthub.entity.*;
import java.util.Optional;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface OrganizerProfileRepository extends JpaRepository<OrganizerProfile, Long> {
  Optional<OrganizerProfile> findByEmailIgnoreCase(String email);

  @Query(
      value = "select distinct e from OrganizerProfile e join e.tags t where lower(t)=lower(:tag)",
      countQuery =
          "select count(distinct e.id) from OrganizerProfile e join e.tags t where"
              + " lower(t)=lower(:tag)")
  Page<OrganizerProfile> findDistinctByTag(@Param("tag") String tag, Pageable pageable);
}
