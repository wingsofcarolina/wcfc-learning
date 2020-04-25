package org.wcfc.learning.domain.dao;
import java.util.List;

import org.bson.types.ObjectId;
import org.mongodb.morphia.Datastore;
import org.mongodb.morphia.dao.BasicDAO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.wcfc.learning.domain.User;
import org.wcfc.learning.domain.UserStat;


public class UserStatDAO extends BasicDAO<UserStat, ObjectId> {
	@SuppressWarnings("unused")
	private static final Logger LOG = LoggerFactory.getLogger(UserStatDAO.class);

	public UserStatDAO(Datastore ds) {
		super(UserStat.class, ds);
	}

	public List<UserStat> getAllUserStats() {
		List<UserStat> result = getDatastore().find(UserStat.class).asList();
		return result;
	}
}
