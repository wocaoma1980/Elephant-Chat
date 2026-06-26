package com.dv16888.www.entity;

import java.util.UUID;

import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "chat_logindevices")
public class LoginDevice {
	@Id
	private String deviceuuid;
	@ManyToOne
	private Customerservice customerservice;
	private Boolean activate;
	private String Ip;
//	private String deviceId;
}
