package com.dv16888.www.vo;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

@Setter
@Getter
public class Ip2location {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
   
//    private Integer id;
//    private String start_ip;
//    private String end_ip;
//    private Long startIpLong;
//    private Long endIpLong;
//    private String country;
//    private String province;
//    private String city;
//    private String isp;

     private Integer id;
     private String ip_start;
     private String ip_end;
     private Long ip_start_num;
     private Long ip_end_num;
     private String continent;
     private String country;
     private String province;
     private String city;
     private String district;
     private String isp;
     private String area_code;
     private String country_english;
     private String country_code;
     private String longitude;
     private String latitude;

    
}
