package com.eventplatform.event;

import com.eventplatform.organization.Organization;
import jakarta.persistence.*;

import java.time.Instant;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "events",
        indexes = {
                @Index(
                        name = "idx_event_org_start",
                        columnList = "organization_id, starts_at"
                ),
                @Index(
                        name = "idx_event_org_status",
                        columnList = "organization_id, status"
                )
        }
)
public class Event {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(
            fetch = FetchType.LAZY,
            optional = false
    )
    @JoinColumn(
            name = "organization_id",
            nullable = false
    )
    private Organization organization;

    @Column(
            nullable = false,
            length = 180
    )
    private String name;

    @Column(length = 4000)
    private String description;

    @Column(length = 80)
    private String category;

    @Column(
            name = "starts_at",
            nullable = false
    )
    private LocalDateTime startsAt;

    @Column(
            name = "ends_at",
            nullable = false
    )
    private LocalDateTime endsAt;

    @Column(length = 500)
    private String venue;

    @Column(
            name = "public_slug",
            unique = true,
            length = 190
    )
    private String publicSlug;

    @Column(
            name = "organizer_name",
            length = 160
    )
    private String organizerName;

    @Column(
            name = "organizer_email",
            length = 190
    )
    private String organizerEmail;

    @Column(
            name = "contact_phone",
            length = 40
    )
    private String contactPhone;

    @Column(
            name = "banner_url",
            length = 500
    )
    private String bannerUrl;

    @Column(
            name = "event_logo_url",
            length = 500
    )
    private String eventLogoUrl;

    @Lob
    @Column(
            name = "landing_config",
            columnDefinition = "LONGTEXT"
    )
    private String landingConfig = "{}";

    @Lob
    @Column(
            name = "form_config",
            columnDefinition = "LONGTEXT"
    )
    private String formConfig = "[]";

    @Lob
    @Column(
            name = "ticket_config",
            columnDefinition = "LONGTEXT"
    )
    private String ticketConfig = "[]";

    @Column(name = "registration_start")
    private LocalDateTime registrationStart;

    @Column(name = "registration_end")
    private LocalDateTime registrationEnd;

    @Column(name = "max_capacity")
    private Integer maxCapacity;

    @Column(
            name = "event_mode",
            length = 20
    )
    private String eventMode;

    @Enumerated(EnumType.STRING)
    @Column(
            nullable = false,
            length = 20
    )
    private EventStatus status = EventStatus.DRAFT;

    @Column(
            name = "created_at",
            nullable = false,
            updatable = false
    )
    private Instant createdAt;

    @Column(
            name = "updated_at",
            nullable = false
    )
    private Instant updatedAt;

    @PrePersist
    void onCreate() {
        Instant n = Instant.now();
        createdAt = n;
        updatedAt = n;
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public Organization getOrganization() {
        return organization;
    }

    public void setOrganization(Organization v) {
        organization = v;
    }

    public String getName() {
        return name;
    }

    public void setName(String v) {
        name = v;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String v) {
        description = v;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String v) {
        category = v;
    }

    public LocalDateTime getStartsAt() {
        return startsAt;
    }

    public void setStartsAt(LocalDateTime v) {
        startsAt = v;
    }

    public LocalDateTime getEndsAt() {
        return endsAt;
    }

    public void setEndsAt(LocalDateTime v) {
        endsAt = v;
    }

    public String getVenue() {
        return venue;
    }

    public void setVenue(String v) {
        venue = v;
    }

    public String getEventMode() {
        return eventMode;
    }

    public void setEventMode(String v) {
        eventMode = v;
    }

    public EventStatus getStatus() {
        return status;
    }

    public void setStatus(EventStatus v) {
        status = v;
    }

    public String getPublicSlug() {
        return publicSlug;
    }

    public void setPublicSlug(String v) {
        publicSlug = v;
    }

    public String getOrganizerName() {
        return organizerName;
    }

    public void setOrganizerName(String v) {
        organizerName = v;
    }

    public String getOrganizerEmail() {
        return organizerEmail;
    }

    public void setOrganizerEmail(String v) {
        organizerEmail = v;
    }

    public String getContactPhone() {
        return contactPhone;
    }

    public void setContactPhone(String v) {
        contactPhone = v;
    }

    public String getBannerUrl() {
        return bannerUrl;
    }

    public void setBannerUrl(String v) {
        bannerUrl = v;
    }

    public String getEventLogoUrl() {
        return eventLogoUrl;
    }

    public void setEventLogoUrl(String v) {
        eventLogoUrl = v;
    }

    public String getLandingConfig() {
        return landingConfig;
    }

    public void setLandingConfig(String v) {
        landingConfig = v;
    }

    public String getFormConfig() {
        return formConfig;
    }

    public void setFormConfig(String v) {
        formConfig = v;
    }

    public String getTicketConfig() {
        return ticketConfig;
    }

    public void setTicketConfig(String v) {
        ticketConfig = v;
    }

    public LocalDateTime getRegistrationStart() {
        return registrationStart;
    }

    public void setRegistrationStart(LocalDateTime v) {
        registrationStart = v;
    }

    public LocalDateTime getRegistrationEnd() {
        return registrationEnd;
    }

    public void setRegistrationEnd(LocalDateTime v) {
        registrationEnd = v;
    }

    public Integer getMaxCapacity() {
        return maxCapacity;
    }

    public void setMaxCapacity(Integer v) {
        maxCapacity = v;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}