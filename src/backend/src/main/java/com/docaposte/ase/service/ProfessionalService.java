// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.service;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import com.docaposte.ase.entity.*;
import com.docaposte.ase.exception.ProfileWihoutPermissionException;
import com.docaposte.ase.repository.*;
import org.springframework.stereotype.Service;

import com.docaposte.ase.csv.dto.ProfessionalCsvDto;
import com.docaposte.ase.dto.CreateUserDto;
import com.docaposte.ase.dto.ProfessionalDto;
import com.docaposte.ase.dto.ProfessionalStructureDTO;
import com.docaposte.ase.enums.EnumPersonType;
import com.docaposte.ase.enums.EnumProfile;
import com.docaposte.ase.enums.EnumTrackingEvent;
import com.docaposte.ase.enums.UserStatus;
import com.docaposte.ase.exception.KeycloakException;

import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@AllArgsConstructor
@Slf4j
public class ProfessionalService {

    private final ProfessionalRepository professionalRepository;
    private final PersonRepository personRepository;
    private final UserService userService;
    private final ProfessionalStructureRepository professionalStructureRepository;
    private final ProfileRepository profileRepository;
    private final TrackingEventService trackingEventService;
    private final ProfileService profileService;
    private final UserRepository userRepository;


    public Professional findByEmail(String email) {
        return professionalRepository.findByPersonEmail(email);
    }

    public Professional updateProfessional(Professional professional) {
        return professionalRepository.save(professional);
    }

    public Professional findByExternalIddAndPersonDepartment(String id, Department department) {
        return professionalRepository.findByExternalIdIsNotNullAndExternalIdAndPersonDepartment(id, department);
    }

    public void updateProInDataBase(ProfessionalStructureDTO professionalDto, Professional professional, String profileCode) {

        Person person = professional.getPerson();

        person.setFirstName(professionalDto.getProfessionalFirstName());
        person.setLastName(professionalDto.getProfessionalLastName());
        person.setCity(professionalDto.getCity());

        personRepository.save(person);

        professional.setGroupeVie(professionalDto.getGroupeVie());
        professional.setPerson(person);
        updateProfessional(professional);

        if (professional.getUser().getProfile().getProfileCode().equals(EnumProfile.STRUCTURE_MANAGER.name())
                && !professionalDto.getChildren().isEmpty()) {

            User user = professional.getUser();
            user.setProfile(profileService.findByProfileCode(profileCode));
            userRepository.save(user);

        }
    }

    public Professional findByUser(User user) {
        return professionalRepository.findByUser(user);
    }

    public Professional findById(Long id) {
        return professionalRepository.getReferenceById(id);
    }

    public List<ProfessionalDto> getProsForNextcloudUpdate() {
        return professionalRepository.findByNeedNextcloudUpdate(true)
                .stream().map(Professional::toProfessionalDto)
                .toList();
    }

    @Transactional
    public void setUpdateNextcloudDone(ProfessionalDto proDto) {
        Professional pro = professionalRepository.getReferenceById(proDto.getId());
        pro.setNeedNextcloudUpdate(false);
        professionalRepository.save(pro);
    }

    @Transactional
    public void createProfessional(ProfessionalCsvDto data, Profile profile,
            Department department, boolean createInNextcloud) throws KeycloakException, ProfileWihoutPermissionException {
        //Create Person entity
        Person person = new Person();
        person.updateFromCsv(data);
        person.setDepartment(department);
        personRepository.save(person);

        //Create User
        boolean skipUserAlreadyExists = true;
        CreateUserDto createUserDto = new CreateUserDto(person, UserStatus.ACTIVE, profile, skipUserAlreadyExists);
        User user = userService.createUser(createUserDto, createInNextcloud);

        //Create Professional
        Professional pro = new Professional();
        pro.setPerson(person);
        pro.setDepartment(department);
        pro.setUser(user);
        pro.setExternalId(data.getExternalId());
        pro.setNeedNextcloudUpdate(true);
        pro.updateFromCsv(data);
        professionalRepository.save(pro);
    }

    public Professional createProForStructure(Structure structure, String email, String firstName, String lastName, EnumProfile profileCode,
                                              String city, Boolean sourceDepartment)
            throws KeycloakException {
        //Create Person entity
        Person person = new Person();
        person.setDepartment(structure.getDepartment());
        person.setCreatedDate(Instant.now());
        person.setFirstName(firstName);
        person.setLastName(lastName);
        person.setEmail(email);
        person.setType(EnumPersonType.PROFESSIONAL);
        person.setCity(city);

        personRepository.save(person);

        //Create User
        boolean skipUserAlreadyExists = true;
        boolean createInNextcloud = true;
        Profile profile = profileRepository.findByProfileCode(profileCode.name());
        CreateUserDto createUserDto = new CreateUserDto(person, UserStatus.ACTIVE, profile, skipUserAlreadyExists);
        User user = userService.createUser(createUserDto, createInNextcloud);

        //Create Professional
        Professional pro = new Professional();
        pro.setPerson(person);
        pro.setDepartment(structure.getDepartment());
        pro.setUser(user);
        pro.setNeedNextcloudUpdate(true);
        pro.setExternalId(email);
        pro.setSourceDepartment(sourceDepartment);
        Professional proCreated = professionalRepository.save(pro);

        professionalStructureRepository.save(ProfessionalStructure.builder()
                .structureId(structure.getId())
                .professionalId(proCreated.getId())
                .startDate(LocalDate.now())
                .manageRight(true)
                .build());
        log.info("Structure manager created for structure " + structure.getId());
        trackingEventService.create(EnumTrackingEvent.CREATE_PRO_FOR_STRUCTURE);
        return proCreated;
    }

    public void save(Professional pro) {
        this.professionalRepository.save(pro);
    }

    public Professional findByExternalIdAndPersonDepartment(String externalId, Department department) {
        return professionalRepository.findByExternalIdIsNotNullAndExternalIdAndPersonDepartment(externalId, department);
    }

    public Optional<Professional> findByPersonEmailAndPersonDepartment(String email, Department department) {
        return professionalRepository.findByPersonEmailAndPersonDepartment(email, department);
    }

    @Transactional
    public ProfessionalDto findDtoById(Long professionalId) {
        return findById(professionalId).toProfessionalDto();
    }

}