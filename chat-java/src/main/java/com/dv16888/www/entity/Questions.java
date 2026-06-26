package com.dv16888.www.entity;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.*;

@Getter
@Setter
@Entity
@Table(name = "chat_questions")
public class Questions {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int qid;
    private String question_type;
    private Byte required;
    private String form_name;
    private Byte withtext;
    private String form_value;
    private String form_id;
    private String form_label;

    public Questions() {
        super();
    }

    public Questions(int qid,
                     String question_type,
                     Byte required,
                     String form_name,
                     Byte withtext,
                     String form_value,
                     String form_id,
                     String form_label) {
        this.qid = qid;
        this.question_type = question_type;
        this.required = required;
        this.form_name = form_name;
        this.withtext = withtext;
        this.form_value = form_value;
        this.form_id = form_id;
        this.form_label = form_label;
    }

}
