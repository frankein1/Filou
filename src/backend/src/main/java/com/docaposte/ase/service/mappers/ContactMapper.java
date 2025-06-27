// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.service.mappers;

import com.docaposte.ase.dto.contacts.ContactDto;
import com.docaposte.ase.dto.contacts.NeedTypeItemDto;
import com.docaposte.ase.entity.contacts.Contact;
import com.docaposte.ase.enums.EnumContactType;
import com.docaposte.ase.util.PhoneNumberUtils;

import java.util.List;

public class ContactMapper {
    public static ContactDto toDto(Contact contact, List<NeedTypeItemDto> needTypes) {
        if(EnumContactType.valueOf(contact.getContactType()) == EnumContactType.PERSON){
            String contactName;
            if(contact.getFirstName() == null || contact.getLastName() == null) {
                contactName = contact.getDenomination();
            } else {
                contactName = contact.getLastName() + " " + contact.getFirstName();
            }
            return ContactDto.builder()
                    .id(contact.getId())
                    .contactType(EnumContactType.PERSON)
                    .firstName(contact.getFirstName())
                    .lastName(contact.getLastName())
                    .contactName(contactName)
                    .function(contact.getFunction())
                    .reportingStructure(contact.getReportingStructure())
                    .phoneNumber(PhoneNumberUtils.formatForTel(contact.getPhoneNumber()))
                    .email(contact.getEmail())
                    .category(contact.getCategory())
                    .needTypes(needTypes)
                    .isFavorite(contact.isFavorite())
                    //if departement != null && ownerId == null => generic contact
                    .generic(contact.getDepartment() != null && contact.getOwnerId() == null)
                    .build();
        }
        else if(EnumContactType.valueOf(contact.getContactType()) == EnumContactType.ENTITY){
            return ContactDto.builder()
                    .id(contact.getId())
                    .contactType(EnumContactType.ENTITY)
                    .contactName(contact.getDenomination())
                    .denomination(contact.getDenomination())
                    .category(contact.getCategory())
                    .phoneNumber(PhoneNumberUtils.formatForTel(contact.getPhoneNumber()))
                    .url(contact.getUrl())
                    .needTypes(needTypes)
                    .isFavorite(contact.isFavorite())
                    .generic(contact.getDepartment() != null && contact.getOwnerId() == null)
                    .build();
        }
        return null;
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
