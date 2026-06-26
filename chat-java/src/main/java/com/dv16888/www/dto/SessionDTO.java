package com.dv16888.www.dto;

import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SessionDTO {
	
	private String customerid;
	private String aestoken; // channelId: aeskey
	
}
