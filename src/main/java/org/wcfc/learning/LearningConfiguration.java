package org.wcfc.learning;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;

import org.knowm.dropwizard.sundial.SundialConfiguration;
import org.simplejavamail.api.mailer.Mailer;

import com.fasterxml.jackson.annotation.JsonProperty;

import io.dropwizard.Configuration;

public class LearningConfiguration extends Configuration {
	
	private static LearningConfiguration instance = null;
	
	@JsonProperty String mongodb;
	@JsonProperty String mode;
	@JsonProperty String slackTarget;
	@JsonProperty Boolean calendarSync;
	@JsonProperty String calendarId;
	@JsonProperty String tokens;
	
	public LearningConfiguration() {
		LearningConfiguration.instance = this;
	}

	public static LearningConfiguration instance() {
		return instance;
	}
	
	@Valid
	@NotNull
	public SundialConfiguration sundialConfiguration = new SundialConfiguration();
	
	public String getMongodb() {
		return mongodb;
	}

	public void setMongodb(String mongodb) {
		this.mongodb = mongodb;
	}

	public String getMode() {
		return mode;
	}

	public String getSlackTarget() {
		return slackTarget;
	}

	public Boolean getCalendarSync() {
		return calendarSync;
	}

	public String getCalendarId() {
		return calendarId;
	}

	public String getTokens() {
		return tokens;
	}

	@JsonProperty("sundial")
	public SundialConfiguration getSundialConfiguration() {

	  return sundialConfiguration;
	}

	public String getServer() {
		if (getMode().equals("DEV")) {
			return "http://localhost:9322";
		} else {
			return "https://learning.wingsofcarolina.org";
		}
	}
}
