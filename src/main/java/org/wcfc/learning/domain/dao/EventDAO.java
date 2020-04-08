package org.wcfc.learning.domain.dao;
import java.util.List;

import org.bson.types.ObjectId;
import org.mongodb.morphia.Datastore;
import org.mongodb.morphia.dao.BasicDAO;
import org.mongodb.morphia.query.FindOptions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.wcfc.learning.domain.Event;

public class EventDAO extends BasicDAO<Event, ObjectId> {
	@SuppressWarnings("unused")
	private static final Logger LOG = LoggerFactory.getLogger(EventDAO.class);

	public EventDAO(Datastore ds) {
		super(Event.class, ds);
	}

	public long count() {
		long result = getDatastore().find(Event.class).count();
		return result;
	}

	public List<Event> getAllEvents() {
		List<Event> result = getDatastore().find(Event.class).order("eventDate").asList();
		return result;
	}
	
	public List<Event> getAllEventsReverse() {
		List<Event> result = getDatastore().find(Event.class).order("-eventDate").asList();
		return result;
	}
	
	public List<Event> getEventsLimited(int skip, int count) {
		List<Event> result = getDatastore().find(Event.class).order("eventId").asList(new FindOptions().skip(skip).limit(10));
		return result;
	}
	
	public Event getByEventId(Long eventId) {
		List<Event> result = getDatastore().find(Event.class).filter("eventId = ", eventId).order("eventId").asList();
		if (result.size() > 0) {
			return result.get(0);
		} else {
			return null;
		}
	}
	
	public void drop() {
		getDatastore().getCollection(Event.class).drop();
	}
}
