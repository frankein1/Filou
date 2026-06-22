// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.service;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.docaposte.ase.enums.EnumContactType;
import com.docaposte.ase.util.PhoneNumberUtils;
import org.springframework.stereotype.Service;

import com.docaposte.ase.dto.contacts.ContactDto;
import com.docaposte.ase.dto.ChildDto;
import com.docaposte.ase.dto.HobbiesDataDto;
import com.docaposte.ase.dto.ManagerDto;
import com.docaposte.ase.entity.Child;
import com.docaposte.ase.entity.Hobbies;
import com.docaposte.ase.enums.EnumContactCategory;
import com.docaposte.ase.repository.ChildRepository;
import com.docaposte.ase.repository.HobbiesRepository;
import com.docaposte.ase.util.CommonUtils;
import com.docaposte.ase.util.DateUtils;
import com.fasterxml.jackson.core.JsonProcessingException;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@AllArgsConstructor
@Slf4j
public class HobbiesService {


    private final HobbiesRepository hobbiesRepository;
    private final ChildRepository childRepository;

    public List<HobbiesDataDto> getHobbiesData(Long idChild) {

        Hobbies hobbies = hobbiesRepository.findByChild(childRepository.findByChildId(idChild));

        if (hobbies == null) {
            return new ArrayList<>();
        } else {
            List<HobbiesDataDto> hobbiesDtoList = hobbies.getHobbiesData();

            for (HobbiesDataDto hobbiesDto : hobbiesDtoList) {
                ManagerDto manager = hobbiesDto.getManager();
                if (manager != null) {
                    manager.setPhone(CommonUtils.formatNumber(manager.getPhone()));
                }
                DateTimeFormatter formatter = DateUtils.DATE_FORMATTER;
                String formattedDate = hobbies.getLastModifiedAt().format(formatter);
                hobbiesDto.setLastEdit(formattedDate);
            }
            return hobbiesDtoList;
        }
    }


    public void updateHobbiesDataForChildId(ChildDto childDto, List<HobbiesDataDto> hobbiesDataDtoList) throws JsonProcessingException {
        log.info("Updating Hobbies data for child with ID {}", childDto.getChildId());
        Optional<Child> childOpt = Optional.ofNullable(childRepository.findByChildId(childDto.getChildId()));
        Child child = childOpt.orElseThrow(() -> new IllegalArgumentException("Child with ID " + childDto.getChildId() + " not found"));

        Hobbies newHobbies = hobbiesRepository.findByChild(child);
        if (newHobbies == null) {
            log.warn("Hobbies data for child with ID {} not found. Set new row.", child);
            newHobbies = new Hobbies();
            newHobbies.setChild(child);
        }
        newHobbies.setHobbiesData(hobbiesDataDtoList);
        hobbiesRepository.save(newHobbies);

        log.info("Updated Hobbies data for child with ID {}", childDto.getChildId());
    }

    public Hobbies findByChild(Child child) {
        return this.hobbiesRepository.findByChild(child);
    }

    public List<ContactDto> getHobbiesContact(Hobbies hobbies) {
        if (hobbies == null) {
            return new ArrayList<>();
        }
        else {
            List<ContactDto> contacts = new ArrayList<>();
            List<HobbiesDataDto> hobbiesDataDto = hobbies.getHobbiesData();

            if (hobbiesDataDto != null) {
                hobbiesDataDto.forEach(hobbiesDto -> {
                    ManagerDto manager = hobbiesDto.getManager();
                    //manager is not a person, no need to check in PhoneNumberUtils.getPhonesNumbers
                    if (manager != null && !manager.getPhone().isEmpty()) {
                        ContactDto contact = new ContactDto();
                        contact.setId(null);
                        contact.setContactType(EnumContactType.PERSON);
                        contact.setContactName(manager.getName());
                        contact.setCategory(EnumContactCategory.OTHER.getType());
                        contact.setPhoneNumber(PhoneNumberUtils.formatForTel(manager.getPhone()));
                        contact.setEmail(manager.getEmail());
                        contact.setFunction("Hobbies");
                        contacts.add(contact);
                    }
                });
            }
            return contacts;
        }
    }
}
