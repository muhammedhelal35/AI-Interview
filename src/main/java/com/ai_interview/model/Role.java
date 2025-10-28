package com.ai_interview.model;

import jakarta.persistence.*;

@Entity
@Table(name = "roles")
public class Role extends BaseEntity {
    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private ERole name;

    public Role(){}

    public Role(ERole name){
        this.name=name;
    }

    public void setRole(ERole name){this.name=name;}
    public ERole getRole(){return name;}
    public ERole getName(){return name;}
    public void setName(ERole name){this.name=name;}
}

