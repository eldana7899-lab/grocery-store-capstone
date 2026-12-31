package org.yearup.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.yearup.models.Profile;
import org.yearup.models.User;
import org.yearup.service.ProfileService;
import org.yearup.service.UserService;

import java.security.Principal;

@RestController
@RequestMapping("profile")
@CrossOrigin
@PreAuthorize("isAuthenticated()")
public class ProfileController
{
    private final ProfileService profileService;
    private final UserService userService;

    public ProfileController(ProfileService profileService, UserService userService)
    {
        this.profileService = profileService;
        this.userService = userService;
    }

    // GET https://localhost:8080/profile
    @GetMapping("")
    public Profile getProfile(Principal principal)
    {
        int userId = getUserId(principal);

        Profile profile = profileService.getByUserId(userId);
        if (profile == null)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);

        return profile;
    }

    // PUT https://localhost:8080/profile   body: a Profile
    @PutMapping("")
    public Profile updateProfile(@RequestBody Profile profile, Principal principal)
    {
        int userId = getUserId(principal);

        // a user can only ever update their own profile
        Profile updated = profileService.update(userId, profile);
        if (updated == null)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);

        return updated;
    }

    private int getUserId(Principal principal)
    {
        User user = userService.getByUserName(principal.getName());
        if (user == null)
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);

        return user.getId();
    }
}
