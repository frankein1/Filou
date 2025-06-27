// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.service;

import java.time.format.DateTimeFormatter;
import java.util.*;

import com.docaposte.ase.dto.contacts.NeedTypeItemDto;
import com.docaposte.ase.enums.EnumContactType;
import com.docaposte.ase.repository.SchoolClassesRepository;
import com.docaposte.ase.util.PhoneNumberUtils;
import org.springframework.stereotype.Service;

import com.docaposte.ase.dto.contacts.ContactDto;
import com.docaposte.ase.dto.EducationDataDto;
import com.docaposte.ase.dto.EstablishmentMembersDto;
import com.docaposte.ase.entity.Child;
import com.docaposte.ase.entity.Education;
import com.docaposte.ase.enums.EnumContactCategory;
import com.docaposte.ase.repository.ChildRepository;
import com.docaposte.ase.repository.EducationRepository;
import com.docaposte.ase.util.CommonUtils;
import com.docaposte.ase.util.DateUtils;
import com.fasterxml.jackson.core.JsonProcessingException;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@AllArgsConstructor
@Slf4j
public class EducationService {


    private final EducationRepository educationRepository;
    private final ChildRepository childRepository;
    private final SchoolClassesRepository schoolClassesRepository;

    public List<Education> findAllByChild(Child child) {
        return educationRepository.findAllByChild(child);
    }

    public List<EducationDataDto> getEducationData(Long idChild) {

        Education education = educationRepository.findByChild(childRepository.findByChildId(idChild));
        if (education == null) {
            return new ArrayList<>();
        } else {
            List<EducationDataDto> educationDataDtoList = education.getEducationData();

            educationDataDtoList.forEach(educationDataDto -> {
                educationDataDto.setPhone(CommonUtils.formatNumber(educationDataDto.getPhone()));


                List<EstablishmentMembersDto> members = educationDataDto.getMembers();
                if (members != null) {
                    members.forEach(member -> {
                        member.setMobile(CommonUtils.formatNumber(member.getMobile()));
                        member.setPhone(CommonUtils.formatNumber(member.getPhone()));
                    });
                    educationDataDto.setMembers(members);
                }
                DateTimeFormatter formatter = DateUtils.DATE_FORMATTER;
                String formattedDate = education.getLastModifiedAt().format(formatter);
                educationDataDto.setLastEdit(formattedDate);
            });

            return educationDataDtoList;
        }
    }

    public List<ContactDto> getEducationMembersContact(Education education, List<NeedTypeItemDto> needTypesCPE, List<NeedTypeItemDto> needTypeSchool) {

        if (education == null) {
            return new ArrayList<>();
        } else {

            List<ContactDto> membersContactList = new ArrayList<>();

            List<EducationDataDto> educationDataDtoList = education.getEducationData();

            educationDataDtoList.forEach(educationDataDto -> {
                List<EstablishmentMembersDto> members = educationDataDto.getMembers();
                if (members != null) {
                    members.forEach(member -> {
                        //a member is not a person, no need to call PhoneNumberUtils.getPhonesNumbers
                        if (!member.getMobile().isEmpty()) {
                            ContactDto contactDto = ContactDto.builder()
                                    .id(null)
                                    .contactType(EnumContactType.PERSON)
                                    .category(EnumContactCategory.SCHOOL.getType())
                                    .contactName(member.getName())
                                    .phoneNumber(PhoneNumberUtils.formatForTel(member.getPhone()))
                                    .mobilePhone(member.getMobile())
                                    .email(member.getEmail())
                                    .function(member.getFonction())
                                    .needTypes(Objects.equals(member.getFonction(), "CPE") ? needTypesCPE : null)
                                    .build();
                            membersContactList.add(contactDto);
                        }
                    });
                }
                //generate contact for the establishment
                ContactDto establishmentContact = ContactDto.builder()
                        .id(null)
                        .contactType(EnumContactType.ENTITY)
                        .category(EnumContactCategory.SCHOOL.getType())
                        .denomination(educationDataDto.getEtablissement())
                        .contactName(educationDataDto.getEtablissement())
                        .phoneNumber(PhoneNumberUtils.formatForTel(educationDataDto.getPhone()))
                        .url(educationDataDto.getLinkPronote())
                        .needTypes(needTypeSchool)
                        .generic(false)
                        .build();
                membersContactList.add(establishmentContact);
            });

            return membersContactList;
        }
    }

    public void updateEducationData(Long idChild, List<EducationDataDto> educationDataDtoList) throws JsonProcessingException {
        log.info("Updating education data for child with ID {}", idChild);
        Optional<Child> childOpt = Optional.ofNullable(childRepository.findByChildId(idChild));
        Child child = childOpt.orElseThrow(() -> new IllegalArgumentException("Child with ID " + idChild + " not found"));


        Education existingEducation = educationRepository.findByChild(child);
        if (existingEducation == null) {
            log.warn("Education data for child with ID {} not found. Set new row.", idChild);
            existingEducation = new Education();
            existingEducation.setChild(child);
        }
        existingEducation.setEducationData(educationDataDtoList);
        educationRepository.save(existingEducation);

        log.info("Updated education data for child with ID {}", idChild);
    }

}
