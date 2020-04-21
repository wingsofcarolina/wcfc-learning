package org.wcfc.learning.resources;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.security.GeneralSecurityException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TimeZone;
import java.util.jar.Attributes;
import java.util.jar.JarFile;
import java.util.jar.Manifest;
import javax.ws.rs.Consumes;
import javax.ws.rs.CookieParam;
import javax.ws.rs.DELETE;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Cookie;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.text.StringEscapeUtils;
import org.simplejavamail.api.email.Email;
import org.simplejavamail.api.mailer.Mailer;
import org.simplejavamail.api.mailer.config.TransportStrategy;
import org.simplejavamail.email.EmailBuilder;
import org.simplejavamail.mailer.MailerBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.wcfc.learning.LearningConfiguration;
import org.wcfc.learning.authentication.AuthUtils;
import org.wcfc.learning.authentication.AuthenticationException;
import org.wcfc.learning.calendar.GoogleCalendar;
import org.wcfc.learning.domain.Event;
import org.wcfc.learning.domain.User;
import org.wcfc.learning.responses.Response404;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;

/**
 * @author dwight
 *
 */
@Path("/event")	// Note that this is actually accessed as /api/event due to the setUrPattern() call in OralService
public class EventResource {
	private static final Logger LOG = LoggerFactory.getLogger(EventResource.class);
	private static LearningConfiguration config;
	private SimpleDateFormat dateFormatGmt;
	private DateTimeFormatter formatter;
	private GoogleCalendar calendar;
	
	@SuppressWarnings("static-access")
	public EventResource(LearningConfiguration config) throws IOException, GeneralSecurityException {
		this.config = config;
		
		// Get the startup date/time format in GMT
		dateFormatGmt = new SimpleDateFormat("yyyy-MMM-dd HH:mm:ss");
		dateFormatGmt.setTimeZone(TimeZone.getTimeZone("GMT"));
		formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
		
		// See if we can hook up to a calendar
		
		// Initialize the calendar object
		calendar = new GoogleCalendar(config);
		calendar.report();
		if (config.getCalendarSync()) {
			this.sync();
		}
	}
	
	@GET
	@Path("all")
	@Produces("application/json")
	public Response events() {
		List<Event> events = Event.getAllEvents();
		
		return Response.ok().entity(events).build();
	}

	@GET
	@Path("{id}")
	@Produces("application/json")
	public Response getEventById(@PathParam("id") Long id) {
		Event event = Event.getByEventId(id);
		if (event != null) {
			return Response.ok().entity(event).build();
		} else {
			return Response.status(404).build();
		}
	}

	@POST
	@Path("add")
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response addEvent(@CookieParam("wcfc.learning.token") Cookie cookie, Map<String, String> request
			) throws AuthenticationException  {
		Jws<Claims> claims = AuthUtils.instance().validateCookie(cookie);
		User user = User.getWithClaims(claims);
		
		String title = StringEscapeUtils.escapeHtml4(request.get("title"));
		String description = StringEscapeUtils.escapeHtml4(request.get("description")); 
		String eventDate = request.get("eventDate");
		String eventTime = request.get("eventTime"); 
		Float duration = Float.parseFloat(request.get("duration"));
		String join = request.get("join");
		String payment = request.get("payment");

		try {
			LocalDateTime dateTime = LocalDateTime.parse(eventDate + " " + eventTime, formatter);
	
			Event event = new Event(user, title, description, dateTime, duration, join, payment);
			event.save();

			// Add to the Google calendar
			if (config.getCalendarSync()) {
				if (calendar.addEvent(event) == true) {
					Slack.instance().sendMessage("Google calendar event for ID " + event.getEventId() + " successfully added");
				} else {
					Slack.instance().sendMessage("Google calendar event for ID " + event.getEventId() + " FAILED to add");
					return Response.status(403).entity(event).build();
				}
			}
			
			Slack.instance().sendMessage("Event ID " + event.getEventId() + " added by " + user.getEmail());
			return Response.ok().entity(event).build();
		} catch (DateTimeParseException ex) {
			return Response.status(402).build();
		}
	}
	
