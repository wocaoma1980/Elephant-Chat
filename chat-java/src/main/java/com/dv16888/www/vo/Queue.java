package com.dv16888.www.vo;

import lombok.Getter;
import lombok.Setter;

import java.util.Date;

import com.dv16888.www.entity.ManagerIdentity;

@Setter
@Getter
public class Queue {

    private Integer qid;
    private String customerid;
    private Date createdat;
    private Byte active;
    private Integer csid;
    private String ip;
    private String country;
    private String province;
    private String city;
    private String isp;
    private String name;
    private Byte startChat;
    private boolean unSeen;
    private ManagerIdentity identity;
    private String channelId;
    private String aeskey;
}
