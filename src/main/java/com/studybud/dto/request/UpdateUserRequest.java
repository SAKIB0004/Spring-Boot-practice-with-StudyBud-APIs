package com.studybud.dto.request;

import com.fasterxml.jackson.annotation.JsonSetter;

public class UpdateUserRequest {

    private String username;
    private String email;
    private String name;
    private String bio;

    private boolean usernameProvided;
    private boolean emailProvided;
    private boolean nameProvided;
    private boolean bioProvided;

    @JsonSetter("username")
    public void setUsername(String username) {
        this.usernameProvided = true;
        this.username = username;
    }

    @JsonSetter("email")
    public void setEmail(String email) {
        this.emailProvided = true;
        this.email = email;
    }

    @JsonSetter("name")
    public void setName(String name) {
        this.nameProvided = true;
        this.name = name;
    }

    @JsonSetter("bio")
    public void setBio(String bio) {
        this.bioProvided = true;
        this.bio = bio;
    }

    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }

    public String getName() {
        return name;
    }

    public String getBio() {
        return bio;
    }

    public boolean isUsernameProvided() {
        return usernameProvided;
    }

    public boolean isEmailProvided() {
        return emailProvided;
    }

    public boolean isNameProvided() {
        return nameProvided;
    }

    public boolean isBioProvided() {
        return bioProvided;
    }
}