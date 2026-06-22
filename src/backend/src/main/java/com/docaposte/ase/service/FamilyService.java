// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.service;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import com.docaposte.ase.config.security.SecurityContext;
import com.docaposte.ase.dto.UserDto;
import com.docaposte.ase.entity.*;
import com.docaposte.ase.enums.*;
import com.docaposte.ase.repository.*;
import com.docaposte.ase.util.PermissionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import com.docaposte.ase.csv.dto.FamilyCsvDto;
import com.docaposte.ase.dto.CreateUserDto;
import com.docaposte.ase.dto.FamilyDto;
import com.docaposte.ase.exception.KeycloakException;
import com.docaposte.ase.exceptions.groupFolders.ResourceAlreadyExistException;
import com.docaposte.ase.util.CommonUtils;
import com.docaposte.ase.util.DateUtils;
import com.docaposte.ase.util.FamilyUtils;

import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@AllArgsConstructor
@Slf4j
public class FamilyService {

    private final RelationshipRepository relationShipRepository;
    private final ChildFamilyService childFamilyService;
    private final UserService userService;
    private final FamilyUtils familyUtils;
    private final ChildRepository childRepository;
    private FamilyRepository familyRepository;
    private PersonRepository personRepository;
    private ProfileRepository profileRepository;
    private final PersonService personService;

    public Family findByFamilyId(Long id) {
        return familyRepository.findByFamilyId(id);
    }

    public Family findByUser(User user) {
        return familyRepository.findByUser(user);
    }

    public List<FamilyDto> getParents(Child child, List<ChildFamily> childFamilies) {
        return childFamilies
                .stream()
                .filter(it -> it.getChildId().equals(child.getChildId()))
                .map(childFamily -> {
                    FamilyDto family = childFamily.getFamily().toFamilyDto();
                    family.setParentalAuthority(Boolean.TRUE.equals(childFamily.getParentalAuthority()));
                    return family;
                })
                .filter(family -> Objects.equals(family.getRelationShip(), EnumParentRelationShip.PARENT.getRelationName()))
                .toList();
    }

    public String getParentsName(Child child, List<ChildFamily> childFamilies) {
        return childFamilies
                .stream()
                .filter(it -> it.getChildId().equals(child.getChildId()))
                .map(placement -> findByFamilyId(placement.getFamilyId()))
                .filter(Objects::nonNull) // Filter out null family members
                .filter(family -> Objects.equals(family.getRelationship().getRelationshipLabel(),
                        EnumParentRelationShip.PARENT.getRelationName()))
                .map(BasePersonEntity::getFirstAndLastName)
                .collect(Collectors.joining(", "));
    }

    public List<FamilyDto> getFamillyForNextcloudUpdate() {
        return familyRepository.findByNeedNextcloudUpdate(true)
                .stream().map(Family::toFamilyDto)
                .toList();
    }

    @Transactional
    public void setUpdateNextcloudDone(FamilyDto familyDto) {
        Family family = familyRepository.getReferenceById(familyDto.getIdFamily());
        family.setNeedNextcloudUpdate(false);
        familyRepository.save(family);
    }

    public List<FamilyDto> getFamilyByChildId(Long childId) {

        UserDto userDto = SecurityContext.getUser();

        boolean hasPermissionSibling = PermissionUtils.hasPermission(userDto, EnumPermission.FAMILY_SIBLING_VIEW);
        boolean hasPermissionOther = PermissionUtils.hasPermission(userDto, EnumPermission.FAMILY_OTHER_VIEW);

        Stream<Family> familiesStream = childFamilyService.findAllByChildId(childId)
                .stream()
                .map(childFamily -> familyRepository.findByFamilyId(childFamily.getFamilyId()))
                .filter(family -> family != null && !EnumParentRelationShip.PARENT.getRelationCode().
                        equalsIgnoreCase(family.getRelationship().getRelationCode()));

        if (!hasPermissionSibling) {
            familiesStream = familiesStream.filter(family -> !EnumParentRelationShip.BROTHER.getRelationCode().
                    equalsIgnoreCase(family.getRelationship().getRelationCode())
                    && !EnumParentRelationShip.SISTER.getRelationCode().
                    equalsIgnoreCase(family.getRelationship().getRelationCode()));
        }
        if (!hasPermissionOther) {
            familiesStream = familiesStream.filter(family -> EnumParentRelationShip.BROTHER.getRelationCode().
                    equalsIgnoreCase(family.getRelationship().getRelationCode())
                    || EnumParentRelationShip.SISTER.getRelationCode().
                    equalsIgnoreCase(family.getRelationship().getRelationCode()));
        }

        return familiesStream.map(family -> {
            String formattedBirthDate = Optional.ofNullable(family.getPerson().getDateOfBirth())
                    .map(date -> date.format(DateUtils.DATE_FORMATTER) + " (" + CommonUtils.calculateAge(date) + ")")
                    .orElse("Non spécifiée");

            String lastEditDate = Optional.ofNullable(family.getUpdatedDate())
                    .map(date -> DateUtils.toLocalDate(date).format(DateUtils.DATE_FORMATTER))
                    .orElse(null);

            return FamilyDto.builder()
                    .dateOfBirthWithAge(formattedBirthDate)
                    .deceasedDate(family.getDeceasedDate())
                    .deceasedDateString(family.getDeceasedDate() != null ? family.getDeceasedDate().format(DateUtils.DATE_FORMATTER) : "")
                    .idFamily(family.getFamilyId())
                    .relationShip(Optional.ofNullable(family.getRelationship())
                            .map(Relationship::getRelationshipLabel)
                            .orElse("Inconnue"))
                    .person(family.getPerson().toDto())
                    .visitationRight(familyUtils.buildRightVisiting(childFamilyService.
                            findByChildIdAndFamilyId(childId, family.getFamilyId()), RightType.VISITATION))
                    .housingRight(familyUtils.buildRight(childFamilyService
                            .findByChildIdAndFamilyId(childId, family.getFamilyId()), RightType.HOUSING))
                    .outingRight(familyUtils.buildRight(childFamilyService
                            .findByChildIdAndFamilyId(childId, family.getFamilyId()), RightType.OUTING))
                    .sourceDepartment(family.isSourceDepartment())
                    .lastEditDate(lastEditDate)
                    .relationDescription(family.getRelationDescription())
                    .parentalAuthorityLabel(Boolean.TRUE.equals(childFamilyService.hasParentalAuthority(childId, family.getFamilyId())) ? "Oui" : "Non")
                    .build();
        }).toList();
    }

