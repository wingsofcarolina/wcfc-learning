package org.wcfc.learning.resources;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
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
import org.wcfc.learning.domain.Event;
import org.wcfc.learning.domain.User;
import org.wcfc.learning.responses.Response404;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;

/**
 * @author dwight
 *
 */
@Path("/")	// Note that this is actually accessed as /api due to the setUrPattern() call in OralService
public class LearningResource {
	private static final Logger LOG = LoggerFactory.getLogger(LearningResource.class);
	private static LearningConfiguration config;
	private SimpleDateFormat dateFormatGmt;
	private DateTimeFormatter formatter;
	private Mailer mailer;

	@SuppressWarnings("static-access")
	public LearningResource(LearningConfiguration config) throws IOException {
		this.config = config;
		
		// Get the startup date/time format in GMT
		dateFormatGmt = new SimpleDateFormat("yyyy-MMM-dd HH:mm:ss");
		dateFormatGmt.setTimeZone(TimeZone.getTimeZone("GMT"));
		formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
		
		mailer = MailerBuilder.withSMTPServerHost("smtp.gmail.com")
				.withSMTPServerPort(587)
				.withSMTPServerUsername("dwight@openweave.org")
				.withSMTPServerPassword("qzmuldbftdgxkvbb")
				.withTransportStrategy(TransportStrategy.SMTP_TLS)
		        //.withDebugLogging(true)
				.async()
		        .buildMailer();
	}
	
	@GET
	@Path("event/all")
	@Produces("application/json")
	public Response events() {
		List<Event> events = Event.getAllEvents();
		
		return Response.ok().entity(events).build();
	}

	@GET
	@Path("version")
	@Produces("application/json")
	public Response version() {
		Map<String, String> version = getBuildMetadata();
		if (version == null) {
			return Response.status(404).build();
		} else {
			return Response.ok().entity(version).build();
		}
	}

	@GET
	@Path("event/{id}")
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
	@Path("event/add")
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
		String join = request.get("join");
		String payment = request.get("payment");

		LocalDateTime dateTime = LocalDateTime.parse(eventDate + " " + eventTime, formatter);

		Event event = new Event(user, title, description, dateTime, join, payment);
		event.save();
		
		Slack.instance().sendMessage("Event ID " + event.getEventId() + " added by " + user.getEmail());
		return Response.ok().entity(event).build();
	}
	
	@POST
	@Path("event/update/{id}")
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response updateEvent(@CookieParam("wcfc.learning.token") Cookie cookie,
			@PathParam("id") Long id,
			Map<String, String> request) throws AuthenticationException {
		Jws<Claims> claims = AuthUtils.instance().validateCookie(cookie);
		@SuppressWarnings("unused")
		User user = User.getWithClaims(claims);
		
		String title = StringEscapeUtils.escapeHtml4(request.get("title"));
		String description = StringEscapeUtils.escapeHtml4(request.get("description")); 
		String eventDate = request.get("eventDate");
		String eventTime = request.get("eventTime"); 
		String join = request.get("join");
		String payment = request.get("payment");
		LocalDateTime dateTime = LocalDateTime.parse(eventDate + " " + eventTime, formatter);

		Event event = Event.getByEventId(id);
		event.setTitle(title);
		event.setDescription(description);
		event.setJoin(join);
		event.setPayment(payment);
		event.setEventDate(dateTime);
		event.save();
		
		Slack.instance().sendMessage("Event ID " + event.getEventId() + " updated by " + user.getEmail());

		return Response.ok().entity(event).build();
	}

	@DELETE
	@Path("event/{id}")
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response deleteEvent(@CookieParam("wcfc.learning.token") Cookie cookie,
			@PathParam("id") Long id) throws AuthenticationException {
		Jws<Claims> claims = AuthUtils.instance().validateCookie(cookie);
		@SuppressWarnings("unused")
		User user = User.getWithClaims(claims);
		
		Event event = Event.getByEventId(id);
		event.delete();

		Slack.instance().sendMessage("Event ID " + event.getEventId() + " deleted by " + user.getEmail());

		return Response.ok().entity(event).build();
	}

	@POST
	@Path("event/search")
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
	
	@POST
	@Path("broadcast")
	@Produces(MediaType.APPLICATION_JSON)
	public Response broadcast(@CookieParam("wcfc.learning.token") Cookie cookie,
			Map<String, String> request) throws Exception {

		User requester = AuthUtils.getUserFromCookie(cookie);
		if (requester != null && requester.isAdmin()) {
			String subject = request.get("subject");
			String message = request.get("message");
			if (subject.isEmpty() || message.isEmpty()) {
				return new Response404().build();
			}
			
			List<User> users = User.getAllUsers();
			for (User user : users) {
				if (user.isValidated()) {
					sendMail(requester, user, subject, message);
				}
			}
		} else {
			Response.status(403).build();
		}
		return Response.ok().build();
	}
	
	private void sendMail(User sender, User target, String subject, String message) {
		String text = "Broadcast message from the WCFC Learning Center\n" +
					  "-----------------------------------------------\n\n" + message;
		Email email = EmailBuilder.startingBlank()
		        .to(target.getName(), target.getEmail())
		        .from(sender.getName(), sender.getEmail())
		        .withReplyTo(sender.getName(), sender.getEmail())
		        .withSubject(subject)
		        .withPlainText(text)
		        .withHeader("X-Priority", 5)
		        .buildEmail();

		mailer.sendMail(email);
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

	public static Map<String, String> getBuildMetadata() {
		Map<String, String> version = new HashMap<String, String>();
		
		if (config.getMode().equals("DEV")) {
            version.put("version", "DEV");
            version.put("build", "DEV");
            return version;
		} else {
		    Enumeration<URL> resEnum;
		    try {
		        resEnum = LearningResource.class.getClassLoader().getResources(JarFile.MANIFEST_NAME);
		        while (resEnum.hasMoreElements()) {
		            URL url = resEnum.nextElement();
		            InputStream is = url.openStream();
		            if (is != null) {
		                Manifest manifest = new Manifest(is);
		                Attributes mainAttribs = manifest.getMainAttributes();
		                version.put("version", mainAttribs.getValue("Git-Build-Version"));
		                version.put("build", mainAttribs.getValue("Git-Commit-Id"));
		                if (version != null) {
		                    return version;
		                }
		            }
		        }
		    } catch (IOException e1) {
		        // Silently ignore wrong manifests on classpath?
		    	LOG.info("IOException during manifest retrieval : {}", e1);
		    }
		    return null; 
		}
	}
}
