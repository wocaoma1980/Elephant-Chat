package com.dv16888.www.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class WelcomeDTO {

    private String welcomemessage;

    private List<String> quicks;

    private String channel;
    
    private String companyname;

}

