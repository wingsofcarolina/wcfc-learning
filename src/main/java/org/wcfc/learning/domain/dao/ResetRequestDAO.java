package org.wcfc.learning.domain.dao;
import java.util.List;

import org.bson.types.ObjectId;
import org.mongodb.morphia.Datastore;
import org.mongodb.morphia.dao.BasicDAO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.wcfc.learning.domain.ResetRequest;

public class ResetRequestDAO extends BasicDAO<ResetRequest, ObjectId> {
	@SuppressWarnings("unused")
	private static final Logger LOG = LoggerFactory.getLogger(ResetRequestDAO.class);

	public ResetRequestDAO(Datastore ds) {
		super(ResetRequest.class, ds);
	}

	public long count() {
		long result = getDatastore().find(ResetRequest.class).count();
		return result;
	}

	public List<ResetRequest> getAllResetRequests() {
		List<ResetRequest> result = getDatastore().find(ResetRequest.class).order("requestId").asList();
		return result;
	}

	public ResetRequest getByRequestId(String requestId) {
		List<ResetRequest> result = getDatastore().find(ResetRequest.class).filter("requestId = ", requestId).order("requestId").asList();
		if (result.size() > 0) {
			return result.get(0);
		} else {
			return null;
		}
	}
	
	public void drop() {
		getDatastore().getCollection(ResetRequest.class).drop();
	}
}
