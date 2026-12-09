package com.np.SimpleApplication.dto.request;

import com.np.SimpleApplication.validation.Create;
import com.np.SimpleApplication.validation.Update;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record PersonRequestDto(
        @NotBlank(groups = {Create.class, Update.class},message = "Name is required")
        @Size(min = 2, max = 50,message = "name must be between 2 and 50 characters")
        String name,
        @NotBlank(groups = {Create.class, Update.class},message = "Address is required")
        String address,
        @NotBlank(groups = {Create.class, Update.class},message = "Profession is required")
        String profession,
        @PositiveOrZero(groups = {Create.class, Update.class},message = "Income cannot be negative")
        double income) {
}
