package com.dv16888.www.entity;

import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Type;
import org.springframework.beans.factory.annotation.Autowired;

import javax.persistence.*;
import java.util.Date;

@Setter
@Getter
@Entity
@Table(name = "chat_records")
public class Records {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private int rid;
    private String customerid;
    private Integer csid;
    @Lob @Basic(fetch = FetchType.LAZY)
    @Column(name="content",columnDefinition="mediumblob")
    private byte[] content;

    @Basic(optional = false)
    @Column(name = "chattime", insertable = false, updatable = false)
    @Temporal(TemporalType.TIMESTAMP)
    private Date chattime;

    private Byte seen;

    private String ipaddress;
    private Byte receive;
    private String type;
    
    @ManyToOne
    private ManagerIdentity identity;
 
}
