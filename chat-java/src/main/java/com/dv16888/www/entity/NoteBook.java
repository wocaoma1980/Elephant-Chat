package com.dv16888.www.entity;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.*;
import javax.validation.constraints.NotBlank;

@Getter
@Setter
@Entity
@Table(name = "chat_notebook")
public class NoteBook {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Integer nbid;

    @Column(name = "username")
    @NotBlank(message = "User Name Required")
    private String userName;

    private String phone;

    private String qq;

    @Column(name = "e_mail")
    private String eMail;

    @Column(name = "wechat")
    private String wechat;

    private String message;
}
