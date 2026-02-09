package com.swd301.foodmarket.dto.response;

import lombok.*;
import lombok.experimental.FieldDefaults;
import java.util.Set;

@Data
@Builder
public class UserResponse {
    private int id;
    private String email;
    private String role;   // ADMIN, BUYER, ...
    private String status;
}
