package com.dv16888.www.dto;

import java.util.HashMap;
import java.util.Map;

import org.springframework.lang.Nullable;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class NicknameDTO {
	private Map<String, String> nicknameMap = new HashMap<>();
	@Nullable
	private String strnickname = "";
	private String deviceid;
	private Integer countval = 1;

}
