package org.wcfc.learning;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;

import org.knowm.dropwizard.sundial.SundialConfiguration;

import com.fasterxml.jackson.annotation.JsonProperty;

import io.dropwizard.Configuration;

public class LearningConfiguration extends Configuration {
	@JsonProperty String mongodb;
	@JsonProperty String mode;
	@JsonProperty String slackTarget;
	@JsonProperty String assetsDirectory;
	@JsonProperty String imageDirectory;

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

	public String getAssetsDirectory() {
		return assetsDirectory;
	}

	public String getImageDirectory() {
		return imageDirectory;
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
