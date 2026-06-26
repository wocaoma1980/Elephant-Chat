package com.dv16888.www.dto;

import java.util.ArrayList;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AllNeturalClient {
	private List<String> allList = new ArrayList<>();
}
