package com.example.demo.dto;

public class AuthResponse {
    private String  accessToken;
    private String  refreshToken;
    private Integer userId;
    private String  name;
    private String  email;
    private String  role;
    private String  profilePicture;
    private String  cvFilename;

    public AuthResponse(String accessToken, String refreshToken,
                        Integer userId, String name, String email,
                        String role, String profilePicture, String cvFilename) {
        this.accessToken    = accessToken;
        this.refreshToken   = refreshToken;
        this.userId         = userId;
        this.name           = name;
        this.email          = email;
        this.role           = role;
        this.profilePicture = profilePicture;
        this.cvFilename     = cvFilename;
    }

    public String  getAccessToken()    { return accessToken; }
    public String  getRefreshToken()   { return refreshToken; }
    public Integer getUserId()         { return userId; }
    public String  getName()           { return name; }
    public String  getEmail()          { return email; }
    public String  getRole()           { return role; }
    public String  getProfilePicture() { return profilePicture; }
    public String  getCvFilename()     { return cvFilename; }
}