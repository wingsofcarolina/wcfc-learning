package org.wcfc.learning.domain;

import java.util.Date;
import java.util.List;
import java.util.UUID;

import org.bson.types.ObjectId;
import org.mongodb.morphia.annotations.Id;
import org.mongodb.morphia.annotations.Reference;
import org.wcfc.learning.domain.dao.ResetRequestDAO;
import org.wcfc.learning.domain.persistence.Persistence;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonInclude(JsonInclude.Include.NON_NULL)

public class ResetRequest {
	@Id
	@JsonIgnore
	private ObjectId id;
	@JsonProperty private String requestId;
	@Reference
	@JsonProperty private User user;
	@JsonProperty private Date createdDate = new Date();
	
	public static String ID_KEY = "reset";

	public ResetRequest() {
	}

	public ResetRequest(User user) {
		super();
		this.user = user;
		this.requestId = UUID.randomUUID().toString();
	}
	
	public String getRequestId() {
		return requestId;
	}

	public User getUser() {
		return user;
	}
	
	public String getUserId() {
		return user.getUserId();
	}

	public Date getCreatedDate() {
		return createdDate;
	}

	/*
	 * Database Management Functionality
	 */
	public static long count() {
		ResetRequestDAO resetRequestDao = (ResetRequestDAO) Persistence.instance().get(ResetRequest.class);
		return resetRequestDao.count();
	}
	
	public static void drop() {
		ResetRequestDAO resetRequestDao = (ResetRequestDAO) Persistence.instance().get(ResetRequest.class);
		resetRequestDao.drop();
	}
	
	public static List<ResetRequest> getAllResetRequests() {
		ResetRequestDAO resetRequestDao = (ResetRequestDAO) Persistence.instance().get(ResetRequest.class);
		return resetRequestDao.getAllResetRequests();
	}

	public static ResetRequest getByRequestId(String requestId) {
		ResetRequestDAO resetRequestDao = (ResetRequestDAO) Persistence.instance().get(ResetRequest.class);
		return resetRequestDao.getByRequestId(requestId);
	}

	@SuppressWarnings("unchecked")
	public void save() {
		Persistence.instance().get(ResetRequest.class).save(this);
	}
	
	@SuppressWarnings("unchecked")
	public void delete() {
		Persistence.instance().get(ResetRequest.class).delete(this);
	}
}
