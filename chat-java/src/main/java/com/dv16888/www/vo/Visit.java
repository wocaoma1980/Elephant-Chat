package com.dv16888.www.vo;

import java.util.Date;

import com.dv16888.www.entity.ManagerIdentity;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class Visit {
    private Integer visitid;
    private String customerid;
    private Date created_at;
    private String content;
    private ManagerIdentity identity;
}
