package com.eventplatform.dashboard.dto;
import java.time.Instant; import java.time.LocalDateTime; import java.util.List;
public record DashboardSummaryResponse(long totalEvents,long activeEvents,long totalRegistrations,List<EventItem> upcomingEvents,List<EventItem> pastEvents,List<RecentRegistrationItem> recentRegistrations){
 public record EventItem(Long id,String name,String category,LocalDateTime startsAt,LocalDateTime endsAt,String venue,String status){}
 public record RecentRegistrationItem(Long id,String registrationCode,String participantName,String participantEmail,String ticketCategoryName,String eventName,Instant registeredAt,String status){}
}
