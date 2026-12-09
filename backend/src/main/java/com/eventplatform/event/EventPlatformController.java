package com.eventplatform.event;

import com.eventplatform.organization.Organization;
import com.eventplatform.organization.OrganizationRepository;
import com.eventplatform.organization.OrganizationRole;
import com.eventplatform.registration.*;
import com.eventplatform.security.EmailService;
import com.eventplatform.storage.LogoStorageService;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;
@RestController
@RequestMapping("/api/v1")
public class EventPlatformController {
    private final EventRepository events;
    private final OrganizationRepository organizations;
    private final RegistrationRepository registrations;
    private final ObjectMapper mapper;
    private final EmailService email;
    private final LogoStorageService storage;

    public EventPlatformController(EventRepository events, OrganizationRepository organizations,
            RegistrationRepository registrations, ObjectMapper mapper, EmailService email, LogoStorageService storage) {
        this.events = events; this.organizations = organizations;
        this.registrations = registrations; this.mapper = mapper; this.email = email; this.storage = storage;
    }

    private Organization owner(Authentication auth) {
        return organizations.findByEmailIgnoreCase(auth.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
    }
    private Event owned(Long id, Organization org) {
        Event e = events.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (!e.getOrganization().getId().equals(org.getId())) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        return e;
    }
    private String json(Object o) {
    	try { return mapper.writeValueAsString(o);
    	} catch(Exception ex) {
    		throw new IllegalArgumentException("Invalid JSON data");
    		} 
    	}
    private Map<String,Object> read(String json) { 
    	try {
    		return mapper.readValue(json, new TypeReference<>(){}); 
    		} catch(Exception ex) { 
    			return new LinkedHashMap<>(); 
    			} 
    	}
    private List<Map<String,Object>> readList(String json) { 
    	try { 
    		return mapper.readValue(json, new TypeReference<>(){}); 
    		} catch(Exception ex) {
    			return new ArrayList<>();
    			}
    	}
    private String slug(String name) { 
    	String base=name.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+","-").replaceAll("^-|-$",""); 
    	return base+"-"+UUID.randomUUID().toString().substring(0,8);
    	
    }

    // Module 3: create, edit and delete organization-owned events.
    @PostMapping("/events") @Transactional
    public Map<String,Object> createEvent(Authentication auth, @RequestBody Map<String,Object> body) {
        Organization org=owner(auth);
        Event e=new Event();
        e.setOrganization(org);
        applyEvent(e,body);
        e.setPublicSlug(slug(e.getName()));
        return eventView(events.save(e));
    }
    @PutMapping("/events/{id}") @Transactional
    public Map<String,Object> updateEvent(Authentication auth,@PathVariable Long id,@RequestBody Map<String,Object> body) {
        Event e=owned(id,owner(auth)); 
        applyEvent(e,body);
        return eventView(events.save(e));
    }
    @DeleteMapping("/events/{id}") @Transactional
    public Map<String,String> deleteEvent(Authentication auth,@PathVariable Long id) {
    	Event e=owned(id,owner(auth));
    	if(registrations.countByEvent_IdAndStatus(id,RegistrationStatus.CONFIRMED)>0) 
    		throw new ResponseStatusException(HttpStatus.CONFLICT,"Events with registrations cannot be deleted; cancel or close them instead.");
    	events.delete(e); 
    	return Map.of("message","Event deleted");
    	}
    @GetMapping("/events") public List<Map<String,Object>> myEvents(Authentication auth) { 
    	return events.findByOrganization_IdOrderByCreatedAtDesc(owner(auth).getId()).stream().map(this::eventView).toList();
    	
    }

    private void applyEvent(Event e,Map<String,Object> b) {
        e.setName(str(b,"name",e.getName())); 
        e.setDescription(str(b,"description",e.getDescription()));
        e.setCategory(str(b,"category",e.getCategory()));
        e.setVenue(str(b,"venue",e.getVenue()));
        e.setEventMode(str(b,"eventMode",e.getEventMode()));
        e.setOrganizerName(str(b,"organizerName",e.getOrganizerName()));
        e.setOrganizerEmail(str(b,"organizerEmail",e.getOrganizerEmail()));
        e.setContactPhone(str(b,"contactPhone",e.getContactPhone()));
        e.setBannerUrl(str(b,"bannerUrl",e.getBannerUrl())); 
        e.setEventLogoUrl(str(b,"eventLogoUrl",e.getEventLogoUrl()));
        if(b.get("startsAt")!=null)
        	e.setStartsAt(LocalDateTime.parse(b.get("startsAt").toString()));
        if(b.get("endsAt")!=null)
        	e.setEndsAt(LocalDateTime.parse(b.get("endsAt").toString()));
        if(e.getStartsAt()==null||e.getEndsAt()==null||!e.getEndsAt().isAfter(e.getStartsAt())) 
        	throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Valid start and end date/time are required");
        if(b.containsKey("maxCapacity"))
        	e.setMaxCapacity(b.get("maxCapacity")==null?null:Integer.valueOf(b.get("maxCapacity").toString()));
        if(b.containsKey("registrationStart"))
        	e.setRegistrationStart(b.get("registrationStart")==null||b.get("registrationStart").toString().isBlank()?null:LocalDateTime.parse(b.get("registrationStart").toString()));
        if(b.containsKey("registrationEnd"))
        	e.setRegistrationEnd(b.get("registrationEnd")==null||b.get("registrationEnd").toString().isBlank()?null:LocalDateTime.parse(b.get("registrationEnd").toString()));
    }
    private String str(Map<String,Object>b,String k,String d){Object v=b.get(k);
    return v==null?d:v.toString();
    }
    private Map<String,Object> eventView(Event e)
    {
    	Map<String,Object> m=new LinkedHashMap<>(); 
    	m.put("id",e.getId());
    	m.put("name",e.getName());
    	m.put("description",e.getDescription());
    	m.put("category",e.getCategory());
    	m.put("startsAt",e.getStartsAt());m.put("endsAt",e.getEndsAt());
    	m.put("venue",e.getVenue());
    	m.put("eventMode",e.getEventMode());m.put("status",e.getStatus());
    	m.put("slug",e.getPublicSlug());
    	m.put("publicUrl","/event/"+e.getPublicSlug());
    	m.put("bannerUrl",e.getBannerUrl());
    	m.put("eventLogoUrl",e.getEventLogoUrl());
    	m.put("maxCapacity",e.getMaxCapacity());
    	m.put("landingPage",read(e.getLandingConfig()));
    	m.put("formFields",readList(e.getFormConfig()));
    	m.put("ticketCategories",readList(e.getTicketConfig()));
    	m.put("registrationStart",e.getRegistrationStart());
    	m.put("registrationEnd",e.getRegistrationEnd());
    	return m;
    	
    }

    @PostMapping(value="/events/{id}/media", consumes="multipart/form-data") 
    @Transactional
    public Map<String,Object> uploadEventMedia(Authentication auth,@PathVariable Long id,@RequestPart("file") MultipartFile file,@RequestParam(defaultValue="banner") String kind) throws IOException {
        Event e=owned(id,owner(auth)); 
        String url=storage.store(file);
        if("logo".equalsIgnoreCase(kind))
        	e.setEventLogoUrl(url);
        else e.setBannerUrl(url);events.save(e);
        return Map.of("url",url,"kind",kind);
    }

    // Module 4: configurable landing page sections, order and appearance.
    @PutMapping("/events/{id}/landing-page")
    @Transactional
    public Map<String,Object> saveLanding(Authentication auth,@PathVariable Long id,@RequestBody Map<String,Object> config) { 
    	Event e=owned(id,owner(auth)); 
    	e.setLandingConfig(json(config));
    	events.save(e);
    	return Map.of("landingPage",config);
    }
    // Module 5: dynamic participant form fields and validation metadata.
    @PutMapping("/events/{id}/registration-form") 
    @Transactional
    public Map<String,Object> saveForm(Authentication auth,@PathVariable Long id,@RequestBody List<Map<String,Object>> fields) { 
    	Event e=owned(id,owner(auth));
    	e.setFormConfig(json(fields));
    	events.save(e); 
    	return Map.of("fields",fields);
    	}
    // Module 6: free ticket types and capacity.
    @PutMapping("/events/{id}/tickets") @Transactional
    public Map<String,Object> saveTickets(Authentication auth,@PathVariable Long id,@RequestBody List<Map<String,Object>> tickets) 
    {
    	Event e=owned(id,owner(auth)); 
    	e.setTicketConfig(json(tickets));
    	events.save(e); 
    	return Map.of("ticketCategories",tickets); 
    	
    }

    // Module 7: public publishing controls.
    @PostMapping("/events/{id}/publish") 
    @Transactional
    public Map<String,Object> publish(Authentication auth,@PathVariable Long id) { 
    	Event e=owned(id,owner(auth));
    	e.setStatus(EventStatus.PUBLISHED);
    	events.save(e);
    	return eventView(e); 
    	
    }
    @PostMapping("/events/{id}/unpublish")
    @Transactional
    public Map<String,Object> unpublish(Authentication auth,@PathVariable Long id) { 
    	Event e=owned(id,owner(auth));
    	e.setStatus(EventStatus.DRAFT); 
    	events.save(e); 
    	return eventView(e); 
    	
    }
    @PostMapping("/events/{id}/close")
    @Transactional
    public Map<String,Object> close(Authentication auth,@PathVariable Long id) { 
    	Event e=owned(id,owner(auth));
    	e.setStatus(EventStatus.CLOSED);
    	events.save(e);
    	return eventView(e);
    	}
    @PostMapping("/events/{id}/cancel")
    @Transactional
    public Map<String,Object> cancel(Authentication auth,@PathVariable Long id) {
    	Event e=owned(id,owner(auth)); 
    	e.setStatus(EventStatus.CANCELLED);
    	events.save(e); 
    	return eventView(e);
    	
    
    }
    @GetMapping("/public/events/{slug}")
    public Map<String,Object> publicEvent(@PathVariable String slug) { 
    	Event e=events.findByPublicSlug(slug).filter(x->x.getStatus()==EventStatus.PUBLISHED).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND)); 
    	Map<String,Object> v=eventView(e);
    	v.put("remainingSeats",e.getMaxCapacity()==null?null:remaining(e));
    	return v; 
    	
    }

    // Module 8: public registration with required-field, email and capacity checks.
    @PostMapping("/public/events/{slug}/registrations")
    @Transactional
    public Map<String,Object> register(@PathVariable String slug,@RequestBody Map<String,Object> request) {
        Event e=events.findByPublicSlugForUpdate(slug).filter(x->x.getStatus()==EventStatus.PUBLISHED).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));
        LocalDateTime now=LocalDateTime.now();
        if(e.getRegistrationStart()!=null&&now.isBefore(e.getRegistrationStart()))
        	throw new ResponseStatusException(HttpStatus.CONFLICT,"Registration has not started");
        if(e.getRegistrationEnd()!=null&&!now.isBefore(e.getRegistrationEnd()))
        	throw new ResponseStatusException(HttpStatus.CONFLICT,"Registration is closed");
        if(remaining(e)<=0)
        	throw new ResponseStatusException(HttpStatus.CONFLICT,"Event capacity is full");
        Map<String,Object> answers=(Map<String,Object>)
        		request.getOrDefault("answers",request);
        for(Map<String,Object> f:readList(e.getFormConfig())) {
        	String key=Objects.toString(f.get("key"),""); 
        	Object val=answers.get(key); 
        	if(Boolean.TRUE.equals(f.get("required"))&&(val==null||val.toString().isBlank()||(val instanceof List<?> l&&l.isEmpty())))
        		throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Required field: "+f.get("label")); 
        	if("email".equals(f.get("type"))&&val!=null&&!val.toString().matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$"))
        		throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid email address"); 
        	if("phone".equals(f.get("type"))&&val!=null&&!val.toString().matches("^[+0-9() .-]{7,20}$"))
        		throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid phone number"); }
        String participantName=Objects.toString(answers.getOrDefault("fullName",answers.getOrDefault("name",""))).trim();
        String participantEmail=Objects.toString(answers.getOrDefault("email","" )).trim();
        if(participantName.isBlank())
        	throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Participant name is required");
        if(participantEmail.isBlank() || !participantEmail.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$"))
        	throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"A valid participant email is required");
        String ticket=Objects.toString(request.get("ticketCategory"),"General"); 
        List<Map<String,Object>> ts=readList(e.getTicketConfig());
        Map<String,Object> selected=ts.stream().filter(t->ticket.equals(t.get("name"))).findFirst().orElse(null);
        if(!ts.isEmpty()&&selected==null)
        	throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid ticket category");
        if(selected!=null&&selected.get("quantity")!=null){
        	long qty=Long.parseLong(selected.get("quantity").toString());
        	long sold=registrations.countByEvent_IdAndTicketCategoryNameAndStatus(e.getId(),ticket,RegistrationStatus.CONFIRMED);
        	if(sold>=qty)
        		throw new ResponseStatusException(HttpStatus.CONFLICT,"This ticket category is sold out");}
        ParticipantRegistration r=new ParticipantRegistration();
        r.setEvent(e);
        r.setRegistrationCode("EVT-"+UUID.randomUUID().toString().substring(0,12).toUpperCase(Locale.ROOT));
        r.setParticipantName(participantName);r.setParticipantEmail(participantEmail);
        r.setParticipantPhone(Objects.toString(answers.get("phone"),""));
        r.setTicketCategoryName(ticket);
        r.setParticipantDataJson(json(answers));
        registrations.save(r);
        if(!r.getParticipantEmail().isBlank())
        	try{
        		email.send(r.getParticipantEmail(),"Registration confirmed: "+e.getName(),"Your registration ID is "+r.getRegistrationCode()+". Event: "+e.getName());
        		}catch(Exception ignored){}
        return Map.of("registrationId",r.getRegistrationCode(),"eventName",e.getName(),"ticketCategory",ticket,"message","Registration confirmed");
    }
    private long remaining(Event e) 
    { 
    	long used=registrations.countByEvent_IdAndStatus(e.getId(),RegistrationStatus.CONFIRMED); 
    	long cap=e.getMaxCapacity()==null?Long.MAX_VALUE:e.getMaxCapacity(); 
    	return Math.max(0,cap-used); 
    	
    }

    // Module 9: event analytics, participant search/filter and CSV export.
    @GetMapping("/events/{id}/management")
    public Map<String,Object> management(Authentication auth,@PathVariable Long id) { 
    	Event e=owned(id,owner(auth)); 
    	List<ParticipantRegistration> rs=registrations.findByEvent_IdOrderByRegisteredAtDesc(id); 
    	Map<String,Long> byTicket=rs.stream().collect(Collectors.groupingBy(ParticipantRegistration::getTicketCategoryName,Collectors.counting())); 
    	return Map.of("event",eventView(e),"totalRegistrations",rs.size(),"remainingSeats",remaining(e),"registrationsByTicket",byTicket); 
    	
    }
    @GetMapping("/events/{id}/participants") 
    public List<Map<String,Object>> participants(Authentication auth,@PathVariable Long id,@RequestParam(required=false) 
    String search,@RequestParam(required=false)
    String ticket,@RequestParam(required=false) 
    String from,@RequestParam(required=false) String to) {
    	owned(id,owner(auth)); 
    	return registrations.findByEvent_IdOrderByRegisteredAtDesc(id).stream().filter(r->search==null||search.isBlank()||r.getParticipantName().toLowerCase().contains(search.toLowerCase())||r.getParticipantEmail().toLowerCase().contains(search.toLowerCase())||Objects.toString(r.getParticipantPhone(),"").contains(search)).filter(r->ticket==null||ticket.isBlank()||ticket.equals(r.getTicketCategoryName())).filter(r->from==null||r.getRegisteredAt().atZone(java.time.ZoneId.systemDefault()).toLocalDate().toString().compareTo(from)>=0).filter(r->to==null||r.getRegisteredAt().atZone(java.time.ZoneId.systemDefault()).toLocalDate().toString().compareTo(to)<=0).map(r->Map.<String,Object>of("registrationId",r.getRegistrationCode(),"name",r.getParticipantName(),"email",r.getParticipantEmail(),"phone",Objects.toString(r.getParticipantPhone(),""),"ticketCategory",Objects.toString(r.getTicketCategoryName(),""),"registeredAt",r.getRegisteredAt(),"answers",read(r.getParticipantDataJson()))).toList(); }
    @GetMapping(value="/events/{id}/participants.csv",produces="text/csv") 
    public String export(Authentication auth,@PathVariable Long id) {
    	owned(id,owner(auth)); 
    	StringBuilder b=new StringBuilder("Registration ID,Name,Email,Phone,Ticket,Registered At\n"); 
    	for(ParticipantRegistration r:registrations.findByEvent_IdOrderByRegisteredAtDesc(id))
    		b.append(csv(r.getRegistrationCode())).append(',').
    		append(csv(r.getParticipantName())).append(',').
    		append(csv(r.getParticipantEmail())).append(',')
    		.append(csv(r.getParticipantPhone())).append(',').
    		append(csv(r.getTicketCategoryName())).append(',').
    		append(csv(String.valueOf(r.getRegisteredAt())))
    		.append('\n'); return b.toString(); 
    	}
    private String csv(String s){
    	return "\""+Objects.toString(s,"").replace("\"","\"\"")+"\"";
    }

    // Module 10: platform admin endpoints (role checked on the server).
    private void requireAdmin(Authentication auth) { 
    	if(owner(auth).getRole()!=OrganizationRole.PLATFORM_ADMIN)
    		throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Platform admin only"); 
    }
    @GetMapping("/admin/summary")
    public Map<String,Object> adminSummary(Authentication auth){
    	requireAdmin(auth);
    	return Map.of("organizations",organizations.count(),"events",events.count(),"registrations",registrations.count());
    }
    @GetMapping("/admin/organizations")
    public List<Map<String,Object>> adminOrganizations(Authentication auth){
    	requireAdmin(auth);
    	return organizations.findAll().stream().map(o->Map.<String,Object>of("id",o.getId(),"name",o.getName(),"email",o.getEmail(),"active",o.isActive(),"role",o.getRole())).toList();
    	
    }
    @PatchMapping("/admin/organizations/{id}/active")
    @Transactional
    public Map<String,Object> setOrganizationActive(Authentication auth,@PathVariable Long id,@RequestBody Map<String,Boolean> body)
    {requireAdmin(auth);
    Organization o=organizations.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));
    o.setActive(Boolean.TRUE.equals(body.get("active")));
    organizations.save(o);
    return Map.of("id",id,"active",o.isActive());
    
    }
    @GetMapping("/admin/events") 
    public List<Map<String,Object>> adminEvents(Authentication auth){
    	requireAdmin(auth);
    	return events.findAll().stream().map(this::eventView).toList();
    	
    }
    @PostMapping("/admin/events/{id}/take-down") 
    @Transactional 
    public Map<String,Object> takeDown(Authentication auth,@PathVariable Long id){
    	requireAdmin(auth);
    	Event e=events.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));
    	e.setStatus(EventStatus.CANCELLED);
    	events.save(e);
    	return eventView(e);
    	
    }
}
