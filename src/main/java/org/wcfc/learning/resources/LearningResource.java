package org.wcfc.learning.resources;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TimeZone;
import java.util.jar.Attributes;
import java.util.jar.JarFile;
import java.util.jar.Manifest;
import javax.ws.rs.CookieParam;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.PUT;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Cookie;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

import org.simplejavamail.api.email.Email;
import org.simplejavamail.api.mailer.Mailer;
import org.simplejavamail.api.mailer.config.TransportStrategy;
import org.simplejavamail.email.EmailBuilder;
import org.simplejavamail.mailer.MailerBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.wcfc.learning.LearningConfiguration;
import org.wcfc.learning.authentication.AuthUtils;
import org.wcfc.learning.domain.User;
import org.wcfc.learning.responses.Response404;

/**
 * @author dwight
 *
 */
@Path("/")	// Note that this is actually accessed as /api due to the setUrPattern() call in OralService
public class LearningResource {
	private static final Logger LOG = LoggerFactory.getLogger(LearningResource.class);
	private static LearningConfiguration config;
	private static String versionOverride = null;
	private SimpleDateFormat dateFormatGmt;
	private Mailer mailer;

	@SuppressWarnings("static-access")
	public LearningResource(LearningConfiguration config) throws IOException {
		this.config = config;
		
		// Get the startup date/time format in GMT
		dateFormatGmt = new SimpleDateFormat("yyyy-MMM-dd HH:mm:ss");
		dateFormatGmt.setTimeZone(TimeZone.getTimeZone("GMT"));
		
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
	
	@PUT
	@Path("version")
	@Produces("application/json")
	public Response setVersion(String newVersion) {
		versionOverride = newVersion;
		
		Map<String, String> version = getBuildMetadata();

		return Response.ok().entity(version).build();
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

	public static Map<String, String> getBuildMetadata() {
		Map<String, String> version = new HashMap<String, String>();
		
		if (config.getMode().equals("DEV")) {
            if (versionOverride != null) {
            	version.put("version", versionOverride);
            } else {
            	version.put("version", "DEV");
            }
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
