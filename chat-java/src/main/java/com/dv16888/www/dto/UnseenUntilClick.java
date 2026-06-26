package com.dv16888.www.dto;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UnseenUntilClick {
	private Set<String> unseencustomerlist = new HashSet<>();

}