	@POST
	@Path("update/{id}")
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response updateEvent(@CookieParam("wcfc.learning.token") Cookie cookie,
			@PathParam("id") Long id,
			Map<String, String> request) throws AuthenticationException {
		Jws<Claims> claims = AuthUtils.instance().validateCookie(cookie);

		User user = User.getWithClaims(claims);
		Event event = Event.getByEventId(id);
		if (user.isAdmin() || user.getUserId().equals(event.getPresenter().getUserId())) {
			String title = StringEscapeUtils.escapeHtml4(request.get("title"));
			String description = StringEscapeUtils.escapeHtml4(request.get("description")); 
			String eventDate = request.get("eventDate");
			String eventTime = request.get("eventTime"); 
			Float duration = Float.parseFloat(request.get("duration"));
			String join = request.get("join");
			String payment = request.get("payment");
			LocalDateTime dateTime = LocalDateTime.parse(eventDate + " " + eventTime, formatter);
	
			event.setTitle(title);
			event.setDescription(description);
			event.setJoin(join);
			event.setPayment(payment);
			event.setEventDate(dateTime);
			event.setDuration(duration);
			event.save();

			Slack.instance().sendMessage("Event ID " + event.getEventId() + " updated by " + user.getEmail());
			
			// Update the event in the club Google calendar
			if (config.getCalendarSync()) {
				if (calendar.updateEvent(event) == true) {
					Slack.instance().sendMessage("Google calendar event for ID " + event.getEventId() + " successfully updated");
				} else {
					Slack.instance().sendMessage("Google calendar event for ID " + event.getEventId() + " FAILED to update");
					return Response.status(403).entity(event).build();
				}
			}
		} else {
			Slack.instance().sendMessage("Updating of event ID " + event.getEventId() + " by " + user.getEmail() + " DENIED, no permission!");
		}

		return Response.ok().entity(event).build();
	}
	
	@POST
	@Path("notes/{id}")
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response updateEventNotes(@CookieParam("wcfc.learning.token") Cookie cookie,
			@PathParam("id") Long id,
			Map<String, String> request) throws AuthenticationException {
		Jws<Claims> claims = AuthUtils.instance().validateCookie(cookie);

		User user = User.getWithClaims(claims);
		Event event = Event.getByEventId(id);
		if (user.isAdmin() || user.equals(event.getPresenter())) {
			String notes = StringEscapeUtils.escapeHtml4(request.get("notes"));
	
			event.setNotes(notes);
			event.save();
			
			Slack.instance().sendMessage("Event ID " + event.getEventId() + " notes updated by " + user.getEmail());
		} else {
			Slack.instance().sendMessage("Updating of event ID notes " + event.getEventId() + " by " + user.getEmail() + " DENIED, no permission!");
		}

		return Response.ok().entity(event).build();
	}

	@DELETE
	@Path("{id}")
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response deleteEvent(@CookieParam("wcfc.learning.token") Cookie cookie,
			@PathParam("id") Long id) throws AuthenticationException {
		Jws<Claims> claims = AuthUtils.instance().validateCookie(cookie);
		@SuppressWarnings("unused")
		User user = User.getWithClaims(claims);
		
		Event event = Event.getByEventId(id);
		event.delete();
		
		// Remove event from the Google calendar
		if (config.getCalendarSync()) {
			calendar.deleteEvent(event);
		}

		Slack.instance().sendMessage("Event ID " + event.getEventId() + " deleted by " + user.getEmail());

		return Response.ok().entity(event).build();
	}

	@POST
	@Path("search")
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response searchEvents(Map<String, String> request) throws Exception {
		Boolean searchTitle = new Boolean(request.get("searchTitles"));
		Boolean searchDescription = new Boolean(request.get("searchDescriptions"));
		
		String search = request.get("search");
		Set<Event> events = new HashSet<Event>();
		if (search != null && !search.isEmpty()) {
			List<Event> candidates = Event.getAllEvents();
			
			for (Event event : candidates) {
				if (searchTitle && compareCase(event.getTitle(), search, false)) {
					events.add(event);
				}
				if (searchDescription && compareCase(event.getDescription(), search, false)) {
					events.add(event);
				}
			}
		}

		if (events.size() == 0) {
			return Response.status(404).build();
		} else {
			List<Event> list = new ArrayList<Event>();
			list.addAll(events);
			return Response.ok().entity(list).build();
		}
	}
	
	private boolean compareCase(String target, String search, boolean caseSensitive) {
		if (!caseSensitive) {
			if (StringUtils.containsIgnoreCase(target, search)) {
				return true;
			}
		} else if (target.contains(search)) {
			return true;
		}
		return false;
	}

	public void sync() throws IOException {
		List<Event> events = Event.getAllEvents();
		for (Event event : events) {
			if (event.inTheFuture()) {
				if (calendar.missing(event)) {
					LOG.info("Syncing missing event : {}", event);
					if (calendar.addEvent(event) == false) {
						Slack.instance().sendMessage("Event ID " + event.getEventId() + " failed to sync during startup");
					}
				}
			}
		}
	}

	public void clean() throws IOException {
		List<Event> events = Event.getAllEvents();
		for (Event event : events) {
			if ( ! calendar.missing(event)) {
				System.out.println("Cleaning event : " + event);
				calendar.deleteEvent(event);
			}
		}
	}
}
