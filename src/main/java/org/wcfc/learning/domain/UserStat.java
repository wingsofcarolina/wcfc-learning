package org.wcfc.learning.domain;

import java.util.Date;
import java.util.List;
import java.util.UUID;

import org.bson.types.ObjectId;
import org.mongodb.morphia.annotations.Id;
import org.wcfc.learning.domain.dao.UserStatDAO;
import org.wcfc.learning.domain.persistence.Persistence;

import com.fasterxml.jackson.annotation.JsonIgnore;

public class UserStat {
	
    @Id
	@JsonIgnore
    private ObjectId id;
	private Date seen;
    private String statId;
	private String userAgent;

	public UserStat(String userAgent) {
		this.userAgent = userAgent;
		this.seen = new Date();
		this.statId = UUID.randomUUID().toString();
	}

	public Date getSeen() {
		return seen;
	}
	
	public String getStatId() {
		return statId;
	}

	public String getUserAgent() {
		return userAgent;
	}

	public static List<UserStat> getAllUserStats() {
		UserStatDAO userStatDao = (UserStatDAO) Persistence.instance().get(UserStat.class);
		return userStatDao.getAllUserStats();
	}

	@SuppressWarnings("unchecked")
	public void save() {
		Persistence.instance().get(UserStat.class).save(this);
	}
}
