package com.dv16888.www.entity;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.HashSet;
import java.util.Set;

@Setter
@Getter
@Entity
@Table(name = "chat_customerservice")
public class Customerservice {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Integer csid;

    @NotBlank(message = "UserName can not be empty")
    private String username;

    @NotBlank(message = "Password is required")
    private String password;

    @NotNull(message = "can not be empty")
    private Byte active;

    @NotBlank(message = "Salt can not be empty")
    private String salt;

    @NotBlank(message = "Required RealName")
    private String realname;

    @ManyToMany(cascade= {CascadeType.PERSIST, CascadeType.REMOVE}, fetch=FetchType.EAGER)
    @JoinTable(
            name = "chat_user_role",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "role_id")
    )
   
    private Set<Roles> rolesSet = new HashSet<>();


    @ManyToOne
    private ManagerIdentity identity;

    @Transient
    private int role;

    @Override
    public String toString() {
        return "Customerservice{" +
                "csid=" + csid +
                ", username='" + username + '\'' +
                ", password='" + password + '\'' +
                ", active=" + active +
                ", salt='" + salt + '\'' +
                ", realname='" + realname + '\'' +
                '}';
    }
    @Transient
    private Boolean checked;
}
