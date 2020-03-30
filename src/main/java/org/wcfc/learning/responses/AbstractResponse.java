package org.wcfc.learning.responses;

import javax.ws.rs.core.NewCookie;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.Response.ResponseBuilder;

import org.wcfc.learning.authentication.AuthUtils;
import org.wcfc.learning.common.Error;
import org.wcfc.learning.domain.User;

public class AbstractResponse {

	protected int code;
	protected User user;
	protected Object entity;
	protected String message;
	private NewCookie cookie;
	
	public AbstractResponse() {
		this.message = "n/a";
	}
	
	public AbstractResponse(String message) {
		this.message = message;
	}
	
	public AbstractResponse code(int code) {
		this.code = code;
		return this;
	}
	
	public AbstractResponse cookie(NewCookie cookie) {
		this.cookie = cookie;
		return this;
	}
	
	public AbstractResponse entity(Object entity) {
		this.entity = entity;
		return this;
	}
	
	public AbstractResponse user(User user) {
		this.user = user;
		return this;
	}
	
	public Response build(int code) {
		return Response.status(code).entity(new Error(code, message)).build();
	}
	
	public Response build() {
		ResponseBuilder builder = Response.status(code);
		if (entity != null) {
			builder.entity(entity);
		}
		if (user != null) {
			NewCookie c = AuthUtils.instance().generateCookie(user);
			builder.cookie(c);
		}
		if (cookie != null) {
			builder.cookie(cookie);
		}
		return builder.build();
	}
}
