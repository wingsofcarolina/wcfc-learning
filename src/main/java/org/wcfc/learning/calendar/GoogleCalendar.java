package org.wcfc.learning.calendar;

import com.google.api.client.auth.oauth2.Credential;
import com.google.api.client.extensions.java6.auth.oauth2.AuthorizationCodeInstalledApp;
import com.google.api.client.extensions.jetty.auth.oauth2.LocalServerReceiver;
import com.google.api.client.googleapis.auth.oauth2.GoogleAuthorizationCodeFlow;
import com.google.api.client.googleapis.auth.oauth2.GoogleClientSecrets;
import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.googleapis.json.GoogleJsonResponseException;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.JsonFactory;
import com.google.api.client.json.jackson2.JacksonFactory;
import com.google.api.client.util.DateTime;
import com.google.api.client.util.store.FileDataStoreFactory;
import com.google.api.services.calendar.Calendar;
import com.google.api.services.calendar.CalendarScopes;
import com.google.api.services.calendar.model.Event;
import com.google.api.services.calendar.model.Event.Organizer;
import com.google.api.services.calendar.model.EventDateTime;
import com.google.api.services.calendar.model.Events;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.SocketTimeoutException;
import java.security.GeneralSecurityException;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import org.commonmark.node.Node;
import org.commonmark.parser.Parser;
import org.commonmark.renderer.text.TextContentRenderer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.wcfc.learning.LearningConfiguration;

public class GoogleCalendar {
	private static final Logger LOG = LoggerFactory.getLogger(GoogleCalendar.class);

	private LearningConfiguration config;

	private static GoogleCalendar instance = null;
    private static final String APPLICATION_NAME = "WCFC Learning Center";
    private static final JsonFactory JSON_FACTORY = JacksonFactory.getDefaultInstance();
    private String tokensDirectoryPath;
	// private static final String CALENDARID = "n2u15pg1160f7ro6ucuabo2ntc@group.calendar.google.com";
	private String calendarId;

	/**
     * Global instance of the scopes required by this app.
     * If modifying these scopes, delete your previously saved tokens/ folder.
     */
    @SuppressWarnings("serial")
	static List<String> SCOPES = new ArrayList<String>() {{
		add(CalendarScopes.CALENDAR);
        add(CalendarScopes.CALENDAR_EVENTS);
      }};
    private static final String CREDENTIALS_FILE_PATH = "/credentials.json";
    
    private static Calendar service = null;
    
	public GoogleCalendar(LearningConfiguration config) throws IOException, GeneralSecurityException {
		this.config = config;
		this.tokensDirectoryPath = config.getTokens();
		LOG.info("Tokens in : {}", this.tokensDirectoryPath);
		this.calendarId = config.getCalendarId();
		LOG.info("Calendar sync with : {}", this.calendarId);
		
        // Build a new authorized API client service.
        final NetHttpTransport HTTP_TRANSPORT = GoogleNetHttpTransport.newTrustedTransport();
        service = new Calendar.Builder(HTTP_TRANSPORT, JSON_FACTORY, getCredentials(HTTP_TRANSPORT))
                .setApplicationName(APPLICATION_NAME)
                .build();

        GoogleCalendar.instance = this;
	}
	
	public static GoogleCalendar instance() {
		return instance;
	}
	
