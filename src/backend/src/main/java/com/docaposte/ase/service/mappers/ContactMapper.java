// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.service.mappers;

import java.util.List;

import com.docaposte.ase.dto.contacts.ContactDto;
import com.docaposte.ase.dto.contacts.NeedTypeItemDto;
import com.docaposte.ase.entity.contacts.Contact;
import com.docaposte.ase.enums.EnumContactType;
import com.docaposte.ase.util.PhoneNumberUtils;

public class ContactMapper {

    public static ContactDto toDto(Contact contact, List<NeedTypeItemDto> needTypes) {
        EnumContactType type = EnumContactType.valueOf(contact.getContactType());
        String contactName;
        if(type == EnumContactType.ENTITY) {
            contactName = contact.getDenomination();
        } else {
            contactName = contact.getLastName() + " " + contact.getFirstName();
        }
        return ContactDto.builder()
                .id(contact.getId())
                .contactType(type)
                .firstName(contact.getFirstName())
                .lastName(contact.getLastName())
                .contactName(contactName)
                .function(contact.getFunction())
                .denomination(contact.getDenomination())
                .reportingStructure(contact.getReportingStructure())
                .phoneNumber(PhoneNumberUtils.formatForTel(contact.getPhoneNumber()))
                .email(contact.getEmail())
                .category(contact.getCategory())
                .url(contact.getUrl())
                .needTypes(needTypes)
                .isFavorite(contact.isFavorite())
                .generic(contact.getDepartment() != null && contact.getPersonId() == null)
                .build();
    }

    public static Contact toEntity(ContactDto dto) {
        return Contact.builder()
                .id(dto.getId())
                .contactType(dto.getContactType().name())
                .firstName(dto.getFirstName())
                .lastName(dto.getLastName())
                .function(dto.getFunction())
                .reportingStructure(dto.getReportingStructure())
                .phoneNumber(PhoneNumberUtils.formatForTel(dto.getPhoneNumber()))
                .email(dto.getEmail())
                .category(dto.getCategory())
                .isFavorite(dto.getIsFavorite())
                .denomination(dto.getDenomination())
                .url(dto.getUrl())
                .build();
    }
}
