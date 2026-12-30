
package com.deesha.medicine_distribution.dto;

import lombok.Data;

@Data
public class LoginResponse {
    private String message;
    private Boolean flag;
    private String role;
    private Integer userId;
}
