package org.wcfc.learning.domain;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.UUID;

import org.bson.types.ObjectId;
import org.mongodb.morphia.annotations.Id;
import org.mongodb.morphia.annotations.PostLoad;
import org.mongodb.morphia.annotations.Reference;
import org.wcfc.learning.domain.dao.EventDAO;
import org.wcfc.learning.domain.persistence.Persistence;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonInclude(JsonInclude.Include.NON_NULL)

public class Event {
	@Id
	@JsonIgnore
	private ObjectId id;
	@JsonProperty private Long eventId;
	@Reference
	@JsonProperty private User presenter;
	@JsonProperty private String title;
	@JsonProperty private String description;
	@JsonProperty private Float duration;
	@JsonProperty private String join;
	@JsonProperty private Date createdDate = new Date();
	@JsonProperty private LocalDateTime eventDate;
	@JsonProperty private String payment;
	@JsonProperty private String notes = null;
	@JsonProperty private String uuid;
	
	public static String ID_KEY = "event";

	public Event() {}

	public Event(User presenter, String title, String description, LocalDateTime eventDate, Float duration, String join, String payment) {
		super();
		this.presenter = presenter;
		this.title = title;
		this.description = description;
		this.eventDate = eventDate;
		this.duration = duration;
		this.join = join;
		this.payment = payment;
		this.eventId = Persistence.instance().getID(ID_KEY, 1000);
		this.uuid = UUID.randomUUID().toString();
	}
	
	public Long getEventId() {
		if (uuid == null) {
			// TODO : Remove the following 2 lines after the migration has been performed
			uuid = UUID.randomUUID().toString();
			this.save();
		}
		return eventId;
	}

	public String getUUID() {
		if (uuid == null) {
			// TODO : Remove the following 2 lines after the migration has been performed
			uuid = UUID.randomUUID().toString();
			this.save();
		}
		return uuid;
	}
	
	public void setEventId(Long eventId) {
		this.eventId = eventId;
	}

	public User getPresenter() {
		return presenter;
	}

	public void setPresenter(User presenter) {
		this.presenter = presenter;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public Float getDuration() {
		return duration;
	}

	public void setDuration(Float duration) {
		this.duration = duration;
	}

	public String getJoin() {
		return join;
	}

	public void setJoin(String join) {
		this.join = join;
	}

	public Date getCreatedDate() {
		return createdDate;
	}

	public void setCreatedDate(Date createdDate) {
		this.createdDate = createdDate;
	}

	public LocalDateTime getEventDate() {
		return eventDate;
	}

	public void setEventDate(LocalDateTime eventDate) {
		this.eventDate = eventDate;
	}

	public String getPayment() {
		return payment;
	}

	public void setPayment(String payment) {
		this.payment = payment;
	}

	public String getNotes() {
		return notes;
	}

	public void setNotes(String notes) {
		this.notes = notes;
	}

	@JsonProperty
	public boolean inTheFuture() {
		LocalDateTime now = LocalDateTime.now();
		return eventDate.isAfter(now);
	}
	
	@Override
	public String toString() {
		return "Event [eventId=" + eventId + ", presenter=" + presenter.getName() + ", title=" + title + ", eventDate="
				+ eventDate + ", uuid=" + uuid + "]";
	}

	/*
	 * Database Management Functionality
	 */
	public static long count() {
		EventDAO questionDao = (EventDAO) Persistence.instance().get(Event.class);
		return questionDao.count();
	}
	
	public static void drop() {
		EventDAO questionDao = (EventDAO) Persistence.instance().get(Event.class);
		questionDao.drop();
	}
	
	public static List<Event> getAllEvents() {
		EventDAO questionDao = (EventDAO) Persistence.instance().get(Event.class);
		return questionDao.getAllEvents();
	}

	public static List<Event> getAllEventsReverse() {
		EventDAO questionDao = (EventDAO) Persistence.instance().get(Event.class);
		return questionDao.getAllEventsReverse();
	}

	public static List<Event> getEventsLimited(int skip, int count) {
		EventDAO questionDao = (EventDAO) Persistence.instance().get(Event.class);
		return questionDao.getEventsLimited(skip, count);
	}
	
	public static Event getByEventId(Long id) {
		EventDAO questionDao = (EventDAO) Persistence.instance().get(Event.class);
		return questionDao.getByEventId(id);
	}

	@SuppressWarnings("unchecked")
	public void save() {
		Persistence.instance().get(Event.class).save(this);
	}
	
	@SuppressWarnings("unchecked")
	public void delete() {
		Persistence.instance().get(Event.class).delete(this);
	}
}
