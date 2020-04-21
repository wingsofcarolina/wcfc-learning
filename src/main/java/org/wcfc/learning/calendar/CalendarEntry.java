package org.wcfc.learning.calendar;

import org.wcfc.learning.domain.Event;

public class CalendarEntry {
	public enum Action { ADD, UPDATE, DELETE };

	private Action action;
	private Event event;
	
	public CalendarEntry(Action action, Event event) {
		super();
		this.action = action;
		this.event = event;
	}

	public Action getAction() {
		return action;
	}

	public Event getEvent() {
		return event;
	}

	@Override
	public String toString() {
		return "CalendarEntry [action=" + action + ", event=" + event + "]";
	}
}
