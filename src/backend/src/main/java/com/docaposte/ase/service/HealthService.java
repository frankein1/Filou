// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import com.docaposte.ase.dto.ChildDto;
import com.docaposte.ase.dto.HealthDataDto;
import com.docaposte.ase.dto.MedicalFollowUpsDto;
import com.docaposte.ase.dto.PrimaryDoctorDto;
import com.docaposte.ase.dto.contacts.ContactDto;
import com.docaposte.ase.dto.contacts.NeedTypeItemDto;
import com.docaposte.ase.entity.Child;
import com.docaposte.ase.entity.Health;
import com.docaposte.ase.enums.EnumContactCategory;
import com.docaposte.ase.enums.EnumContactType;
import com.docaposte.ase.repository.ChildRepository;
import com.docaposte.ase.repository.HealthRepository;
import com.docaposte.ase.util.CommonUtils;
import com.docaposte.ase.util.PhoneNumberUtils;
import com.fasterxml.jackson.core.JsonProcessingException;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@AllArgsConstructor
@Slf4j
public class HealthService {

    private final HealthRepository healthRepository;
    private final ChildRepository childRepository;

    public Health findByChild(Child child) {
        return healthRepository.findByChild(child);
    }

    public HealthDataDto getHealthData(ChildDto childDto) {
        Child child = childRepository.getReferenceById(childDto.getChildId());
        boolean notifMdph = child.getDisabilityNotification();
        String mdphType = child.getDisabilityType();
        Health health = healthRepository.findByChild(childRepository.findByChildId(childDto.getChildId()));
        HealthDataDto healthDataDto = null;
        if (health == null) {
            healthDataDto = new HealthDataDto();
        } else {
            healthDataDto = health.getHealthData();
            PrimaryDoctorDto doctor = healthDataDto.getPrimaryDoctor();
            if (doctor != null) {
                doctor.setMobile(CommonUtils.formatNumber(doctor.getMobile()));
                healthDataDto.setPrimaryDoctor(doctor);
            }
            List<MedicalFollowUpsDto> medicals = healthDataDto.getMedicalFollowUps();
            if (medicals != null) {
                medicals.forEach(medical -> {
                    medical.setMobile(CommonUtils.formatNumber(medical.getMobile()));
                });

                healthDataDto.setMedicalFollowUps(medicals);
            }
        }
        String mdphNotification = null;
        if (notifMdph) {
            mdphNotification = "Oui";
            if (StringUtils.isNotBlank(mdphType)) {
                mdphNotification += " (" + mdphType + ")";
            }
        } else {
            mdphNotification = "Non";
        }
        healthDataDto.setMdphNotification(mdphNotification);
        log.debug("Health data retrieved successfully for child ID: {}", childDto.getChildId());
        return healthDataDto;
    }

    public List<ContactDto> getHealthContact(Health health, List<NeedTypeItemDto> doctorNeedType) {

        if (health == null) {
            return new ArrayList<>();
        }
        else {
            List<ContactDto> contacts = new ArrayList<>();

            HealthDataDto healthDataDto = health.getHealthData();

            PrimaryDoctorDto doctor = healthDataDto.getPrimaryDoctor();
            //doctor is not a person, no need to check in PhoneNumberUtils.getPhonesNumbers
            if (doctor != null && !doctor.getMobile().isEmpty()) {
                ContactDto contact = new ContactDto();
                contact.setId(null);
                contact.setContactType(EnumContactType.PERSON);
                contact.setContactName(doctor.getName());
                contact.setCategory(EnumContactCategory.HEALTH.getType());
                contact.setPhoneNumber(PhoneNumberUtils.formatForTel(doctor.getMobile()));
                contact.setFunction("Généraliste");
                contact.setNeedTypes(doctorNeedType);
                contacts.add(contact);
            }
            List<MedicalFollowUpsDto> medicals = healthDataDto.getMedicalFollowUps();
            if (medicals != null) {
                medicals.forEach(medical -> {
                    if(!medical.getMobile().isEmpty()){
                        ContactDto contact = new ContactDto();
                        contact.setId(null);
                        contact.setContactType(EnumContactType.PERSON);
                        contact.setContactName(medical.getName());
                        contact.setCategory(EnumContactCategory.HEALTH.getType());
                        contact.setPhoneNumber(PhoneNumberUtils.formatForTel(medical.getMobile()));
                        contact.setFunction(medical.getSpecialite());
                        contacts.add(contact);
                    }
                });
            }
            return contacts;
        }
    }

    public void updateHealthDataForChildId(Long idChild, HealthDataDto healthDataDto) throws JsonProcessingException {
        log.info("Updating Health data for child with ID {}", idChild);
        Optional<Child> childOpt = Optional.ofNullable(childRepository.findByChildId(idChild));
        Child child = childOpt.orElseThrow(() -> new IllegalArgumentException("Child with ID " + idChild + " not found"));
        Health healthdata = healthRepository.findByChild(child);
        if (healthdata == null) {
            log.warn("Health data for child with ID {} not found. Set new row.", idChild);
            healthdata = new Health();
            healthdata.setChild(child);
        }
        healthdata.setHealthData(healthDataDto);
        healthRepository.save(healthdata);

        log.info("Updated Health data for child with ID {}", idChild);
    }
}
