package com.dv16888.www.entity;

import javax.annotation.Generated;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
public class Session {
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private int id;
	private String customerid;
	private String channelId;
	private String aeskeys;
	private Boolean access = true;
	private Boolean kicked = false;
}
