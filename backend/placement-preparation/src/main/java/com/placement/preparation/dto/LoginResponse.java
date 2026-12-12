package com.placement.preparation.dto;

public class LoginResponse {

    private Long id;
    private String name;
    private String email;
    private String college;
    private String branch;
    private Double cgpa;
    private Integer graduationYear;
    private String phone;
    private String role;

    public LoginResponse(
            Long id,
            String name,
            String email,
            String college,
            String branch,
            Double cgpa,
            Integer graduationYear,
            String phone,
            String role) {

        this.id = id;
        this.name = name;
        this.email = email;
        this.college = college;
        this.branch = branch;
        this.cgpa = cgpa;
        this.graduationYear = graduationYear;
        this.phone = phone;
        this.role = role;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getCollege() {
        return college;
    }

    public String getBranch() {
        return branch;
    }

    public Double getCgpa() {
        return cgpa;
    }

    public Integer getGraduationYear() {
        return graduationYear;
    }

    public String getPhone() {
        return phone;
    }

    public String getRole() {
        return role;
    }
}