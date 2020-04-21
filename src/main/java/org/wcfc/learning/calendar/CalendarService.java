package org.wcfc.learning.calendar;

import java.util.concurrent.LinkedBlockingQueue;

import javax.ws.rs.core.Response;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.wcfc.learning.domain.Event;
import org.wcfc.learning.resources.Slack;

import io.dropwizard.lifecycle.Managed;

public class CalendarService implements Managed {
	private static final Logger LOG = LoggerFactory.getLogger(CalendarService.class);

    private LinkedBlockingQueue<CalendarEntry> queue = new LinkedBlockingQueue<CalendarEntry>();
    private boolean isRunning = false;

	private EventProcess process;
	private Thread processThread;

	private GoogleCalendar calendar;

	public CalendarService(GoogleCalendar calendar) {
		this.calendar = calendar;
	}

	@Override
	public void start() throws Exception {
		isRunning = true;
		LOG.info("CalendarService is running ......");
		
		// Kick off the queue processing thread.
        process = new EventProcess();
        processThread = new Thread(process, "EventProcess-thread");
        processThread.start();
	}

	@Override
	public void stop() throws Exception {
        isRunning = false;
        processThread.interrupt();
	}

	public void addEvent(Event event) {
		queue.add(new CalendarEntry(CalendarEntry.Action.ADD, event));
	}
	
	public void updateEvent(Event event) {
		queue.add(new CalendarEntry(CalendarEntry.Action.UPDATE, event));
	}
	
	public void deleteEvent(Event event) {
		queue.add(new CalendarEntry(CalendarEntry.Action.DELETE, event));
	}
	
	class EventProcess implements Runnable {
		@Override
		public void run() {
			LOG.info("EventProcess is running ...... waiting .......");

			while (isRunning) {
				CalendarEntry ce = null;
				try {
					ce = queue.take();
					LOG.info("Dequeued : {}", ce);
					
					Event event = ce.getEvent();
					
					switch (ce.getAction()) {
					case ADD :
						if (calendar.addEvent(event) == true) {
							Slack.instance().sendMessage("Google calendar event for ID " + event.getEventId() + " successfully added");
						} else {
							Slack.instance().sendMessage("Google calendar event for ID " + event.getEventId() + " FAILED to add");
						}
						break;
					case UPDATE :
						if (calendar.updateEvent(event) == true) {
							Slack.instance().sendMessage("Google calendar event for ID " + event.getEventId() + " successfully updated");
						} else {
							Slack.instance().sendMessage("Google calendar event for ID " + event.getEventId() + " FAILED to update");
						}
						break;
					case DELETE :
						calendar.deleteEvent(event);
						break;
					default :
						LOG.debug("Unknown action found in EventProcess thread");
					}
				} catch (InterruptedException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
			}
		}

		public void stop() {
			LOG.debug("Stopping EventProcess cleanly ..... ");
			isRunning = false;
			processThread.interrupt();
		}

	}
}
