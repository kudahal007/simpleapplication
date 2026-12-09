package com.np.SimpleApplication.dto.request;

import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record PersonPatchRequest(
        @Size(min = 2, max = 50, message = "name must be between 2 and 50 characters")
        String name,
        @Size(min=2,message = "Address is required")
        String address,
        @Size(min = 2, message = "Profession must contain at least 2 characters")
        String profession,
        @PositiveOrZero(message = "Income cannot be negative")
        double income) {
}
