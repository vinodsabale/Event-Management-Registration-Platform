package com.eventplatform.dashboard;

import com.eventplatform.dashboard.dto.DashboardSummaryResponse;
import com.eventplatform.event.EventRepository;
import com.eventplatform.event.EventStatus;
import com.eventplatform.organization.Organization;
import com.eventplatform.organization.OrganizationRepository;
import com.eventplatform.registration.RegistrationRepository;
import com.eventplatform.registration.RegistrationStatus;

import org.springframework.data.domain.PageRequest;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Locale;

@Service
public class DashboardService {

    private final OrganizationRepository organizations;
    private final EventRepository events;
    private final RegistrationRepository registrations;

    public DashboardService(
            OrganizationRepository o,
            EventRepository e,
            RegistrationRepository r
    ) {
        organizations = o;
        events = e;
        registrations = r;
    }

    @Transactional(readOnly = true)
    public DashboardSummaryResponse getSummary(
            String email
    ) {

        Organization org = organizations
                .findByEmailIgnoreCase(
                        email.trim()
                                .toLowerCase(Locale.ROOT)
                )
                .orElseThrow(() ->
                        new BadCredentialsException(
                                "Organization not found"
                        ));

        Long orgId = org.getId();
        LocalDateTime now = LocalDateTime.now();

        var upcoming = events
                .findByOrganization_IdAndStartsAtGreaterThanEqualOrderByStartsAtAsc(
                        orgId,
                        now,
                        PageRequest.of(0, 5)
                )
                .stream()
                .map(e -> new DashboardSummaryResponse.EventItem(
                        e.getId(),
                        e.getName(),
                        e.getCategory(),
                        e.getStartsAt(),
                        e.getEndsAt(),
                        e.getVenue(),
                        e.getStatus().name()
                ))
                .toList();

        var past = events
                .findByOrganization_IdAndStartsAtBeforeOrderByStartsAtDesc(
                        orgId,
                        now,
                        PageRequest.of(0, 5)
                )
                .stream()
                .map(e -> new DashboardSummaryResponse.EventItem(
                        e.getId(),
                        e.getName(),
                        e.getCategory(),
                        e.getStartsAt(),
                        e.getEndsAt(),
                        e.getVenue(),
                        e.getStatus().name()
                ))
                .toList();

        var recent = registrations
                .findRecentByOrganization(
                        orgId,
                        PageRequest.of(0, 8)
                )
                .stream()
                .map(r -> new DashboardSummaryResponse.RecentRegistrationItem(
                        r.getId(),
                        r.getRegistrationCode(),
                        r.getParticipantName(),
                        r.getParticipantEmail(),
                        r.getTicketCategoryName(),
                        r.getEvent().getName(),
                        r.getRegisteredAt(),
                        r.getStatus().name()
                ))
                .toList();

        return new DashboardSummaryResponse(
                events.countByOrganization_Id(orgId),
                events.countByOrganization_IdAndStatus(
                        orgId,
                        EventStatus.PUBLISHED
                ),
                registrations.countByOrganizationAndStatus(
                        orgId,
                        RegistrationStatus.CONFIRMED
                ),
                upcoming,
                past,
                recent
        );
    }
}