package com.eventplatform.dashboard;

import com.eventplatform.event.Event;
import com.eventplatform.event.EventRepository;
import com.eventplatform.event.EventStatus;
import com.eventplatform.organization.Organization;
import com.eventplatform.organization.OrganizationRepository;
import com.eventplatform.registration.ParticipantRegistration;
import com.eventplatform.registration.RegistrationRepository;
import com.eventplatform.registration.RegistrationStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.BadCredentialsException;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class DashboardServiceTest {
    private OrganizationRepository organizations;
    private EventRepository events;
    private RegistrationRepository registrations;
    private DashboardService service;

    @BeforeEach
    void setUp() {
        organizations = mock(OrganizationRepository.class);
        events = mock(EventRepository.class);
        registrations = mock(RegistrationRepository.class);
        service = new DashboardService(organizations, events, registrations);
    }

    @Test
    void returnsZeroMetricsAndEmptyListsForNewOrganization() {
        Organization organization = mock(Organization.class);
        when(organization.getId()).thenReturn(42L);
        when(organizations.findByEmailIgnoreCase("owner@example.com")).thenReturn(Optional.of(organization));
        when(events.countByOrganization_Id(42L)).thenReturn(0L);
        when(events.countByOrganization_IdAndStatus(42L, EventStatus.PUBLISHED)).thenReturn(0L);
        when(events.findByOrganization_IdAndStartsAtGreaterThanEqualOrderByStartsAtAsc(eq(42L), any(), any())).thenReturn(List.of());
        when(events.findByOrganization_IdAndStartsAtBeforeOrderByStartsAtDesc(eq(42L), any(), any())).thenReturn(List.of());
        when(registrations.countByOrganizationAndStatus(42L, RegistrationStatus.CONFIRMED)).thenReturn(0L);
        when(registrations.findRecentByOrganization(eq(42L), any())).thenReturn(List.of());

        var result = service.getSummary("OWNER@example.com");

        assertEquals(0, result.totalEvents());
        assertEquals(0, result.activeEvents());
        assertEquals(0, result.totalRegistrations());
        assertTrue(result.upcomingEvents().isEmpty());
        assertTrue(result.pastEvents().isEmpty());
        assertTrue(result.recentRegistrations().isEmpty());
        verify(events).countByOrganization_Id(42L);
    }

    @Test
    void calculatesMetricsAndMapsUpcomingPastAndRecentRegistrationData() {
        Organization organization = mock(Organization.class);
        when(organization.getId()).thenReturn(7L);
        when(organizations.findByEmailIgnoreCase("owner@example.com")).thenReturn(Optional.of(organization));
        when(events.countByOrganization_Id(7L)).thenReturn(4L);
        when(events.countByOrganization_IdAndStatus(7L, EventStatus.PUBLISHED)).thenReturn(2L);
        when(registrations.countByOrganizationAndStatus(7L, RegistrationStatus.CONFIRMED)).thenReturn(31L);

        Event upcoming = event(100L, "Tech Meetup", EventStatus.PUBLISHED);
        Event past = event(99L, "Java Workshop", EventStatus.CLOSED);
        when(events.findByOrganization_IdAndStartsAtGreaterThanEqualOrderByStartsAtAsc(eq(7L), any(), any())).thenReturn(List.of(upcoming));
        when(events.findByOrganization_IdAndStartsAtBeforeOrderByStartsAtDesc(eq(7L), any(), any())).thenReturn(List.of(past));

        ParticipantRegistration registration = mock(ParticipantRegistration.class);
        when(registration.getId()).thenReturn(501L);
        when(registration.getRegistrationCode()).thenReturn("EVT-ABC123");
        when(registration.getParticipantName()).thenReturn("Aarav Patil");
        when(registration.getParticipantEmail()).thenReturn("aarav@example.com");
        when(registration.getTicketCategoryName()).thenReturn("General");
        when(registration.getEvent()).thenReturn(upcoming);
        when(registration.getRegisteredAt()).thenReturn(Instant.parse("2026-12-01T10:00:00Z"));
        when(registration.getStatus()).thenReturn(RegistrationStatus.CONFIRMED);
        when(registrations.findRecentByOrganization(eq(7L), any())).thenReturn(List.of(registration));

        var result = service.getSummary(" owner@example.com ");

        assertEquals(4, result.totalEvents());
        assertEquals(2, result.activeEvents());
        assertEquals(31, result.totalRegistrations());
        assertEquals("Tech Meetup", result.upcomingEvents().get(0).name());
        assertEquals("Java Workshop", result.pastEvents().get(0).name());
        assertEquals("Aarav Patil", result.recentRegistrations().get(0).participantName());
        assertEquals("Tech Meetup", result.recentRegistrations().get(0).eventName());
    }

    @Test
    void rejectsUnknownOrganizationInsteadOfReturningAnotherOrganizationsDashboard() {
        when(organizations.findByEmailIgnoreCase("unknown@example.com")).thenReturn(Optional.empty());
        assertThrows(BadCredentialsException.class, () -> service.getSummary("unknown@example.com"));
        verifyNoInteractions(events, registrations);
    }

    private Event event(Long id, String name, EventStatus status) {
        Event event = new Event();
        event.setName(name);
        event.setStatus(status);
        event.setStartsAt(LocalDateTime.now());
        event.setEndsAt(LocalDateTime.now().plusHours(1));
        Organization org = mock(Organization.class);
        when(org.getId()).thenReturn(7L);
        event.setOrganization(org);
        try {
            var field = Event.class.getDeclaredField("id");
            field.setAccessible(true);
            field.set(event, id);
        } catch (ReflectiveOperationException ex) {
            throw new IllegalStateException(ex);
        }
        return event;
    }
}
