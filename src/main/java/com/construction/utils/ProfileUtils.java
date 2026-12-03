package com.construction.utils;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;

import java.util.Arrays;

@Configuration
@RequiredArgsConstructor
public class ProfileUtils {
    private final Environment environment;

    /**
     * Checks if a specific profile exists within a comma-separated string of active profiles.
     * Useful for manually parsing profile strings from configuration files or environment variables.
     *
     * @param activeProfiles A comma-separated string of profiles (e.g., "dev,swagger,h2").
     * @param profile        The specific profile name to check for.
     * @return true if the profile is present in the string; false otherwise.
     */
    public boolean isProfileActive(String activeProfiles, String profile) {
        return Arrays.stream(activeProfiles.split(","))
                .map(String::trim)
                .anyMatch(profile::equals);
    }

    /**
     * Retrieves the primary (first) active profile from the Spring Environment.
     * Typically used to identify the main deployment environment.
     *
     * @return The name of the first active profile.
     * @throws ArrayIndexOutOfBoundsException if no profiles are active.
     */
    public String getMainProfile() {
        String[] profiles = environment.getActiveProfiles();
        return profiles[0];
    }

}
