package com.dv16888.www.entity;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.*;
import javax.validation.constraints.NotEmpty;

@Getter
@Setter
@Entity
@Table(name = "chat_quickreply")
public class QuickReply {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer qid;
    @NotEmpty(message = "content can not be empty")
    private String content;
    @ManyToOne
    private ManagerIdentity identity;
    public QuickReply() {
        super();
    }

    public QuickReply(Integer qid, String content) {
        this.qid = qid;
        this.content = content;
    }
}
