// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.dto;

import com.docaposte.ase.entity.Person;
import com.docaposte.ase.entity.Profile;
import com.docaposte.ase.enums.UserStatus;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CreateUserDto {

    Person person;
    UserStatus status;
    Profile profile;
    boolean skipAlreadyExists;
}
