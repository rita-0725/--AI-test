package com.hr.entity;

import lombok.*;

import javax.persistence.DiscriminatorValue;
import javax.persistence.Entity;
import javax.persistence.Table;

@Entity
@Table(name = "personal_users")
@DiscriminatorValue("PERSONAL")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PersonalUser extends User {
    
    private String realName;
    
    private String phone;
    
    private String email;
    
    private String gender;
    
    private String education;
    
    private String address;
    
    private String introduction;
}