package org.wcfc.learning.resources;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TimeZone;
import java.util.jar.Attributes;
import java.util.jar.JarFile;
import java.util.jar.Manifest;
import javax.ws.rs.Consumes;
import javax.ws.rs.CookieParam;
import javax.ws.rs.DELETE;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Cookie;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.text.StringEscapeUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.wcfc.learning.LearningConfiguration;
import org.wcfc.learning.authentication.AuthUtils;
import org.wcfc.learning.authentication.AuthenticationException;
import org.wcfc.learning.domain.Idea;
import org.wcfc.learning.domain.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;

/**
 * @author dwight
 *
 */
@Path("/idea/")	// Note that this is actually accessed as /api due to the setUrPattern() call in OralService
public class IdeaResource {
	private static final Logger LOG = LoggerFactory.getLogger(IdeaResource.class);
	private static LearningConfiguration config;
	private SimpleDateFormat dateFormatGmt;
	private VoteCache voteCache;

	@SuppressWarnings("static-access")
	public IdeaResource(LearningConfiguration config) throws IOException {
		this.config = config;
		
		// Get the startup date/time format in GMT
		dateFormatGmt = new SimpleDateFormat("yyyy-MMM-dd HH:mm:ss");
		dateFormatGmt.setTimeZone(TimeZone.getTimeZone("GMT"));
		
		voteCache = new VoteCache();
	}
	
	@GET
	@Path("all")
	@Produces("application/json")
	public Response ideas() {
		List<Idea> ideas = Idea.getAllIdeas();
		
		return Response.ok().entity(ideas).build();
	}

	@GET
	@Path("{id}")
	@Produces("application/json")
	public Response getIdeaById(@PathParam("id") Long id) {
		Idea idea = Idea.getByIdeaId(id);
		if (idea != null) {
			return Response.ok().entity(idea).build();
		} else {
			return Response.status(404).build();
		}
	}

	@POST
	@Path("add")
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response addIdea(@CookieParam("wcfc.learning.token") Cookie cookie, Map<String, String> request
			) throws AuthenticationException  {
		Jws<Claims> claims = AuthUtils.instance().validateCookie(cookie);
		User user = User.getWithClaims(claims);
		
		String description = request.get("description"); 
		Idea idea = new Idea(user, StringEscapeUtils.escapeHtml4(description));
		idea.save();
		
		Slack.instance().sendMessage("Idea ID " + idea.getIdeaId() + " added by " + user.getEmail());
		
		return Response.ok().entity(idea).build();
	}
	
	@POST
	@Path("update/{id}")
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response updateIdea(@CookieParam("wcfc.learning.token") Cookie cookie,
			@PathParam("id") Long id,
			Map<String, String> request) throws AuthenticationException {
		Jws<Claims> claims = AuthUtils.instance().validateCookie(cookie);
		@SuppressWarnings("unused")
		User user = User.getWithClaims(claims);
		
		String description = request.get("description"); 
		String notes = request.get("notes"); 

		Idea idea = Idea.getByIdeaId(id);
		idea.setDescription(description);
		idea.setNotes(notes);
		idea.save();
		
		Slack.instance().sendMessage("Idea ID " + idea.getIdeaId() + " updated by " + user.getEmail());

		return Response.ok().entity(idea).build();
	}

	@DELETE
	@Path("{id}")
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response deleteIdea(@CookieParam("wcfc.learning.token") Cookie cookie,
			@PathParam("id") Long id) throws AuthenticationException {
		Jws<Claims> claims = AuthUtils.instance().validateCookie(cookie);
		@SuppressWarnings("unused")
		User user = User.getWithClaims(claims);
		
		Idea idea = Idea.getByIdeaId(id);
		idea.delete();

		Slack.instance().sendMessage("Idea ID " + idea.getIdeaId() + " deleted by " + user.getEmail());

		return Response.ok().entity(idea).build();
	}

