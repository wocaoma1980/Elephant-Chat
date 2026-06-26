package com.dv16888.www.entity;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.*;

@Getter
@Setter
@Entity
@Table(name = "chat_cs_client")
public class CsClient {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Integer cscid;

    @Column(name = "csid")
    private Integer csId;

    @Column(name = "customer_name")
    private String customerName;

    @Column(name = "customer_id")
    private String customerId;
}