	public boolean addEvent(org.wcfc.learning.domain.Event learningEvent) {
		
		long minutesDuration = (long) (learningEvent.getDuration() * 60);
		
		String eventId = learningEvent.getGoogleEventId();
		
		// Clean up the MarkDown before pushing to Google
		Parser parser = Parser.builder().build();
		Node document = parser.parse(learningEvent.getDescription());
		TextContentRenderer renderer = TextContentRenderer.builder().build();
		String description = renderer.render(document) +
				"\n\nWCFC Learning Center Link :\n" + config.getServer() + "/view?eventId=" + learningEvent.getEventId() +
				"\n\nFor full event details go to the Learning Center"; 
		
		// Create the organizer
		Organizer organizer = new Organizer()
				.setDisplayName(learningEvent.getPresenter().getName())
				.setEmail(learningEvent.getPresenter().getEmail());
		
		Event event = new Event()
				.setId(eventId)
			    .setSummary(learningEvent.getTitle())
			    .setDescription(description)
			    .setOrganizer(organizer)
			    .setLocked(true);

		DateTime startDateTime = new DateTime(toEventDateTime(learningEvent.getEventDate()));
		EventDateTime start = new EventDateTime()
		    .setDateTime(startDateTime)
		    .setTimeZone("US/Eastern");
		event.setStart(start);

		DateTime endDateTime = new DateTime(toEventDateTime(learningEvent.getEventDate().plusMinutes(minutesDuration)));
		EventDateTime end = new EventDateTime()
		    .setDateTime(endDateTime)
		    .setTimeZone("US/Eastern");
		event.setEnd(end);
		
		// Since Google sometimes gives weird timeout errors, lets
		// give it more than one shot.
		boolean success = false;
		for (int i = 0; i < 3; i++) {
			try {
				event = service.events().insert(calendarId, event).execute();
				success = true;
			} catch (GoogleJsonResponseException e) {
				switch (e.getStatusCode()) {
				case 409 :
					// We had a conflict, and we don't care so lets just
					// re-ID the event and try again
					learningEvent.renewUUID();
					event.setId(learningEvent.getGoogleEventId());
					break;
				default:
					e.printStackTrace();
					break;
				}
			} catch (SocketTimeoutException e) {
				// Silently (mostly) ignore, and retry
				LOG.debug("Socket timeout exception adding id : " + learningEvent.getEventId());
			} catch (IOException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}
		
		// See if we succeeded in stuffing it into the calendar
		if (success) {
			LOG.info("Added new event to calendar : {}", learningEvent);
		} else {
			LOG.info("Failed to add new event to calendar : {}", learningEvent);
		}

		return success;
	}

	public boolean updateEvent(org.wcfc.learning.domain.Event learningEvent) {
		
		long minutesDuration = (long) (learningEvent.getDuration() * 60);

		String eventId = learningEvent.getGoogleEventId();
		
		// Retrieve the event from the API
		LOG.info("Retrieving : {}", learningEvent);
		Event event;
		try {
			event = service.events().get(calendarId, eventId).execute();
		} catch (IOException e1) {
			// Event was not found, so lets try adding
			return addEvent(learningEvent);
		}
		
		// Else we found it, and can continue the update
		LOG.info("Retrieved  : {}", event);
		
		// Clean up the MarkDown before pushing to Google
		Parser parser = Parser.builder().build();
		Node document = parser.parse(learningEvent.getDescription());
		TextContentRenderer renderer = TextContentRenderer.builder().build();
		String description = renderer.render(document) +
				"\n\nWCFC Learning Center Link :\n" + config.getServer() + "/view?eventId=" + learningEvent.getEventId() +
				"\n\nFor full event details go to the Learning Center"; 
		
		// Make any changes
		event.setSummary(learningEvent.getTitle())
		    .setDescription(description);
		
		DateTime startDateTime = new DateTime(toEventDateTime(learningEvent.getEventDate()));
		EventDateTime start = new EventDateTime()
		    .setDateTime(startDateTime)
		    .setTimeZone("US/Eastern");
		event.setStart(start);

		DateTime endDateTime = new DateTime(toEventDateTime(learningEvent.getEventDate().plusMinutes(minutesDuration)));
		EventDateTime end = new EventDateTime()
		    .setDateTime(endDateTime)
		    .setTimeZone("US/Eastern");
		event.setEnd(end);
		
		// Since Google sometimes gives weird timeout errors, lets
		// give it more than one shot.
		boolean success = false;
		for (int i = 0; i < 3; i++) {
			try {
				service.events().update(calendarId, event.getId(), event).execute();
				success = true;
			} catch (GoogleJsonResponseException e) {
				switch (e.getStatusCode()) {
				case 409 :
					// We had a conflict, and we don't care so lets just
					// re-ID the event and try again
					learningEvent.renewUUID();
					event.setId(learningEvent.getGoogleEventId());
					break;
				default:
					e.printStackTrace();
					break;
				}
			} catch (SocketTimeoutException e) {
				// Silently (mostly) ignore, and retry
				LOG.debug("Socket timeout exception updating id : " + learningEvent.getEventId());
			} catch (IOException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}
		
		// See if we succeeded in stuffing it into the calendar
		if (success) {
			LOG.info("Added new event to calendar : {}", learningEvent);
		} else {
			LOG.info("Failed to add new event to calendar : {}", learningEvent);
		}
		
		return success;
	}
	
	private String toEventDateTime(LocalDateTime ldt) {
		ZonedDateTime ldtZoned = ldt.atZone(ZoneId.of("US/Eastern"));
		ZonedDateTime utcZoned = ldtZoned.withZoneSameInstant(ZoneId.of("UTC"));
		return DateTimeFormatter.ISO_LOCAL_DATE_TIME.format(utcZoned);
	}

	public void deleteEvent(org.wcfc.learning.domain.Event learningEvent) {
		String eventId = learningEvent.getUUID().replace("-", "");
		LOG.info("Deleting : {}", eventId);
		try {
			service.events().delete(calendarId, eventId).execute();
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		LOG.info("Deleted existing event from calendar : {}", learningEvent);
	}
	
	public boolean missing(org.wcfc.learning.domain.Event learningEvent) throws IOException {
		Event event = getEvent(learningEvent.getUUID());
		return (event == null);
	}
	
	public Event getEvent(String uuid) {
		Event event = null;
		String eventId = uuid.replace("-", "");

		try {
			event = service.events().get(calendarId, eventId).execute();
			LOG.info("Found : {}", event);
		} catch (IOException e) {
			// A 404 exception means the event just isn't there, no worries.
		}
		return event;
	}
	
    public void report() throws GeneralSecurityException, IOException {
    	LOG.info("Existing Events =====================================");
        // List the next 10 events from the primary calendar.
        DateTime now = new DateTime(System.currentTimeMillis());
        Events events = service.events().list(calendarId)
                .setMaxResults(10)
                .setTimeMin(now)
                .setOrderBy("startTime")
                .setSingleEvents(true)
                .execute();
        List<Event> items = events.getItems();
        if (items.isEmpty()) {
        	LOG.info("No upcoming events found.");
        } else {
            for (Event event : items) {
                DateTime start = event.getStart().getDateTime();
                if (start == null) {
                    start = event.getStart().getDate();
                }
                LOG.info("{} ({}) - {}", event.getSummary(), start, event.getId());
            }
        }
        LOG.info("=====================================================");
    }

    /**
     * Creates an authorized Credential object.
     * @param HTTP_TRANSPORT The network HTTP Transport.
     * @return An authorized Credential object.
     * @throws IOException If the credentials.json file cannot be found.
     */
    private Credential getCredentials(final NetHttpTransport HTTP_TRANSPORT) throws IOException {
        // Load client secrets.
        InputStream in = GoogleCalendar.class.getResourceAsStream(CREDENTIALS_FILE_PATH);
        if (in == null) {
            throw new FileNotFoundException("Resource not found: " + CREDENTIALS_FILE_PATH);
        }
        GoogleClientSecrets clientSecrets = GoogleClientSecrets.load(JSON_FACTORY, new InputStreamReader(in));

        // Build flow and trigger user authorization request.
        GoogleAuthorizationCodeFlow flow = new GoogleAuthorizationCodeFlow.Builder(
                HTTP_TRANSPORT, JSON_FACTORY, clientSecrets, SCOPES)
                .setDataStoreFactory(new FileDataStoreFactory(new java.io.File(tokensDirectoryPath)))
                .setAccessType("offline")
                .build();
        LocalServerReceiver receiver = new LocalServerReceiver.Builder().setPort(8888).build();
        return new AuthorizationCodeInstalledApp(flow, receiver).authorize("user");
    }
}
