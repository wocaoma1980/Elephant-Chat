package com.dv16888.www.entity;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.*;
import java.util.Date;

@Setter
@Getter
@Entity
@Table(name = "chat_queue")
public class Queue {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Integer qid;
    private String customerid;

    @Basic(optional = false)
    @Column(name = "createdat", insertable = false, updatable = false)
    @Temporal(TemporalType.TIMESTAMP)
    private Date createdat;
    private String channelId;
    private Byte active;
    private Integer csid;
    private String ip;
    private String country;
    private String province;
    private String city;
    private String isp;
    @Column(name = "start_chat")
    private Byte startChat;
    private int customerdisconnect = 0;
    @ManyToOne
    private ManagerIdentity identity;
    
    private Boolean managershow = true;
    
//    private String aeskey;
    
    
    
   
    
}
