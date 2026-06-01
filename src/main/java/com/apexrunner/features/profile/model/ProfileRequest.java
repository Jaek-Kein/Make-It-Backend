package com.apexrunner.features.profile.model;

import jakarta.validation.constraints.Size;

public class ProfileRequest {

    public record UpdateMe(
        @Size(min = 1, max = 64) String name
    ) {}
}
