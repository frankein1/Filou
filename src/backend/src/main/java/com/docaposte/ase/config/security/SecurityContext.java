// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.config.security;

import org.springframework.security.core.context.SecurityContextHolder;

import com.docaposte.ase.dto.ChildDto;
import com.docaposte.ase.dto.UserDto;

public class SecurityContext {


    public static SecurityUserDto getSecurityUser(){
        return  (SecurityUserDto) SecurityContextHolder.getContext().getAuthentication();
    }

    public static UserDto getUser(){
        SecurityUserDto securityUser = getSecurityUser();
        if (securityUser == null) {
            return null;
        }
        return securityUser.getUserDto();
    }

    public static ChildDto getChild(){
        UserDto user = getUser();
        if (user == null) {
            return null;
        }
        return user.getChild();
    }

}
