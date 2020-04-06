package org.wcfc.learning.domain;

import java.util.Date;
import java.util.List;

import org.bson.types.ObjectId;
import org.mongodb.morphia.annotations.Id;
import org.mongodb.morphia.annotations.Reference;
import org.wcfc.learning.domain.dao.IdeaDAO;
import org.wcfc.learning.domain.persistence.Persistence;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonInclude(JsonInclude.Include.NON_NULL)

public class Idea {
	@Id
	@JsonIgnore
	private ObjectId id;
	@JsonProperty private Long ideaId;
	@Reference
	@JsonProperty private User author;
	@JsonProperty private String description;
	@JsonProperty private String notes;
	@JsonProperty private Date createdDate = new Date();
	@JsonProperty private int upvotes;
	
	public static String ID_KEY = "idea";

	public Idea() {
	}

	public Idea(User author, String description) {
		super();
		this.author = author;
		this.description = description;
		this.upvotes = 0;
		this.ideaId = Persistence.instance().getID(ID_KEY, 1000);
	}

	public Long getIdeaId() {
		return ideaId;
	}

	public void setIdeaId(Long ideaId) {
		this.ideaId = ideaId;
	}

	public User getAuthor() {
		return author;
	}

	public void setAuthor(User author) {
		this.author = author;
	}

	public void setCreatedDate(Date createdDate) {
		this.createdDate = createdDate;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public String getNotes() {
		return notes;
	}

	public void setNotes(String notes) {
		this.notes = notes;
	}

	public Date getCreatedDate() {
		return createdDate;
	}

	public int getUpvotes() {
		return upvotes;
	}

	public void incrementVote() {
		upvotes++;
	}

	/*
	 * Database Management Functionality
	 */
	public static long count() {
		IdeaDAO ideaDao = (IdeaDAO) Persistence.instance().get(Idea.class);
		return ideaDao.count();
	}
	
	public static void drop() {
		IdeaDAO ideaDao = (IdeaDAO) Persistence.instance().get(Idea.class);
		ideaDao.drop();
	}
	
	public static List<Idea> getAllIdeas() {
		IdeaDAO ideaDao = (IdeaDAO) Persistence.instance().get(Idea.class);
		return ideaDao.getAllIdeas();
	}

	public static Idea getByIdeaId(Long id) {
		IdeaDAO ideaDao = (IdeaDAO) Persistence.instance().get(Idea.class);
		return ideaDao.getByIdeaId(id);
	}

	@SuppressWarnings("unchecked")
	public void save() {
		Persistence.instance().get(Idea.class).save(this);
	}
	
	@SuppressWarnings("unchecked")
	public void delete() {
		Persistence.instance().get(Idea.class).delete(this);
	}
}
