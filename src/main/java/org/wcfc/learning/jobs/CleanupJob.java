package org.wcfc.learning.jobs;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import org.knowm.sundial.Job;
import org.knowm.sundial.annotations.CronTrigger;
import org.knowm.sundial.exceptions.JobInterruptException;
import org.simplejavamail.api.email.Email;
import org.simplejavamail.api.mailer.Mailer;
import org.simplejavamail.api.mailer.config.TransportStrategy;
import org.simplejavamail.email.EmailBuilder;
import org.simplejavamail.mailer.MailerBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.wcfc.learning.domain.User;
import org.wcfc.learning.resources.Slack;

@CronTrigger(cron = "0 0/15 * * * ?")
public class CleanupJob extends Job {
	private static final Logger LOG = LoggerFactory.getLogger(CleanupJob.class);
	private static Mailer mailer;
	
	public CleanupJob() {
		LOG.info("Instantiating a new CleanupJob!");
		mailer = MailerBuilder.withSMTPServerHost("smtp.gmail.com")
				.withSMTPServerPort(587)
				.withSMTPServerUsername("dwight@openweave.org")
				.withSMTPServerPassword("qzmuldbftdgxkvbb")
				.withTransportStrategy(TransportStrategy.SMTP_TLS)
		        //.withDebugLogging(true)
				.async()
		        .buildMailer();
	}

	@Override
	public void doRun() throws JobInterruptException {
		LOG.debug("CleanupJob triggered .....");
		cleanRegistration();
	}
		
	private void cleanRegistration() {
		List<User> candidates = User.getAllUsers();
	    LocalDateTime now = LocalDateTime.now();
	    for (User user : candidates) {
	    	LocalDateTime created = convertToLocalDateTimeViaMilisecond(user.getCreated());
	    	if (created.plusDays(1).isBefore(now)) {
	    		if (user.getValidation() != null && !user.getValidation().isEmpty()) {
		    		// The user didn't validate in time, so kill him. That person will have to re-register.
		    		Slack.instance().sendMessage("Removing unvalidated user : " + user.getName() + " (" + user.getEmail() + ")");
		    		sendUserNotification(user);
		    		user.delete();
	    		}
	    	}
	    }
	}

	public LocalDateTime convertToLocalDateTimeViaMilisecond(Date dateToConvert) {
	    return Instant.ofEpochMilli(dateToConvert.getTime())
	      .atZone(ZoneId.systemDefault())
	      .toLocalDateTime();
	}
	
	private void sendUserNotification(User user) {
		if (user != null) {
			Email email = EmailBuilder.startingBlank()
			        .to(user.getName(), user.getEmail())
			        .from("Dwight Frye", "dfrye@planez.co")
			        .withReplyTo("Dwight Frye", "dfrye@planez.co")
			        .withSubject("WCFC Learning System")
			        .withHTMLText("<b>You'r registration with the WCFC Learning Center service wasn't verified!</b>\n" +
	    			  "<p>Registration with the WCFC Learning Center service requires verification of your email address. This is done by sending an email<br>" +
	    			  "to the supplied email address when a user registers. That email includes a verification link which must be clicked. If that is not<br>\n" +
	    			  "done in a timely manner the registration attempt is cleared, and the registration information is removed from the database.<p>\n" +
	    			  "If you feel you have gotten this message in error, contact <a href=mailto:dfrye@planez.co>Dwight Frye</a> for assistance.<p>\n" +
	    			  "<b>Thanks for your interest!</b><p>\n"
	    			  )
			        .withPlainText("Please view this email in a modern email client!")
			        .withHeader("X-Priority", 5)
			        .buildEmail();
	
			mailer.sendMail(email);
		}
	}
}
