package com.eventplatform.registration;
import org.springframework.data.domain.Pageable; import org.springframework.data.jpa.repository.JpaRepository; import org.springframework.data.jpa.repository.Query; import org.springframework.data.repository.query.Param; import java.util.List;
public interface RegistrationRepository extends JpaRepository<ParticipantRegistration,Long>{
 long countByEvent_IdAndStatus(Long eventId, RegistrationStatus status);
 long countByEvent_IdAndTicketCategoryNameAndStatus(Long eventId, String ticketCategoryName, RegistrationStatus status);
 java.util.List<ParticipantRegistration> findByEvent_IdOrderByRegisteredAtDesc(Long eventId);

 @Query("select count(r) from ParticipantRegistration r where r.event.organization.id = :organizationId and r.status = :status")
 long countByOrganizationAndStatus(@Param("organizationId") Long organizationId,@Param("status") RegistrationStatus status);
 @Query("select r from ParticipantRegistration r join fetch r.event e where e.organization.id = :organizationId order by r.registeredAt desc")
 List<ParticipantRegistration> findRecentByOrganization(@Param("organizationId") Long organizationId,Pageable pageable);
}
