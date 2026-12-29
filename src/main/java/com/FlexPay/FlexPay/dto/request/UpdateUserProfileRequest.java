package com.FlexPay.FlexPay.dto.request;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class UpdateUserProfileRequest {

    @Size(max = 255)
    @Pattern(regexp = ".*\\S.*", message = "Name must not be blank")
    private String name;

    @Size(max = 255)
    private String profilePictureUrl;

    @AssertTrue(message = "At least one profile field must be provided")
    public boolean isUpdateRequested() {
        return name != null || profilePictureUrl != null;
    }
}