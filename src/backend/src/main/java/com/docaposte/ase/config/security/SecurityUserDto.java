// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.config.security;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import com.docaposte.ase.dto.UserDto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SecurityUserDto extends JwtAuthenticationToken {

    private static final long serialVersionUID = 1L;
    UserDto userDto;
    String clientId;

    public SecurityUserDto(Jwt jwt, Set<String> permissions) {
        super(jwt, permissions.stream().map(r -> new SimpleGrantedAuthority(r.toUpperCase())).collect(Collectors.toList()));
    }
}
