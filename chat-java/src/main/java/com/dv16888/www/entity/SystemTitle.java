package com.dv16888.www.entity;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.*;

@Getter
@Setter
@Entity
@Table(name = "chat_title")
public class SystemTitle {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private int titleid;
    private String title;
}
