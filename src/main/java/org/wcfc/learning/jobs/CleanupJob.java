package org.wcfc.learning.jobs;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import org.knowm.sundial.Job;
import org.knowm.sundial.annotations.CronTrigger;
import org.knowm.sundial.exceptions.JobInterruptException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.wcfc.learning.domain.User;
import org.wcfc.learning.resources.Slack;

@CronTrigger(cron = "0 0/15 * * * ?")
public class CleanupJob extends Job {
	private static final Logger LOG = LoggerFactory.getLogger(CleanupJob.class);

	@Override
	public void doRun() throws JobInterruptException {
		LOG.debug("CleanupJob triggered .....");
		// TODO : cleanEvents(); ????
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
}
