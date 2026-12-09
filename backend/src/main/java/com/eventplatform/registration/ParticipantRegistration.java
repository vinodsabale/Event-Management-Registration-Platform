package com.eventplatform.registration;
import com.eventplatform.event.Event;
import jakarta.persistence.*;
import java.time.Instant;
@Entity @Table(name="registrations",indexes={@Index(name="idx_registration_event_date",columnList="event_id, registered_at"),@Index(name="idx_registration_email",columnList="participant_email")},uniqueConstraints=@UniqueConstraint(name="uk_registration_code",columnNames="registration_code"))
public class ParticipantRegistration {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="event_id",nullable=false) private Event event;
 @Column(name="registration_code",nullable=false,length=40) private String registrationCode;
 @Column(name="participant_name",nullable=false,length=160) private String participantName;
 @Column(name="participant_email",nullable=false,length=190) private String participantEmail;
 @Column(name="participant_phone",length=30) private String participantPhone;
 @Column(name="ticket_category_name",length=100) private String ticketCategoryName;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=20) private RegistrationStatus status=RegistrationStatus.CONFIRMED;
 @Lob @Column(name="participant_data_json",columnDefinition="LONGTEXT") private String participantDataJson;
 @Column(name="registered_at",nullable=false,updatable=false) private Instant registeredAt;
 @PrePersist void onCreate(){if(registeredAt==null)registeredAt=Instant.now();}
 public Long getId(){return id;} public Event getEvent(){return event;} public void setEvent(Event v){event=v;} public String getRegistrationCode(){return registrationCode;} public void setRegistrationCode(String v){registrationCode=v;}
 public String getParticipantName(){return participantName;} public void setParticipantName(String v){participantName=v;} public String getParticipantEmail(){return participantEmail;} public void setParticipantEmail(String v){participantEmail=v;}
 public String getParticipantPhone(){return participantPhone;} public void setParticipantPhone(String v){participantPhone=v;} public String getTicketCategoryName(){return ticketCategoryName;} public void setTicketCategoryName(String v){ticketCategoryName=v;}
 public RegistrationStatus getStatus(){return status;} public void setStatus(RegistrationStatus v){status=v;} public String getParticipantDataJson(){return participantDataJson;} public void setParticipantDataJson(String v){participantDataJson=v;} public Instant getRegisteredAt(){return registeredAt;}
}
