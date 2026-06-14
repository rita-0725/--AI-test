package com.hr.entity;

import lombok.*;

import javax.persistence.DiscriminatorValue;
import javax.persistence.Entity;
import javax.persistence.Table;

@Entity
@Table(name = "enterprises")
@DiscriminatorValue("ENTERPRISE")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Enterprise extends User {
    
    private String companyName;
    
    private String contactPerson;
    
    private String contactPhone;
    
    private String email;
    
    private String address;
    
    private String description;
    
    private String industry;
    
    private String scale;
    
    private String businessLicense;
    
    private Integer verified;
}