package com.example.demo.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class RegisterDTO {
        private String email;
        private String password;

    private String name;
    private String address;

    private Integer age;
        public RegisterDTO() {}

        public RegisterDTO(String email, String password,String name,  String address, Integer age) {
            this.email = email;
            this.password = password;
            this.name = name;
            this.address = address;
            this.age = age;
        }

        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }

        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public Integer getAge() {
        return age;
    }

    public void setAge(Integer age) {
        this.age = age;
    }
}
