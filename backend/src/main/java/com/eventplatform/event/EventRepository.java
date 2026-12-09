package com.eventplatform.event;
import org.springframework.data.domain.Pageable; 
import org.springframework.data.jpa.repository.JpaRepository; 
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query; 
import org.springframework.data.repository.query.Param; 
import jakarta.persistence.LockModeType; 
import java.time.LocalDateTime; 
import java.util.List;
public interface EventRepository extends JpaRepository<Event,Long>{
 long countByOrganization_Id(Long organizationId);
 java.util.Optional<Event> findByPublicSlug(String publicSlug);
 @Lock(LockModeType.PESSIMISTIC_WRITE)
 @Query("select e from Event e where e.publicSlug = :slug")
 java.util.Optional<Event> findByPublicSlugForUpdate(@Param("slug") String slug);
 java.util.List<Event> findByOrganization_IdOrderByCreatedAtDesc(Long organizationId);

 long countByOrganization_IdAndStatus(Long organizationId,EventStatus status);
 List<Event> findByOrganization_IdAndStartsAtGreaterThanEqualOrderByStartsAtAsc(Long organizationId,LocalDateTime from,Pageable pageable);
 List<Event> findByOrganization_IdAndStartsAtBeforeOrderByStartsAtDesc(Long organizationId,LocalDateTime before,Pageable pageable);
}
