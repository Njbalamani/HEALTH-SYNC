package com.healthsync.security;

import com.healthsync.modules.identity.entity.Role;
import com.healthsync.modules.identity.entity.User;
import java.util.Set;
import java.util.stream.Collectors;

public record UserDto(String id, String name, String email, Set<String> roles) {

    public static UserDto from(User user) {
        Set<String> roles = user.getRoles().stream().map(Role::name).collect(Collectors.toSet());
        return new UserDto(user.getId().toString(), user.getFullName(), user.getEmail(), roles);
    }
}
