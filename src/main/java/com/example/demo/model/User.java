package com.example.demo.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import com.fasterxml.jackson.annotation.JsonProperty;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer userId;

    @NotBlank(message = "Name is required")
    private String name;

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    @Column(unique = true)
    private String email;

    // Nullable for OAuth users — no @NotBlank here intentionally
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String password;

    private String role;

    // "local" | "google"
    @Column(name = "oauth_provider")
    private String oauthProvider = "local";

    @Column(name = "profile_picture")
    private String profilePicture;

    @Column(name = "cv_filename")
    private String cvFilename;

    public Integer getUserId()                                 { return userId; }
    public void    setUserId(Integer userId)                   { this.userId = userId; }
    public String  getName()                                   { return name; }
    public void    setName(String name)                        { this.name = name; }
    public String  getEmail()                                  { return email; }
    public void    setEmail(String email)                      { this.email = email; }
    public String  getPassword()                               { return password; }
    public void    setPassword(String password)                { this.password = password; }
    public String  getRole()                                   { return role; }
    public void    setRole(String role)                        { this.role = role; }
    public String  getOauthProvider()                          { return oauthProvider; }
    public void    setOauthProvider(String oauthProvider)      { this.oauthProvider = oauthProvider; }
    public String  getProfilePicture()                         { return profilePicture; }
    public void    setProfilePicture(String profilePicture)    { this.profilePicture = profilePicture; }
    public String  getCvFilename()                             { return cvFilename; }
    public void    setCvFilename(String cvFilename)            { this.cvFilename = cvFilename; }
}