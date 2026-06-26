package com.dv16888.www.dto;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor

public class SentListIdsDTO {
	private Set<String> uuidtosent = new HashSet<>();

}
