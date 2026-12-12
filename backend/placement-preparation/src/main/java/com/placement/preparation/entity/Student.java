package com.placement.preparation.entity;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

private String name;

@NotBlank(message = "Email is required")
@Email(message = "Invalid email format")
private String email;

@NotBlank(message = "Password is required")
private String password;

private String college;

private String branch;

private Double cgpa;

private Integer graduationYear;

private String phone;

@NotBlank(message = "Role is required")
private String role;

    public Long getId() {
    return id;
}

public void setId(Long id) {
    this.id = id;
}

public String getName() {
    return name;
}

public void setName(String name) {
    this.name = name;
}

public String getEmail() {
    return email;
}

public void setEmail(String email) {
    this.email = email;
}

public String getPassword() {
    return password;
}

public void setPassword(String password) {
    this.password = password;
}

public String getCollege() {
    return college;
}

public void setCollege(String college) {
    this.college = college;
}

public String getBranch() {
    return branch;
}

public void setBranch(String branch) {
    this.branch = branch;
}

public Double getCgpa() {
    return cgpa;
}

public void setCgpa(Double cgpa) {
    this.cgpa = cgpa;
}

public Integer getGraduationYear() {
    return graduationYear;
}

public void setGraduationYear(Integer graduationYear) {
    this.graduationYear = graduationYear;
}

public String getPhone() {
    return phone;
}

public void setPhone(String phone) {
    this.phone = phone;
}

public String getRole() {
    return role;
}

public void setRole(String role) {
    this.role = role;
}

}