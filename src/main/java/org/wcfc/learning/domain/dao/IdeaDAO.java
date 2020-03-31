package org.wcfc.learning.domain.dao;
import java.util.List;

import org.bson.types.ObjectId;
import org.mongodb.morphia.Datastore;
import org.mongodb.morphia.dao.BasicDAO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.wcfc.learning.domain.Idea;

public class IdeaDAO extends BasicDAO<Idea, ObjectId> {
	@SuppressWarnings("unused")
	private static final Logger LOG = LoggerFactory.getLogger(IdeaDAO.class);

	public IdeaDAO(Datastore ds) {
		super(Idea.class, ds);
	}

	public long count() {
		long result = getDatastore().find(Idea.class).count();
		return result;
	}

	public List<Idea> getAllIdeas() {
		List<Idea> result = getDatastore().find(Idea.class).order("ideaId").asList();
		return result;
	}

	public Idea getByIdeaId(Long ideaId) {
		List<Idea> result = getDatastore().find(Idea.class).filter("ideaId = ", ideaId).order("ideaId").asList();
		if (result.size() > 0) {
			return result.get(0);
		} else {
			return null;
		}
	}
	
	public void drop() {
		getDatastore().getCollection(Idea.class).drop();
	}
}