	@POST
	@Path("vote/{id}")
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response voteForIdea(@CookieParam("wcfc.learning.token") Cookie cookie,
			@PathParam("id") Long ideaId,
			Map<String, String> request) throws AuthenticationException {
		Jws<Claims> claims = AuthUtils.instance().validateCookie(cookie);
		
		Idea idea = null;
		
		@SuppressWarnings("unused")
		User user = User.getWithClaims(claims);

		if (voteCache.addVote(ideaId, user.getUserId())) {
			idea = Idea.getByIdeaId(ideaId);
			idea.incrementVote();
			idea.save();

			Slack.instance().sendMessage("Idea ID " + idea.getIdeaId() + " upvoted by " + user.getEmail());
		}

		return Response.ok().entity(idea).build();
	}

	@POST
	@Path("search")
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response searchIdeas(Map<String, String> request) throws Exception {
		
		String search = request.get("search");
		Set<Idea> ideas = new HashSet<Idea>();
		if (search != null && !search.isEmpty()) {
			List<Idea> candidates = Idea.getAllIdeas();
			
			for (Idea idea : candidates) {
				if (compareCase(idea.getDescription(), search, false)) {
					ideas.add(idea);
				}
			}
		}

		if (ideas.size() == 0) {
			return Response.status(404).build();
		} else {
			List<Idea> list = new ArrayList<Idea>();
			list.addAll(ideas);
			return Response.ok().entity(list).build();
		}
	}
	
	private boolean compareCase(String target, String search, boolean caseSensitive) {
		if (!caseSensitive) {
			if (StringUtils.containsIgnoreCase(target, search)) {
				return true;
			}
		} else if (target.contains(search)) {
			return true;
		}
		return false;
	}

	public static Map<String, String> getBuildMetadata() {
		Map<String, String> version = new HashMap<String, String>();
		
		if (config.getMode().equals("DEV")) {
            version.put("version", "DEV");
            version.put("build", "DEV");
            return version;
		} else {
		    Enumeration<URL> resEnum;
		    try {
		        resEnum = IdeaResource.class.getClassLoader().getResources(JarFile.MANIFEST_NAME);
		        while (resEnum.hasMoreElements()) {
		            URL url = resEnum.nextElement();
		            InputStream is = url.openStream();
		            if (is != null) {
		                Manifest manifest = new Manifest(is);
		                Attributes mainAttribs = manifest.getMainAttributes();
		                version.put("version", mainAttribs.getValue("Git-Build-Version"));
		                version.put("build", mainAttribs.getValue("Git-Commit-Id"));
		                if (version != null) {
		                    return version;
		                }
		            }
		        }
		    } catch (IOException e1) {
		        // Silently ignore wrong manifests on classpath?
		    	LOG.info("IOException during manifest retrieval : {}", e1);
		    }
		    return null; 
		}
	}
	
	class VoteCache {
		Map<Long,List<VoteEntry>> voteCache = new HashMap<Long,List<VoteEntry>>();
		
		protected boolean addVote(Long ideaId, String userId) {
			List<VoteEntry> voterList = voteCache.get(ideaId);
			if (voterList == null) {
				voterList = new ArrayList<VoteEntry>();
				voteCache.put(ideaId, voterList);
			}
			
			boolean voterFound = voterFound(voterList, userId);
			
			if ( ! voterFound) {
				VoteEntry ve = new VoteEntry(userId);
				voterList.add(ve);
			}
			
			return !voterFound;
		}

		private boolean voterFound(List<VoteEntry> voterList, String userId) {
			boolean voterFound = false;
			for (VoteEntry ve : voterList) {
				if (userId.equals(ve.getUserId())) {
					voterFound = true;
				}
			}
			return voterFound;
		}
		
	}
		
	class VoteEntry {
		private String userId;
		private LocalDateTime votedTime;

		public VoteEntry(String userId) {
			this.userId = userId;
			this.votedTime = LocalDateTime.now();
		}

		public String getUserId() {
			return userId;
		}

		public LocalDateTime getVotedTime() {
			return votedTime;
		}
	}
}
