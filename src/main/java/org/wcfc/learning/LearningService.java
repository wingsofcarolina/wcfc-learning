package org.wcfc.learning;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;
import java.util.TimeZone;
import javax.servlet.DispatcherType;
import javax.servlet.FilterRegistration;

import org.eclipse.jetty.servlets.CrossOriginFilter;
import org.knowm.dropwizard.sundial.SundialBundle;
import org.knowm.dropwizard.sundial.SundialConfiguration;
import org.knowm.sundial.SundialJobScheduler;
import org.simplejavamail.api.mailer.Mailer;
import org.simplejavamail.api.mailer.config.TransportStrategy;
import org.simplejavamail.mailer.MailerBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.wcfc.learning.calendar.CalendarService;
import org.wcfc.learning.calendar.GoogleCalendar;
import org.wcfc.learning.common.RuntimeExceptionMapper;
import org.wcfc.learning.domain.User;
import org.wcfc.learning.domain.persistence.Persistence;
import org.wcfc.learning.healthcheck.MinimalHealthCheck;
import org.wcfc.learning.resources.EventResource;
import org.wcfc.learning.resources.IdeaResource;
import org.wcfc.learning.resources.LearningResource;
import org.wcfc.learning.resources.Slack;
import org.wcfc.learning.resources.UserResource;
import de.thomaskrille.dropwizard_template_config.TemplateConfigBundle;
import de.thomaskrille.dropwizard_template_config.TemplateConfigBundleConfiguration;
import io.dropwizard.Application;
import io.dropwizard.assets.AssetsBundle;
import io.dropwizard.forms.MultiPartBundle;
import io.dropwizard.setup.Bootstrap;
import io.dropwizard.setup.Environment;

public class LearningService extends Application<LearningConfiguration> {
	private static final Logger LOG = LoggerFactory.getLogger(LearningService.class);
	
	public enum Singleton { MAILER, CALENDAR, CALENDAR_SERVICE };
	
	private static Map<Singleton, Object> instances = new HashMap<Singleton, Object>();

	public static void main(String[] args) throws Exception {
		LOG.info("Starting : WCFC Learning Service");
        if (args.length < 2) {
            new LearningService().run(new String[]{"server", "configuration.ftl"});
        } else {
            new LearningService().run(args);
        }
	}

	@Override
	public void initialize(Bootstrap<LearningConfiguration> bootstrap) {
		// bootstrap.addBundle(new AssetsBundle("/doc", "/doc", "index.html","html"));
		bootstrap.addBundle(new TemplateConfigBundle(new TemplateConfigBundleConfiguration()));
    	bootstrap.addBundle(new AssetsBundle("/assets/", "/", "index.html"));
    	bootstrap.addBundle(new MultiPartBundle());
        bootstrap.addBundle(new SundialBundle<LearningConfiguration>() {
            @Override
            public SundialConfiguration getSundialConfiguration(LearningConfiguration configuration) {
              return configuration.getSundialConfiguration();
            }
          });
	}

	@Override
	public String getName() {
		return "wcfc-learning";
	}

	public static Object getInstance(Singleton id) {
		return instances.get(id);
	}
	
	@Override
	public void run(LearningConfiguration config, Environment env) throws Exception {
		env.jersey().setUrlPattern("/api/*");
		
		// Get the startup date/time in GMT
		SimpleDateFormat dateFormatGmt = new SimpleDateFormat("yyyy-MMM-dd HH:mm:ss");
		dateFormatGmt.setTimeZone(TimeZone.getTimeZone("GMT"));

		// Set up Slack communications
		Slack slack = new Slack(config);
		slack.sendMessage("WCFC Learning System restarted at " + dateFormatGmt.format(new Date()));
		slack.sendMessage("WCFC Learning System running in '" + config.getMode() + "' mode.");

		// Configure to allow CORS
		configureCors(env);
		
		// Set up the Persistence singleton
		new Persistence().initialize(config.getMongodb());

		// Set exception mappers
		if (config.getMode().contentEquals("PROD")) {
			env.jersey().register(new RuntimeExceptionMapper());
		}
		
		// Set up the mailer singleton
		Mailer mailer = MailerBuilder.withSMTPServerHost("smtp.gmail.com")
				.withSMTPServerPort(587)
				.withSMTPServerUsername("dwight@openweave.org")
				.withSMTPServerPassword("qzmuldbftdgxkvbb")
				.withTransportStrategy(TransportStrategy.SMTP_TLS)
		        //.withDebugLogging(true)
				.async()
		        .buildMailer();
		instances.put(Singleton.MAILER, mailer);
		
		// Set up calendar queue singleton
		GoogleCalendar calendar = new GoogleCalendar(config);
		instances.put(Singleton.CALENDAR, calendar);
		CalendarService calendarService = new CalendarService(calendar);
		instances.put(Singleton.CALENDAR_SERVICE, calendarService);
		
		// Now set up the API
		env.jersey().register(new LearningResource(config));
		env.jersey().register(new EventResource(config));
		env.jersey().register(new IdeaResource(config));
		env.jersey().register(new UserResource(config));
		env.healthChecks().register("check", new MinimalHealthCheck());
		
		// Start job scheduler
		SundialJobScheduler.startScheduler("org.wcfc.learning.jobs");
				 
		// Now create two mandatory default users, if they don't exist
		// Create some initial dummy data
		User user = UserResource.createUser("Dwight Frye", "dfrye@planez.co", "wcfc123");
		if (user != null) {
			user.setValidation(null);
			user.setAdmin(true);
			user.save();
		}
		user = UserResource.createUser("George Scheer", "george.scheer@gmail.com", "wcfc123");
		if (user != null) {
			user.setValidation(null);
			user.setAdmin(true);
			user.save();
		}
		
		// The world is set up, so start managing async services
        env.lifecycle().manage(calendarService);
	}
	
	private void configureCors(Environment environment) {
        final FilterRegistration.Dynamic cors =
                environment.servlets().addFilter("CORS", CrossOriginFilter.class);

        // Configure CORS parameters
        cors.setInitParameter(CrossOriginFilter.ALLOWED_ORIGINS_PARAM, "*");
        cors.setInitParameter(CrossOriginFilter.ALLOWED_HEADERS_PARAM, "X-Requested-With,Content-Type,Accept,Origin,Authorization");
        cors.setInitParameter(CrossOriginFilter.ALLOWED_METHODS_PARAM, "OPTIONS,GET,PUT,POST,DELETE,HEAD");
        cors.setInitParameter(CrossOriginFilter.ALLOW_CREDENTIALS_PARAM, "true");
        cors.setInitParameter(CrossOriginFilter.ACCESS_CONTROL_ALLOW_CREDENTIALS_HEADER, "true");
        cors.setInitParameter(CrossOriginFilter.ACCESS_CONTROL_ALLOW_ORIGIN_HEADER, "/");

        // Add URL mapping
        cors.addMappingForUrlPatterns(EnumSet.allOf(DispatcherType.class), true, "/*");

    }
}