    @Transactional
    public void updateFamily(List<FamilyDto> familyMemberDtos, Long idChild) {
        log.info("Updating family members for child with ID {}.", idChild);
        List<Family> families = childFamilyService.findAllByChildId(idChild)
                .stream()
                .map(childFamily -> familyRepository.findByFamilyId(childFamily.getFamilyId()))
                .filter(family -> family != null && !Set.of(EnumParentRelationShip.PARENT.getRelationName(), EnumParentRelationShip.SISTER.getRelationName(),
                                EnumParentRelationShip.BROTHER.getRelationName())
                        .contains(family.getRelationship().getRelationshipLabel().toUpperCase())
                        && !Boolean.TRUE.equals(family.isSourceDepartment()))
                .toList();

        if (familyMemberDtos == null || familyMemberDtos.isEmpty()) {
            deleteAllFamiliesForChild(idChild, families);
            return;
        }

        Set<Long> existingFamilyIds = families.stream()
                .map(Family::getFamilyId)
                .collect(Collectors.toSet());

        familyMemberDtos.forEach(dto -> {
            if (dto.getIdFamily() != null) {
                updateExistingFamily(families, dto, existingFamilyIds);
            } else {
                checkAndCleanEmail(dto, null);
                createNewFamily(dto, idChild);
            }
        });

        deleteObsoleteFamilies(idChild, existingFamilyIds);
    }

    private void checkAndCleanEmail(FamilyDto dto, Person person) {
        if (StringUtils.isNotBlank(dto.getPerson().getEmail())) {
            dto.getPerson().setEmail(dto.getPerson().getEmail().toLowerCase().trim());
            Person existingPerson = personRepository.findByEmail(dto.getPerson().getEmail());
            if (existingPerson != null && (person == null || !existingPerson.getId().equals(person.getId()))) {
                throw new ResourceAlreadyExistException("Erreur : adresse e-mail déjà utilisée par un autre utilisateur");
            }
        } else {
            dto.getPerson().setEmail(null);
        }
    }

    private void deleteAllFamiliesForChild(Long idChild, List<Family> families) {
        if (!families.isEmpty()) {
            log.info("Removing all family members for child with ID {}.", idChild);
            families.forEach(family -> {
                childFamilyService.deleteByChildIdAndFamilyId(idChild, family.getFamilyId());
                familyRepository.delete(family);
                personRepository.delete(family.getPerson());
            });
        }
    }

    private void updateExistingFamily(List<Family> families, FamilyDto dto, Set<Long> existingFamilyIds) {

        families.stream()
                .filter(f -> f.getFamilyId().equals(dto.getIdFamily()))
                .findFirst()
                .ifPresentOrElse(family -> {
                    checkAndCleanEmail(dto, family.getPerson());
                    updateFamilyFields(family, dto);
                    familyRepository.save(family);
                    existingFamilyIds.remove(dto.getIdFamily());
                }, () -> log.warn("No matching family found for DTO with ID: {}. Ignoring update.", dto.getIdFamily()));
    }

    private void createNewFamily(FamilyDto dto, Long idChild) {
        Child child = childRepository.findByChildId(idChild);

        Family newFamily = buildFamilyFromDto(dto, child);
        personRepository.save(newFamily.getPerson());
        familyRepository.save(newFamily);
        childFamilyService.createChildFamily(buildChildFamily(idChild, newFamily.getFamilyId()));
    }

    private void deleteObsoleteFamilies(Long idChild, Set<Long> existingFamilyIds) {
        existingFamilyIds.forEach(familyId -> {
            log.info("Removing obsolete family with ID: {}", familyId);
            childFamilyService.deleteByChildIdAndFamilyId(idChild, familyId);
            familyRepository.findById(familyId).ifPresent(family -> {
                familyRepository.delete(family);
                personRepository.delete(family.getPerson());
            });
        });
    }

