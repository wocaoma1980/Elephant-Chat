package com.dv16888.www.entity;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.*;

@Setter
@Getter
@Entity
@Table(name = "chat_ip2locations")
public class Ip2locations {
    @Id
    
    private Integer id;
    @Column(name = "ip_start")
    private String ipStart;
    @Column(name = "ip_end")
    private String ipEnd;
    @Column(name = "ip_start_num")
    private Long ipStartNum;
    @Column(name="ip_end_num")
    private Long ipEndNum;
    private String continent;
    private String country;
    private String province;
    private String city;
    private String district;
    private String isp;
    private String area_code;
    private String country_english;
    private String country_code;
    private String longtitude;
    private String latitude;
    
   
    
    
    
}
