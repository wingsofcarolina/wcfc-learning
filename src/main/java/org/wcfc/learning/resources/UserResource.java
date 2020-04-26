package org.wcfc.learning.resources;

import java.io.IOException;
import java.net.URI;
import java.security.NoSuchAlgorithmException;
import java.security.spec.InvalidKeySpecException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.TimeZone;
import java.util.UUID;

import javax.ws.rs.CookieParam;
import javax.ws.rs.GET;
import javax.ws.rs.HeaderParam;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Cookie;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.NewCookie;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriBuilder;

import org.simplejavamail.api.email.Email;
import org.simplejavamail.api.mailer.Mailer;
import org.simplejavamail.api.mailer.config.TransportStrategy;
import org.simplejavamail.email.EmailBuilder;
import org.simplejavamail.mailer.MailerBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;

import org.wcfc.learning.LearningConfiguration;
import org.wcfc.learning.LearningService;
import org.wcfc.learning.authentication.AuthUtils;
import org.wcfc.learning.authentication.AuthenticationException;
import org.wcfc.learning.authentication.HashUtils;
import org.wcfc.learning.domain.ResetRequest;
import org.wcfc.learning.domain.User;
import org.wcfc.learning.domain.UserStat;
import org.wcfc.learning.responses.Response404;
import org.wcfc.learning.responses.Response500;

/**
 * @author dwight
 *
 */
@Path("/user/")	// Note that this is actually accessed as /api due to the setUrPattern() call in OralService
public class UserResource {
	private static final Logger LOG = LoggerFactory.getLogger(UserResource.class);
	@SuppressWarnings("unused")
	private LearningConfiguration config;
	private SimpleDateFormat dateFormatGmt;
	private Mailer mailer;

	public UserResource(LearningConfiguration config) throws IOException {
		this.config = config;
		
		// Get the startup date/time format in GMT
		dateFormatGmt = new SimpleDateFormat("yyyy-MMM-dd HH:mm:ss");
		dateFormatGmt.setTimeZone(TimeZone.getTimeZone("GMT"));
		
		mailer = (Mailer)LearningService.getInstance(LearningService.Singleton.MAILER);
	}
	
	@GET
	@Path("all")
	@Produces(MediaType.APPLICATION_JSON)
	public Response getAllUsers(@CookieParam("wcfc.learning.token") Cookie cookie)  {
		User user = AuthUtils.getUserFromCookie(cookie);
		if (user.isAdmin()) {
			List<User> users = User.getAllUsers();
			
			return Response.ok().entity(users).build();
		} else {
			return Response.status(403).build();
		}
	}
	
