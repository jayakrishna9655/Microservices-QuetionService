package com.jai.question_service.model;

import jakarta.persistence.Entity;

@Entity
public class Response {
    public Response() {
		super();
		// TODO Auto-generated constructor stub
	}
	public Integer getId() {
		return id;
	}
	public void setId(Integer id) {
		this.id = id;
	}
	public String getResponse() {
		return response;
	}
	public void setResponse(String response) {
		this.response = response;
	}
	private Integer id;
    private String response;
}
