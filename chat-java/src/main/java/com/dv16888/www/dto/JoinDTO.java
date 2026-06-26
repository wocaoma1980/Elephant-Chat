package com.dv16888.www.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class JoinDTO {
	private String userid;
	private String jointype;
	private String real_name;
	private String ip;
	private String phonenumber;
	private String username;
	private String realname;
}