    private void updateFamilyFields(Family family, FamilyDto dto) {
        family.getPerson().update(dto.getPerson());
        family.setRelationDescription(dto.getRelationDescription());
        family.setRelationship(relationShipRepository.findByRelationshipLabel(dto.getRelationShip()));
    }

    private Family buildFamilyFromDto(FamilyDto dto, Child child) {
        // Create person
        Person person = new Person();
        person.setCreatedDate(Instant.now());
        person.setDepartment(child.getDepartment());
        person.setType(EnumPersonType.FAMILY);

        // Create family
        Family family = new Family();
        family.setDepartment(child.getDepartment());
        family.setCreatedDate(Instant.now());
        family.setPerson(person);
        updateFamilyFields(family, dto);
        return family;
    }

    private ChildFamily buildChildFamily(Long idChild, Long familyId) {
        ChildFamily childFamily = new ChildFamily();
        childFamily.setChildId(idChild);
        childFamily.setFamilyId(familyId);
        childFamily.setCreatedDate(Instant.now());
        childFamily.setVisitationRight(EnumVisitingRight.NON.name());
        childFamily.setSourceDepartment(false);
        childFamily.setHousingRight(false);
        childFamily.setParentalAuthority(false);
        return childFamily;
    }

    public UserStatus getStatusFromDeceasedDate(LocalDate deceasedDate) {
        if (deceasedDate != null &&
                (deceasedDate.isEqual(LocalDate.now()) || deceasedDate.isBefore(LocalDate.now()))) {
            return UserStatus.TO_LOCK;
        } else {
            return UserStatus.ACTIVE;
        }
    }

    @Transactional
    public Family createWithoutUser(FamilyCsvDto data, Relationship relationship, Department department) {
        //Create Person entity
        Person person = personService.createFamilyPerson(data, department);

        //Create family
        Family family = new Family();
        family.setDepartment(department);
        family.setRelationship(relationship);
        family.setPerson(person);
        family.setExternalId(data.getExternalId());
        family.updateFromCsv(data);
        return familyRepository.save(family);
    }

    public Profile getProfileFromRelationCode(String relationCode) {
        Integer profileId = EnumProfile.FAMILY.getId();
        if (EnumRelationShip.SUPERVISOR.getRelationCode().equals(relationCode)) {
            profileId = EnumProfile.SUPERVISOR.getId();
        } else if (EnumRelationShip.TRUSTED_THIRD_PARTY.getRelationCode().equals(relationCode)) {
            profileId = EnumProfile.TRUSTED_THIRD_PARTY.getId();
        }
        return profileRepository.findByProfileIdExt(profileId);
    }

    @Transactional
    public void createUserForFamily(Long familyId, String email) throws KeycloakException {
        if (StringUtils.isNotBlank(email)) {
            email = email.toLowerCase().trim();
        } else {
            throw new IllegalArgumentException("Email should not be empty");
        }
        User userExist = userService.findByEmail(email);
        if (userExist != null) {
            throw new ResourceAlreadyExistException("Email déjà utilisé par un autre utilisateur");
        }
        Optional<Family> familyOpt = familyRepository.findById(familyId);
        if (familyOpt.isPresent()) {
            Family family = familyOpt.get();
            CommonUtils.checkEmailAllowList(email, family.getDepartment().toDto());
            Profile profile = getProfileFromRelationCode(family.getRelationship().getRelationCode());
            family.getPerson().setEmail(email);
            addUserToFamily(family, profile);
        } else {
            throw new IllegalArgumentException("Family not found with ID: " + familyId);
        }
    }

    private void addUserToFamily(Family family, Profile profile) throws KeycloakException {
        UserStatus status = getStatusFromDeceasedDate(family.getDeceasedDate());

        boolean skipUserAlreadyExists = true;

        CreateUserDto createUserDto = new CreateUserDto(family.getPerson(), status, profile, skipUserAlreadyExists);
        //Create user in database only (Keycloak and Nextcloud will be created by the scheduler)
        User user = userService.createUserDbOnly(createUserDto);
        family.setUser(user);
        log.info("Creating user [id : {}] in database for family [familyId : {}]", user.getIdUser(), family.getFamilyId());
    }

    public void save(Family family) {
        familyRepository.save(family);
    }

    public Family findByExternalIdAndPersonDepartment(String externalId, Department department) {
        return familyRepository.findByExternalIdIsNotNullAndExternalIdAndPersonDepartment(externalId, department);
    }

    public Boolean shouldCreateUserForFamily(String relationCode) {
        Profile profile = getProfileFromRelationCode(relationCode);

        return Objects.equals(EnumProfile.fromId(profile.getProfileIdExt()), EnumProfile.TRUSTED_THIRD_PARTY)
                || Objects.equals(EnumProfile.fromId(profile.getProfileIdExt()), EnumProfile.SUPERVISOR);
    }

    public FamilyDto findDtoByFamilyId(Long familyId) {
        return familyRepository.findByFamilyId(familyId).toFamilyDto();
    }
}