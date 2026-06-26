package com.dv16888.www.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ChatDTO {

    
	  private String uid;
	  private String touid;
	  private String content;
	  private String type;
	  private String chattime;
	  private int receive;
	  private int toall;
    
    


}
