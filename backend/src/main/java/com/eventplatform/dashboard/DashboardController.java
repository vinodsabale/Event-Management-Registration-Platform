package com.eventplatform.dashboard;
import com.eventplatform.dashboard.dto.DashboardSummaryResponse; import org.springframework.security.core.Authentication; import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/v1/dashboard") public class DashboardController{
 private final DashboardService service; public DashboardController(DashboardService service){this.service=service;}
 @GetMapping("/summary") public DashboardSummaryResponse summary(Authentication authentication){return service.getSummary(authentication.getName());}
}
