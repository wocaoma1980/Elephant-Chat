package com.dv16888.www.vo;

import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
public class CustomerInformation {

    private String customerid;
    private Integer csid;
    private Date createdat;
    private String active;
    private String city;
    private String reason;
    private String name;
    private String url;
    private String chargeName;
    private float chargeAmt;
    private String country;
    private String province;
    private String isp;
    private String ip;

}
