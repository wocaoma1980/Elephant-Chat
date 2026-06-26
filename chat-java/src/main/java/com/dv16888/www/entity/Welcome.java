package com.dv16888.www.entity;

import lombok.*;

import javax.persistence.*;
import java.util.List;
@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
public class Welcome {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private int id;
    @Lob
    private String welcomemessage;

    private String quicks;

    @ManyToOne
    private ManagerIdentity managerIdentity;
}
