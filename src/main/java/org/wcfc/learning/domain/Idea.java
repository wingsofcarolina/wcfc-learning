package org.wcfc.learning.domain;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

import org.bson.types.ObjectId;
import org.mongodb.morphia.annotations.Id;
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
	@JsonProperty private User owner;
	@JsonProperty private String description;
	@JsonProperty private Date createdDate = new Date();
	
	public static String ID_KEY = "idea";

	public Idea() {
	}

	public Idea(User owner, String description) {
		super();
		this.owner = owner;
		this.description = description;
		this.ideaId = Persistence.instance().getID(ID_KEY, 1000);
	}

	public ObjectId getId() {
		return id;
	}

	public void setId(ObjectId id) {
		this.id = id;
	}

	public Long getIdeaId() {
		return ideaId;
	}

	public void setIdeaId(Long ideaId) {
		this.ideaId = ideaId;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public User getOwner() {
		return owner;
	}

	public Date getCreatedDate() {
		return createdDate;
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
