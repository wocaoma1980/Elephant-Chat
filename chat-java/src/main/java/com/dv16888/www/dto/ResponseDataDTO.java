package com.dv16888.www.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ResponseDataDTO {
private String clientid;
	
	private String httpstatus;
	
	private String messagecode;
	
	private String message;
	
	private String solution;
	
	private String error;
	
	private String data;
	
//	private byte[] obj;
	
	private String accesstoken;
	
	private String apiname;
}

