package org.wcfc.learning.resources;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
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
import org.glassfish.jersey.media.multipart.FormDataParam;
import org.simplejavamail.api.email.Email;
import org.simplejavamail.api.mailer.Mailer;
import org.simplejavamail.api.mailer.config.TransportStrategy;
import org.simplejavamail.email.EmailBuilder;
import org.simplejavamail.mailer.MailerBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.databind.ObjectMapper;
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
	@SuppressWarnings("unused")
	private static LearningConfiguration config;
	private ObjectMapper objectMapper;
	private SimpleDateFormat dateFormatGmt;
	private Mailer mailer;
	private DateTimeFormatter formatter;

	public LearningResource(LearningConfiguration config) throws IOException {
		this.config = config;
		objectMapper = new ObjectMapper();

		mailer = MailerBuilder.withSMTPServerHost("smtp.gmail.com")
				.withSMTPServerPort(587)
				.withSMTPServerUsername("dwight@openweave.org")
				.withSMTPServerPassword("qzmuldbftdgxkvbb")
				.withTransportStrategy(TransportStrategy.SMTP_TLS)
		        //.withDebugLogging(true)
				.async()
		        .buildMailer();
		
		// Get the startup date/time format in GMT
		dateFormatGmt = new SimpleDateFormat("yyyy-MMM-dd HH:mm:ss");
		dateFormatGmt.setTimeZone(TimeZone.getTimeZone("GMT"));
		formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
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
		
		String title = request.get("title");
		String description = request.get("description"); 
		String eventDate = request.get("eventDate");
		String eventTime = request.get("eventTime"); 
		String join = request.get("join");
		String payment = request.get("payment");
	
		LocalDateTime dateTime = LocalDateTime.parse(eventDate + " " + eventTime, formatter);

		Event event = new Event(user, title, description, dateTime, join, payment);
		event.save();
		
		Slack.instance().sendMessage("LEARN : Event ID " + event.getEventId() + " added.");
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
		User user = User.getWithClaims(claims);
		
		String title = request.get("title");
		String description = request.get("description"); 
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
		
		return Response.ok().entity(event).build();
	}

	@DELETE
	@Path("event/{id}")
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response deleteEvent(@CookieParam("wcfc.learning.token") Cookie cookie,
			@PathParam("id") Long id) throws AuthenticationException {
		Jws<Claims> claims = AuthUtils.instance().validateCookie(cookie);
		User user = User.getWithClaims(claims);
		
		Event event = Event.getByEventId(id);
		event.delete();
		
		return Response.ok().entity(event).build();
	}

	@POST
	@Path("event/search")
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response search(Map<String, String> request) throws Exception {
		Boolean searchTitle = new Boolean(request.get("searchTitle"));
		Boolean searchDescription = new Boolean(request.get("searchDescription"));
		
		String search = request.get("search");
		Set<Event> events = new HashSet<Event>();
		if (search != null && !search.isEmpty()) {
			List<Event> candidates = Event.getAllEvents();
			
			// TODO: Figure out some search approaches. Maybe search the title and description. Maybe presenter.
		}
		
		if (events.size() == 0) {
			return Response.status(404).build();
		} else {
			List<Event> list = new ArrayList<Event>();
			list.addAll(events);
			return Response.ok().entity(list).build();
		}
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
