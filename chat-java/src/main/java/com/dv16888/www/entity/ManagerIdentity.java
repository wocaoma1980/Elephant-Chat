package com.dv16888.www.entity;

import javax.persistence.Entity;
import javax.persistence.Id;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
public class ManagerIdentity {
	@Id
	private int id;
	private String channel;
	private String lang;
	
	

}
