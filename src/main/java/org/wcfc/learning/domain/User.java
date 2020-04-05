package org.wcfc.learning.domain;

import java.util.Date;
import java.util.List;
import java.util.UUID;

import org.bson.types.ObjectId;
import org.mongodb.morphia.annotations.Id;
import org.wcfc.learning.domain.dao.UserDAO;
import org.wcfc.learning.domain.persistence.Persistence;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;

@JsonInclude(JsonInclude.Include.NON_NULL)

public class User {
    @Id
	@JsonIgnore
    private ObjectId id;
	private String userId;
	private String name;
	private String email;
	@JsonIgnore
	private String password;
	private Date created;
	private Boolean admin = false;
	private Boolean anonymous = false;
	@JsonIgnore
	private String validation;

	// Default empty constructor needed for database
	public User() {}
	
	public User(String email) {
		this.userId = UUID.randomUUID().toString();
		this.email = email;
		this.created = new Date();
	}
	public User(String email, String hashedPw) {
		this(email);
		this.password = hashedPw;
	}
	
	public Boolean isAdmin() {
		return admin;
	}

	public void setAdmin(Boolean admin) {
		this.admin = admin;
	}

	@JsonProperty
	public boolean isValidated() {
		return (validation == null);
	}
	
	public static User anonymous() {
		User user = new User("anonymous@nowhere.org");
		user.setName("Anonymous");
		user.setAnonymous(true);
		return user;
	}

	public static User anonymous(String userId) {
		User user = anonymous();
		user.setUserId(userId);
		return user;
	}
	
	public Boolean isAnonymous() {
		return getAnonymous();
	}
	
	public Boolean getAnonymous() {
		return anonymous;
	}

	public void setAnonymous(Boolean anonymous) {
		this.anonymous = anonymous;
	}

	protected void setUserId(String userId) {
		this.userId = userId;
	}
	
	public String getUserId() {
		return userId;
	}
	public String getEmail() {
		return email;
	}
	public String getName() {
		return name;
	}
	public void setName(String fullname) {
		this.name = fullname;
	}
	public Date getCreated() {
		return created;
	}
	public void setCreated(Date created) {
		this.created = created;
	}
	public String getPassword() {
		return password;
	}
	public void setPassword(String hashed_password) {
		this.password = hashed_password;
	}
	public String getValidation() {
		return validation;
	}
	public void setValidation(String validation) {
		this.validation = validation;
	}

	@Override
	public String toString() {
		return "User [name=" + name + ", userId=" + userId + ", email=" + email 
				+ ", created=" + created + "]";
	}

	/*
	 * Database Management Functionality
	 */
	public static User getWithClaims(Jws<Claims> claims) {
		User user = null;
		String userId = (String)claims.getBody().get("userId");
		if (userId != null) {
			user = getByUserId(userId);
		}
		return user;
	}

	public static List<User> getAllUsers() {
		UserDAO userDao = (UserDAO) Persistence.instance().get(User.class);
		return userDao.getAllUsers();
	}
	
	public static User getByUserId(String userId) {
		UserDAO userDao = (UserDAO) Persistence.instance().get(User.class);
		return userDao.getByUserId(userId);
	}

	public static User getByVerificationId(String uuid) {
		UserDAO userDao = (UserDAO) Persistence.instance().get(User.class);
		return userDao.getByVerificationId(uuid);
	}
	
	public static User getByEmail(String email) {
		UserDAO userDao = (UserDAO) Persistence.instance().get(User.class);
		return userDao.getByEmail(email);
	}
	
	@SuppressWarnings("unchecked")
	public void save() {
		Persistence.instance().get(User.class).save(this);
	}
	
	@SuppressWarnings("unchecked")
	public void delete() {
		Persistence.instance().get(User.class).delete(this);
	}
}
