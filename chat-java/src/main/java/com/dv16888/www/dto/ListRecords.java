package com.dv16888.www.dto;

import java.util.ArrayList;
import java.util.List;

import com.dv16888.www.cassandra.ChatRecord;
import com.dv16888.www.entity.Records;

import lombok.Data;

@Data
public class ListRecords {
	private List<ChatRecord> records = new ArrayList<>();

}
