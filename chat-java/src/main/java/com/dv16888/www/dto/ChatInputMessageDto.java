package com.dv16888.www.dto;

import java.util.ArrayList;
import java.util.List;

import com.dv16888.www.vo.MessageRecord;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ChatInputMessageDto {
	private List<MessageRecord> msgRecords = new ArrayList<>();
	private int start;
	
}
