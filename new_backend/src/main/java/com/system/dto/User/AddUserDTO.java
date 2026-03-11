package com.system.dto.User;

import lombok.Data;

@Data
public class AddUserDTO {
    private String account;
    private String username;
    private  String address;
    private String email;
    private String role;
}