	@POST
	@Path("login")
	@Produces(MediaType.APPLICATION_JSON)
	public Response login(Map<String, String> request) throws Exception {
		String email = request.get("email");
		String password = request.get("password");

		if (email.isEmpty() || password.isEmpty()) {
			return new Response404().build();
		}

		String storedPassword = null;
		User user = User.getByEmail(email);
		if (user.isValidated()) {
			if (user != null) {
				storedPassword = user.getPassword();
			}
			LOG.debug("Stored Password : {}", storedPassword);
			try {
				if (storedPassword == null || !HashUtils.validatePassword(password, storedPassword)) {
					LOG.info("User not found : {}", email);
					return new Response404().build();
				}
			} catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
				e.printStackTrace();
				return new Response500().build();
			}
	
			LOG.info("Logged in  : {}", user);
			Slack.instance().sendMessage("Logged in  : " + user.getName() + " (" + user.getEmail() + ")");
	
			return Response.ok().entity(user).cookie(AuthUtils.instance().generateCookie(user)).build();
		} else {
			LOG.info("User found, but not validated yet : {}", email);
			return Response.status(403).build();
		}
	}
	
	@GET
	@Path("validate/{uuid}")
	@Produces(MediaType.TEXT_HTML)
	public Response validate(@PathParam("uuid") String uuid) throws Exception {
		User user = User.getByVerificationId(uuid);
		if (user != null) {
			user.setValidation(null);
			user.save();
			
			LOG.info("Validated : {}", user);
			Slack.instance().sendMessage("Validated  : " + user.getName() + " (" + user.getEmail() + ")");
			URI uri = UriBuilder.fromUri(config.getServer()).build();
			return Response.seeOther(uri).cookie(AuthUtils.instance().generateCookie(user)).build();
		} else {
			return Response.ok().entity("You ain't registered. Sorry, dude.").build();
		}
	}
	

	@POST
	@Path("logout")
	@Produces(MediaType.APPLICATION_JSON)
	public Response logout() throws Exception {
		return Response.ok().cookie(AuthUtils.instance().removeCookie()).build();
	}
	
	@GET
	@Path("current")
	@Produces(MediaType.APPLICATION_JSON)
	public Response currentUser(@HeaderParam("User-Agent") String userAgent,
			@CookieParam("wcfc.tracking.token") Cookie tracker,
			@CookieParam("wcfc.learning.token") Cookie cookie) throws Exception {
		
		LOG.debug("wcfc.learning.token : {}", cookie);
		LOG.debug("wcfc.tracking.token : {}", tracker);
		LOG.debug("Browser User-Agent  : {}", userAgent);
		
		User user = AuthUtils.getUserFromCookie(cookie);
		LOG.debug("Asking for current user : {}", user);
		if (tracker == null) {
			// This is a new user, note them and return a tracker cookie
			UserStat stat = new UserStat(userAgent);
			stat.save();
			LOG.info("New user seen : {}", userAgent);
		}

		// Always update the tracking token with the latest "seen" date
		boolean secure = config.getMode().compareTo("DEV") == 0 ? false : true;
		NewCookie cookies = new NewCookie("wcfc.tracking.token", LocalDateTime.now().toString(), "/", "", "WCFC Tracker", -1, secure, true);

		return Response.ok().entity(user).cookie(cookies).build();
	}

	@POST
	@Path("register")
	@Produces(MediaType.APPLICATION_JSON)
	public Response register(Map<String, String> request) throws Exception {
		String name = request.get("name");
		String address = request.get("email");
		String password = request.get("password");
		String verify = request.get("verify");

		if ((address.isEmpty() || password.isEmpty() || verify.isEmpty()) && password.equals(verify)) {
			return new Response404().build();
		}
		if ( ! isValid(address) ) {
			return Response.status(400).build();
		}

		User user = createUser(name, address, password);
		if (user != null) {
			// Send notification email to all admins
			notifyAdmins(user);
			
			LOG.info("New user : {} ({})", user.getName(), user.getEmail());
			Slack.instance().sendMessage("New user needing approval : " + user.getName() + " (" + user.getEmail() + ")");
			return Response.ok().build();
		} else {
			return Response.status(500).entity("That user existed already!").build();
		}
	}

	@POST
	@Path("approve")
	@Produces(MediaType.APPLICATION_JSON)
	public Response approveUserRegistration(@CookieParam("wcfc.learning.token") Cookie cookie,
			Map<String, String> request) throws Exception {

		User requester = AuthUtils.getUserFromCookie(cookie);
		if (requester.isAdmin()) {
			String userId = request.get("userId");
			if (userId.isEmpty()) {
				return new Response404().build();
			}

			User user = User.getByUserId(userId);
			
			if (user != null) {
				Email email = EmailBuilder.startingBlank()
				        .to(user.getName(), user.getEmail())
				        .from("Dwight Frye", "dfrye@planez.co")
				        .withReplyTo("Dwight Frye", "dfrye@planez.co")
				        .withSubject("WCFC Learning System Approval")
				        .withHTMLText("<b>You have been approved for access to the WCFC Learning service!</b><p>\n" +
		    			  "If you actually intended to register, click <a href=" + config.getServer() + "/api/user/validate/" + user.getValidation() +
		    			  ">HERE</a> to validate your registration.<p>\n" +
		    			  "<em>This link is good for only 1 day, after which you'll need to re-register and get another approval email!</em><p>\n" +
		    			  "Once you have validated yourself, you will be directed to the WCFC Learning System home page. Generally once logged in you should</br>\n" +
		    			  "not need to log in again. However, note your username/password for future reference in case a restart of the system causes</br>\n" +
		    			  "the need for a subsequent login. In the event you have difficulties, contact <a href=mailto:dfrye@planez.co>Dwight Frye</a> for assistance.<p>\n" +
		    			  "If you did NOT attempt to register, or have changed your mind, simply ignore this email and the registration attempt will expire.<p>\n" +
		    			  "<b>Thanks for trying this FREE service!</b><p>\n"
		    			  )
				        .withPlainText("Please view this email in a modern email client!")
				        .withHeader("X-Priority", 5)
				        .buildEmail();
		
				mailer.sendMail(email);
				Slack.instance().sendMessage("Approval email sent for : " + user.getName() + " (" + user.getEmail() + ")");

				return Response.ok().build();
			} else {
				return Response.status(404).build();
			}
		} else {
			// You aren't admin, so you can't do this
			return Response.status(403).build();
		}
	}
	
	@POST
	@Path("deny")
	@Produces(MediaType.APPLICATION_JSON)
	public Response denyUserRegistration(@CookieParam("wcfc.learning.token") Cookie cookie,
			Map<String, String> request) throws Exception {

		User requester = AuthUtils.getUserFromCookie(cookie);
		if (requester.isAdmin()) {
			String userId = request.get("userId");
			if (userId.isEmpty()) {
				return new Response404().build();
			}

			User user = User.getByUserId(userId);
			
			if (user != null) {
				Email email = EmailBuilder.startingBlank()
				        .to(user.getName(), user.getEmail())
				        .from("Dwight Frye", "dfrye@planez.co")
				        .withReplyTo("Dwight Frye", "dfrye@planez.co")
				        .withSubject("WCFC Learning System Decline")
				        .withHTMLText("<b>You have been declined access to the WCFC Learning service!</b>\n" +
		    			  "<p>Registration to the Learning Center is required <em>only for those who intend to present events</em>, and not the general club member.</p>" +
		    			  "<p>If you feel your request has been declined in error (which is possible, as we try as best we can to ascertain people's intentions,<br>\n" +
		    			  "but do not claim to be perfect in this regard), contact <a href=mailto:dfrye@planez.co>Dwight Frye</a> for assistance.<p>\n" +
		    			  "<b>Thanks for your interest!</b><p>\n"
		    			  )
				        .withPlainText("Please view this email in a modern email client!")
				        .withHeader("X-Priority", 5)
				        .buildEmail();
		
				mailer.sendMail(email);
				
				// Remove the user from the system
				user.delete();
				
				Slack.instance().sendMessage("Denial email sent for : " + user.getName() + " (" + user.getEmail() + ")");

				return Response.ok().build();
			} else {
				return Response.status(404).build();
			}
		} else {
			// You aren't admin, so you can't do this
			return Response.status(403).build();
		}
	}
	
	@POST
	@Path("resetrequest")
	@Produces(MediaType.APPLICATION_JSON)
	public Response resetRequest(Map<String, String> request) throws Exception {

		String address = request.get("address");
		if ( ! isValid(address)) {
			return Response.status(404).build();
		}
		
		User user = User.getByEmail(address);
		if (user != null) {
			// Create and save the request
			ResetRequest reset = new ResetRequest(user);
			reset.save();
			
			// Craft email to the user
			Email email = EmailBuilder.startingBlank()
			        .to(user.getName(), user.getEmail())
			        .from("Dwight Frye", "dfrye@planez.co")
			        .withReplyTo("Dwight Frye", "dfrye@planez.co")
			        .withSubject("WCFC Learning Center Password Reset")
			        .withHTMLText("<b>You have requested a password reset for the WCFC Learning Center!</b><p>\n" +
        			  "This action was supposedly performed at your request." +
        			  "<p></p>" +
        			  "If you did request a reset, click <a href=" + config.getServer() + "/api/user/reset/" + reset.getRequestId() +
	    			  ">HERE</a> to reset your password to the system default.<p>\n" +
        			  "If you did <i>NOT</i> request a reset, please contact <a href=mailto:dfrye@planez.co>Dwight Frye</a> and inform him of the incident!\n"
        			  )
			        .withPlainText("Please view this email in a modern email client!")
			        .withHeader("X-Priority", 5)
			        .buildEmail();
	
			mailer.sendMail(email);
			Slack.instance().sendMessage("Password reset email sent for : " + user.getName() + " (" + user.getEmail() + ")");
		} else {
			Response.status(404).build();
		}
		
		return Response.ok().build();
	}
	
	@GET
	@Path("reset/{requestId}")
	@Produces(MediaType.APPLICATION_JSON)
	public Response reset(@PathParam("requestId") String requestId) throws Exception {

		ResetRequest resetRequest = ResetRequest.getByRequestId(requestId);
		
		if (resetRequest != null) {
			// Create a reset request
			User user = User.getByUserId(resetRequest.getUserId());
			if (user != null) {
				Email email = EmailBuilder.startingBlank()
				        .to(user.getName(), user.getEmail())
				        .from("Dwight Frye", "dfrye@planez.co")
				        .withReplyTo("Dwight Frye", "dfrye@planez.co")
				        .withSubject("WCFC Learning Center Password Reset")
				        .withHTMLText("<b>Your password for the WCFC Learning Center has been reset!</b><p>\n" +
	        			  "This action was supposedly performed at your request. If you did <i>NOT</i> request</br>\n" + 
	        			  "a reset, please contact <a href=mailto:dfrye@planez.co>Dwight Frye</a> and inform him of the incident.<p>\n" +
	        			  "<p></p>" +
	        			  "Your temporary password is 'wcfc123'. Please log in immediately and change it to a</br>\n" +
	        			  "password of your own choosing."
	        			  )
				        .withPlainText("Please view this email in a modern email client!")
				        .withHeader("X-Priority", 5)
				        .buildEmail();
		
				mailer.sendMail(email);
				
				// Now, actually update the password
				String hashedPw = HashUtils.generateStrongPasswordHash("wcfc123");
				user.setPassword(hashedPw);
				user.save();
	
				LOG.info("Password reset for user : {} ({})", user.getName(), user.getEmail());
				Slack.instance().sendMessage("Password reset for : " + user.getName() + " (" + user.getEmail() + ")");
		
				// Send user home, with no login cookie
				return Response.seeOther(new URI("/")).cookie(AuthUtils.instance().removeCookie()).build();
			} else {
				// That user wasn't found, sorry
				return Response.status(404).build();
			}
		} else {
			return Response.status(404).build();
		}
	}

	@POST
	@Path("update")
	@Produces(MediaType.APPLICATION_JSON)
	public Response update(@CookieParam("wcfc.learning.token") Cookie cookie,
			Map<String, String> request) throws AuthenticationException, NoSuchAlgorithmException, InvalidKeySpecException {
		Jws<Claims> claims = AuthUtils.instance().validateCookie(cookie);
		User user = User.getWithClaims(claims);

		if (user != null) {
			String name = request.get("name");
			String password = request.get("password");
			String verify = request.get("verify");
			
			if (password.equals(verify)) {
				user.setName(name);
				user.setPassword(HashUtils.generateStrongPasswordHash(password));
				user.save();
			}
		} else {
			return new Response404().build();
		}
		
		return Response.ok().build();
	}
	
	/////////////////////////////////////////////////////////////////////////////
	// Utility methods
	/////////////////////////////////////////////////////////////////////////////
	
	private void notifyAdmins(User newUser) {
		List<User> users = User.getAllUsers();
		
		for (User user : users) {
			if (user.isAdmin()) {
				Email email = EmailBuilder.startingBlank()
				        .to(user.getName(), user.getEmail())
				        .from("Dwight Frye", "dfrye@planez.co")
				        .withReplyTo("Dwight Frye", "dfrye@planez.co")
				        .withSubject("WCFC Learning System Approval Request")
				        .withHTMLText("<b>The user " + newUser.getName() + " has requested to be registered!</b><p>\n" +
		    			  "To either approve or deny the request, click <a href=" + config.getServer() + "/users>HERE</a> to respond to the registration.<br>\n" +
				          "<b>NOTE</b> : You <em>must</em> be logged in as an administrative user for the link to work.<p>" +
		    			  "<em>You are getting this email because you are an administrator of the system. When<br>\n" +
		    			  "in doubt as to to the proper action you can contact <a href=mailto:dfrye@planez.co>Dwight Frye</a> for assistance.</em><p>\n"
		    			  )
				        .withPlainText("Please view this email in a modern email client!")
				        .withHeader("X-Priority", 5)
				        .buildEmail();
		
				mailer.sendMail(email);
			}
		}
	}
	
	private boolean isValid(String email) {
		String regex = "^[\\w-_\\.+]*[\\w-_\\.]\\@([\\w]+\\.)+[\\w]+[\\w]$";
		return email.matches(regex);
	}

	public static User createUser(String name, String email, String password) {
		User user = null;
		if (User.getByEmail(email) == null) {
			UUID uuid = UUID.randomUUID();
			
			user = addUser(name, email, password);
			user.setValidation(uuid.toString());
			user.setAdmin(false);
			user.save();
		}
		return user;
	}
	
	private static User addUser(String name, String email, String password) {
		String hashedPw = null;
		try {
			if (password != null) {
				hashedPw = HashUtils.generateStrongPasswordHash(password);
			}
			
			User user = User.getByEmail(email);
			if (user == null) {
				if (hashedPw == null) {
					user = new User(email);
				} else {
					user = new User(email, hashedPw);
				}
				if (name == null) {
					name = "none";
				}
				user.setName(name);
				user.save();
			} else {
				return null;
			}

			return user;
		} catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
			e.printStackTrace();
			return null;
		}
	}

}
