package com.afridi.blooddonorfinder.dtos.request;

import com.afridi.blooddonorfinder.validation.AtLeastOneContact;
import com.afridi.blooddonorfinder.validation.ContactInfo;
import jakarta.validation.constraints.*;

@AtLeastOneContact
public record RegisterRequest(

        @NotBlank(message = "Name is required")
        @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
        String name,

        @Email(message = "Email format is invalid")
        @Size(max = 255, message = "Email must be at most 255 characters")
        String email,

        @Pattern(regexp = "^\\+?[0-9]{10,15}$", message = "Phone must be 10 to 15 digits, optionally starting with +")
        String phone,

        @NotBlank(message = "Password is required")
        @Size(min = 8, max = 64, message = "Password must be between 8 and 64 characters")
        @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d).+$", message = "Password must contain at least one letter and one digit")
        String password

) implements ContactInfo {
}