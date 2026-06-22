// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.service;

import static com.docaposte.ase.enums.EnumParentRelationShip.BROTHER;
import static com.docaposte.ase.enums.EnumParentRelationShip.PARENT;
import static com.docaposte.ase.enums.EnumParentRelationShip.SISTER;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.json.simple.parser.ParseException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import com.docaposte.ase.config.security.SecurityContext;
import com.docaposte.ase.csv.dto.ChildCsvDto;
import com.docaposte.ase.dto.ChildDto;
import com.docaposte.ase.dto.ChildPlacementDto;
import com.docaposte.ase.dto.ChildProfileDto;
import com.docaposte.ase.dto.ChildUserDto;
import com.docaposte.ase.dto.ChildrenDto;
import com.docaposte.ase.dto.CreateUserDto;
import com.docaposte.ase.dto.EducationDataDto;
import com.docaposte.ase.dto.FamilyAssistEducDto;
import com.docaposte.ase.dto.FamilyDto;
import com.docaposte.ase.dto.HealthDataDto;
import com.docaposte.ase.dto.HobbiesDataDto;
import com.docaposte.ase.dto.IdentityDataDto;
import com.docaposte.ase.dto.OfficerDirectionDeptDto;
import com.docaposte.ase.dto.ReferentDto;
import com.docaposte.ase.dto.SchoolClassesDto;
import com.docaposte.ase.dto.SchoolProfessionsDto;
import com.docaposte.ase.dto.UserDto;
import com.docaposte.ase.dto.VaultClientDto;
import com.docaposte.ase.dto.VaultStatusDto;
import com.docaposte.ase.dto.vault.VaultBeneficiaryDto;
import com.docaposte.ase.entity.BasePersonEntity;
import com.docaposte.ase.entity.Child;
import com.docaposte.ase.entity.ChildFamily;
import com.docaposte.ase.entity.ChildProfessional;
import com.docaposte.ase.entity.ChildStructure;
import com.docaposte.ase.entity.Department;
import com.docaposte.ase.entity.Family;
import com.docaposte.ase.entity.Person;
import com.docaposte.ase.entity.Placement;
import com.docaposte.ase.entity.Professional;
import com.docaposte.ase.entity.ProfessionalStructure;
import com.docaposte.ase.entity.Profile;
import com.docaposte.ase.entity.ProfilePermission;
import com.docaposte.ase.entity.Structure;
import com.docaposte.ase.entity.User;
import com.docaposte.ase.enums.EnumChildrenDisplayType;
import com.docaposte.ase.enums.EnumPermission;
import com.docaposte.ase.enums.EnumProfile;
import com.docaposte.ase.enums.EnumTrackingEvent;
import com.docaposte.ase.enums.RightType;
import com.docaposte.ase.enums.UserStatus;
import com.docaposte.ase.enums.vault.EnumVaultCreationStatus;
import com.docaposte.ase.enums.vault.EnumVaultTransferStatus;
import com.docaposte.ase.exception.KeycloakException;
import com.docaposte.ase.exception.ProfileWihoutPermissionException;
import com.docaposte.ase.exceptions.groupFolders.ResourceAlreadyExistException;
import com.docaposte.ase.exceptions.groupFolders.ResourceNotExistException;
import com.docaposte.ase.repository.ChildFamilyRepository;
import com.docaposte.ase.repository.ChildProfessionalRepository;
import com.docaposte.ase.repository.ChildRepository;
import com.docaposte.ase.repository.ChildStructureRepository;
import com.docaposte.ase.repository.DepartmentRepository;
import com.docaposte.ase.repository.FamilyRepository;
import com.docaposte.ase.repository.PlacementRepository;
import com.docaposte.ase.repository.ProfessionalRepository;
import com.docaposte.ase.repository.ProfessionalStructureRepository;
import com.docaposte.ase.repository.ProfilePermissionRepository;
import com.docaposte.ase.service.nextcloud.NextcloudUserService;
import com.docaposte.ase.util.CommonUtils;
import com.docaposte.ase.util.DateUtils;
import com.docaposte.ase.util.FamilyUtils;
import com.docaposte.ase.util.PermissionUtils;
import com.docaposte.ase.util.PhoneNumberUtils;
import com.fasterxml.jackson.core.JsonProcessingException;

import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@AllArgsConstructor
@Slf4j
public class ChildService {

    private final ChildRepository childRepository;
    private final DepartmentRepository departmentRepository;
    private final ChildFamilyService childFamilyService;
    private final FamilyRepository familyRepository;
    private final HealthService healthService;
    private final PortraitService portraitService;
    private final EducationService educationService;
    private final HobbiesService hobbiesService;
    private final UserService userService;
    private final ProfessionalService professionalService;
    private final ChildProfessionalService childProfessionalService;
    private final PlacementService placementService;
    private final PlacementRepository placementRepository;
    private final ChildFamilyRepository childFamilyRepository;
    private final FamilyService familyService;
    private final ChildProfessionalRepository childProfessionalRepository;
    private final ProfileService profileService;
    private final NextcloudUserService nextcloudUserService;
    private final FamilyUtils familyUtils;
    private final SchoolClassesService schoolClassesService;
    private final SchoolProfessionsService schoolProfessionsService;
    private final ChildStructureRepository childStructureRepository;
    private final TrackingEventService trackingEventService;
    private final ProfessionalRepository professionalRepository;
    private final ProfessionalStructureRepository professionalStructureRepository;
    private final PersonService personService;

    private static final String FAMILY_PROFILE = "FAMILY";
    private static final String NAMES = "names";
    private static final String NUMBER = "number";

    private final ProfilePermissionRepository profilePermissionRepository;
    private final VaultService vaultService;

    public Child findByChildId(Long childId) {
        return childRepository.findByChildId(childId);
    }

    public Child findByChildIdAndAgeHigherThan(Long childId, int age) {
        Child childToCheck = childRepository.findByChildId(childId);
        return CommonUtils.getAgeInt(childToCheck.getDateOfBirth()) >= age ? childToCheck : null;
    }

    public Child saveChild(Child child) {
        return childRepository.save(child);
    }

    @Transactional
    public Map<EnumChildrenDisplayType, Page<List<Object>>> getChildrenData(int page, int size) {
        User user = userService.findByIdUser(SecurityContext.getUser().getIdUser());
        Professional pro = professionalService.findByUser(user);
        Family family = familyService.findByUser(user);

        String childrenDisplayType = user.getProfile().getChildrenDisplayType();
        String profile = user.getProfile().getProfileCode();

        int totalElements;

        List<Object> dtoList = new ArrayList<>();
        Map<EnumChildrenDisplayType, Page<List<Object>>> result = new HashMap<>();

        if (family == null && pro == null) {
            log.warn("User has no PRO or FAMILY attached");
            return result;
        }

        EnumChildrenDisplayType displayType = EnumChildrenDisplayType.valueOf(childrenDisplayType);

        switch (displayType) {
            case CARD_PRO -> {
                List<ReferentDto> referent = getReferentData(childProfessionalService.findByProfessionalId(pro.getId()), pro.getId());
                ChildrenDto childrenDto = new ChildrenDto();
                childrenDto.setReferent(referent);
                dtoList.addAll(referent);
                totalElements = referent.size();
                result.put(displayType, new PageImpl<>(List.of(dtoList), PageRequest.of(page, size), totalElements));
            }

            case CARD_FAMILY -> {
                List<FamilyAssistEducDto> familyAssistEducDto = null;
                if (pro != null) {
                    List<ChildProfessional> childProfessionals = childProfessionalService.findByProfessionalId(pro.getId());
                    familyAssistEducDto = getOfficerData(childProfessionals, pro.getId(), profile);
                } else if (family != null){
                    List<ChildFamily> families = childFamilyService.findAllByFamilyIdAndParentalAuthority(family.getFamilyId(), true);
                    familyAssistEducDto = getFamilyData(families, family.getFamilyId(), profile);
                } else {
                    throw new IllegalStateException("Pro and family should not be both null");
                }
                ChildrenDto childrenDto = new ChildrenDto();
                childrenDto.setFamilyAssistEduc(familyAssistEducDto);
                dtoList.addAll(familyAssistEducDto);
                totalElements = familyAssistEducDto.size();
                result.put(displayType, new PageImpl<>(List.of(dtoList), PageRequest.of(page, size), totalElements));
            }

            case TABLE -> {
                List<OfficerDirectionDeptDto> officerDirectionDeptDto = getOfficerData(childProfessionalService.findByProfessionalId(pro.getId()), pro.getId());
                ChildrenDto childrenDto = new ChildrenDto();
                childrenDto.setOfficerDirectionDept(officerDirectionDeptDto);
                dtoList.addAll(officerDirectionDeptDto);
                totalElements = officerDirectionDeptDto.size();
                result.put(displayType, new PageImpl<>(List.of(dtoList), PageRequest.of(page, size), totalElements));
            }

            default -> throw new IllegalStateException("Unexpected profile : " + childrenDisplayType);
        }

        return result;
    }


    public List<ReferentDto> getReferentData(List<ChildProfessional> professionals, Long proId) {

        List<Child> children = professionals.stream()
                .filter(childPro -> childPro.getProfessionalId().equals(proId))
                .filter(childPro -> isSameDepartment(childPro.getChild(), childPro.getProfessional()))
                .map(childPro -> findByChildId(childPro.getChildId()))
                .distinct()
                .toList();

        List<ReferentDto> referents = new ArrayList<>();

        children.forEach(child -> {
            List<ChildFamily> childFamilies = childFamilyRepository.findAllByChildId(child.getChildId());
            List<Placement> placements = placementRepository.findAllByChild(child);
            User user = child.getUser();
            referents.add(ReferentDto.builder()
                    .childName(child.getFirstAndLastName())
                    .firstName(child.getFirstName())
                    .lastName(child.getLastName())
                    .childId(child.getChildId())
                    .age(CommonUtils.calculateAge(child.getPerson().getDateOfBirth()))
                    .birthDate(child.getPerson().getDateOfBirth().format(DateUtils.DATE_FORMATTER))
                    .childPlacement(getChildEvents(child, placements))
                    .parents(familyService.getParents(child, childFamilies))
                    .siblingsName(getSiblings(child, childFamilies, NAMES))
                    .isCollapsed(true)
                    .isUserExists(user != null)
                    .hasAcceptedTermsOfUse(user != null && user.getCguValidationDate() != null)
                    .emailUser(child.getPerson() != null && child.getPerson().getEmail() != null ? child.getPerson().getEmail() : "")
                    .vaultCreationStatus(child.getVaultCreationStatus())
                    .vaultTransferStatus(child.getVaultTransferStatus())
                    .build());
        });

        return referents;
    }

    public List<FamilyAssistEducDto> getFamilyData(List<ChildFamily> families, Long familyId, String profile) {

        List<FamilyAssistEducDto> assistEducDto = new ArrayList<>();

        List<Child> children = families.stream()
                .filter(childPro -> childPro.getFamilyId().equals(familyId))
                .map(childPro -> findByChildId(childPro.getChildId()))
                .distinct()
                .toList();


        children.forEach(child -> {
            List<ChildFamily> childFamilies = childFamilyRepository.findAllByChildId(child.getChildId());
            List<ChildProfessional> childProfessionals = childProfessionalRepository.findByChildId(child.getChildId());

            assistEducDto.add(FamilyAssistEducDto.builder()
                    .childName(child.getFirstAndLastName())
                    .firstName(child.getFirstName())
                    .lastName(child.getLastName())
                    .childId(child.getChildId())
                    .siblingsNames(!profile.equals(FAMILY_PROFILE) ? getSiblings(child, childFamilies, NAMES) : "")
                    .referentsName(getReferents(child, childProfessionals))
                    .parentsName(profile.equals(FAMILY_PROFILE) ? "" : familyService.getParentsName(child, childFamilies))
                    .parents(profile.equals(FAMILY_PROFILE) ? List.of() : familyService.getParents(child, childFamilies))
                    .isCollapsed(true)
                    .age(CommonUtils.ageWithDate(child.getPerson().getDateOfBirth(),
                            child.getPerson().getDateOfBirth().format(DateUtils.DATE_FORMATTER)))
                    .isUserExists(child.getUser() != null)
                    .hasAcceptedTermsOfUse(child.getUser() != null && child.getUser().getCguValidationDate() != null)
                    .emailUser(child.getPerson() != null ? child.getPerson().getEmail() : "")
                    .build()
            );
        });

        return assistEducDto;
    }

    public List<FamilyAssistEducDto> getOfficerData(List<ChildProfessional> childProfessionalsList, Long proId, String profile) {

        List<FamilyAssistEducDto> assistEducDto = new ArrayList<>();

        List<Child> children = childProfessionalsList.stream()
                .filter(childPro -> childPro.getProfessionalId().equals(proId))
                .filter(childPro -> isSameDepartment(childPro.getChild(), childPro.getProfessional()))
                .map(childPro -> findByChildId(childPro.getChildId()))
                .distinct()
                .toList();

        children.forEach(child -> {
            List<ChildFamily> childFamilies = childFamilyRepository.findAllByChildId(child.getChildId());
            List<ChildProfessional> childProfessionals = childProfessionalRepository.findByChildId(child.getChildId());
            User user = child.getUser();
            assistEducDto.add(FamilyAssistEducDto.builder()
                    .childId(child.getChildId())
                    .childName(child.getFirstAndLastName())
                    .firstName(child.getFirstName())
                    .lastName(child.getLastName())
                    .siblingsNames(!profile.equals(FAMILY_PROFILE) ? getSiblings(child, childFamilies, NAMES) : "")
                    .referentsName(getReferents(child, childProfessionals))
                    .parents(profile.equals(FAMILY_PROFILE) ? List.of() : familyService.getParents(child, childFamilies))
                    .emailUser(child.getPerson().getEmail())
                    .isUserExists(user != null)
                    .hasAcceptedTermsOfUse(user != null && user.getCguValidationDate() != null)
                    .age(CommonUtils.ageWithDate(child.getPerson().getDateOfBirth(),
                            child.getPerson().getDateOfBirth().format(DateUtils.DATE_FORMATTER)))
                    .isCollapsed(true)
                    .build()
            );
        });

        return assistEducDto;
    }

    public List<OfficerDirectionDeptDto> getOfficerData(List<ChildProfessional> professionals, Long proId) {

        List<OfficerDirectionDeptDto> officerDirectionDeptDto = new ArrayList<>();
        List<Child> children = professionals.stream()
                .filter(childPro -> childPro.getProfessionalId().equals(proId))
                .filter(childPro -> isSameDepartment(childPro.getChild(), childPro.getProfessional()))
                .map(childPro -> findByChildId(childPro.getChildId()))
                .distinct()
                .toList();

        String actorType = getActorType(children);

        children.forEach(child -> {
            List<ChildFamily> childFamilies = childFamilyRepository.findAllByChildId(child.getChildId());
            List<ChildProfessional> childProfessionals = childProfessionalRepository.findByChildId(child.getChildId());
            List<Placement> placements = placementRepository.findAllByChild(child);
            User user = child.getUser();
            officerDirectionDeptDto.add(OfficerDirectionDeptDto.builder()
                    .childName(child.getFirstAndLastName())
                    .firstName(child.getFirstName())
                    .lastName(child.getLastName())
                    .childId(child.getChildId())
                    .siblingsNumber(getSiblings(child, childFamilies, "number"))
                    .referentsName(getReferents(child, childProfessionals))
                    .city(child.getPerson().getCity())
                    .parents(familyService.getParents(child, childFamilies))
                    .placement(getChildEvents(child, placements))
                    .isUserExists(user != null)
                    .hasAcceptedTermsOfUse(user != null && user.getCguValidationDate() != null)
                    .actorType(actorType)
                    .build()
            );
        });

        return officerDirectionDeptDto;
    }

    private boolean isSameDepartment(Child child, Professional pro) {
        return child.getDepartment().getId().equals(pro.getDepartment().getId());
    }

    public String getActorType(List<Child> children) {
        List<String> professionals = children.stream()
                .flatMap(child -> childProfessionalRepository.findByChildId(child.getChildId()).stream())
                .map(professional -> professionalService.findById(professional.getProfessionalId()))
                .filter(pro -> {
                    User user = pro.getUser();
                    return user != null && Objects.equals(user.getProfile().getProfileCode(), EnumProfile.REFERENT.name());
                })
                .map(Professional::getActorType)
                .toList();


//        log.info("getActorType : {}", professionals);

        return professionals.isEmpty() ? "Référent(s) ASE" : professionals.getFirst();
    }

    public List<ChildPlacementDto> getChildEvents(Child child, List<Placement> placements) {

        return placements.stream()
                .filter(it -> it.getChild().getChildId().equals(child.getChildId()))
                .filter(placementService::isInProgressEvent)
                .map(event -> {
                    Professional professional = event.getProfessional();
                    Structure structure = event.getStructure();
                    ChildPlacementDto dto = new ChildPlacementDto();
                    dto.setLocation(event.getCategories().getCategoriesLabel());  // Assuming eventType is the location
                    dto.setTypeOfCare(event.getTypeOfSupport());
                    if (professional != null) {
                        dto.setEducatorName(professional.getFirstAndLastName());
                    } else if (structure != null) {
                        dto.setEducatorName(structure.getStructureName());
                    }
                    return dto;
                })
                .toList();
    }

    public String getReferents(Child child, List<ChildProfessional> childProfessionals) {
        return childProfessionals.stream()
                .filter(it -> it.getChildId().equals(child.getChildId()))
                .map(professional -> professionalService.findById(professional.getProfessionalId()))
                .filter(pro -> {
                    User user = pro.getUser();
                    return user != null && Objects.equals(user.getProfile().getProfileCode(), EnumProfile.REFERENT.name());
                })
                .map(pro -> pro.getFirstAndLastName())
                .collect(Collectors.joining(", "));
    }

    public String getSiblings(Child child, List<ChildFamily> childFamilies, String type) {

        Stream<Family> filteredFamilies = childFamilies.stream()
                .filter(it -> it.getChildId().equals(child.getChildId()))
                .map(event -> familyService.findByFamilyId(event.getFamilyId()))
                .filter(Objects::nonNull) // Filter out null family members
                .filter(family -> {
                    String relationshipCode = family.getRelationship().getRelationCode();
                    return Set.of(BROTHER.getRelationCode(), SISTER.getRelationCode()).contains(relationshipCode);
                });

        return switch (type) {
            case NAMES -> filteredFamilies
                    .map(BasePersonEntity::getFirstAndLastName)
                    .collect(Collectors.joining(", "));
            case NUMBER -> String.valueOf(filteredFamilies.count());
            default -> null;
        };
    }


    public ChildProfileDto getProfile() throws JsonProcessingException {
        UserDto userDto = SecurityContext.getUser();
        if (userDto.getChildId() == null) {
            throw new IllegalArgumentException("No child id defined in the context");
        }
        Child child = findByChildId(userDto.getChildId());
        Person person = child.getPerson();

        IdentityDataDto identityDataDto = buildIdentity(child, person, userDto);

        SchoolClassesDto schoolClassesDto = SchoolClassesDto.builder()
                .classes(schoolClassesService.getClasses())
                .build();
        SchoolProfessionsDto schoolProfessionsDto = SchoolProfessionsDto.builder()
                .professions(schoolProfessionsService.getProfessions())
                .build();
        ChildProfileDto chilProfile = ChildProfileDto.builder()
                .identity(identityDataDto)
                .schoolClasses(schoolClassesDto)
                .schoolProfessions(schoolProfessionsDto)
                .build();

        if (PermissionUtils.hasPermission(userDto, EnumPermission.HEALTH_VIEW)) {
            HealthDataDto healthDataDto = healthService.getHealthData(child.toChildDto());
            chilProfile.setHealth(healthDataDto);
        }
        if (PermissionUtils.hasPermission(userDto, EnumPermission.EDUCATION_VIEW)) {
            List<EducationDataDto> educationDataDto = educationService.getEducationData(child.getChildId());
            chilProfile.setEducations(educationDataDto);
        }
        if (PermissionUtils.hasPermission(userDto, EnumPermission.HOBBIES_VIEW)) {
            List<HobbiesDataDto> hobbiesDataDto = hobbiesService.getHobbiesData(child.getChildId());
            chilProfile.setHobbies(hobbiesDataDto);
        }
        chilProfile.setPortrait(portraitService.getPortraitData(child.getChildId(), userDto));

        return chilProfile;
    }

    private IdentityDataDto buildIdentity(Child child, Person person, UserDto userDto) {
        List<FamilyDto> familyMembers = List.of();
        if (PermissionUtils.hasPermission(userDto, EnumPermission.FAMILY_PARENT_VIEW)) {
            List<Family> families = childFamilyService.findAllByChildId(child.getChildId())
                    .stream()
                    .map(childFamily -> familyRepository.findByFamilyId(childFamily.getFamilyId()))
                    .filter(family -> family.getRelationship().getRelationCode().equals(PARENT.getRelationCode()))
                    .toList();

            familyMembers = families.stream().map(family ->
                            FamilyDto.builder()
                                    .person(family.toFamilyDto().getPerson())
                                    .dateOfBirthWithAge(family.getPerson().getDateOfBirth().format(DateUtils.DATE_FORMATTER) +
                                            " (" + CommonUtils.calculateAge(family.getPerson().getDateOfBirth()) + ")")
                                    .relationShip(family.getRelationship().getRelationshipLabel())
                                    .visitationRight(familyUtils.buildRightVisiting(childFamilyService.
                                            findByChildIdAndFamilyId(child.getChildId(), family.getFamilyId()), RightType.VISITATION))
                                    .housingRight(familyUtils.buildRight(childFamilyService
                                            .findByChildIdAndFamilyId(child.getChildId(), family.getFamilyId()), RightType.HOUSING))
                                    .outingRight(familyUtils.buildRight(childFamilyService
                                            .findByChildIdAndFamilyId(child.getChildId(), family.getFamilyId()), RightType.OUTING))
                                    .parentalAuthorityLabel(Boolean.TRUE.equals(childFamilyService.hasParentalAuthority(child.getChildId(),
                                            family.getFamilyId())) ? "Oui" : "Non")
                                    .deceasedDate(family.getDeceasedDate())
                                    .deceasedDateString(family.getDeceasedDate() != null ? family.getDeceasedDate().format(DateUtils.DATE_FORMATTER) : "")
                                    .build())
                    .toList();
        }

        return IdentityDataDto.builder()
                .childId(child.getChildId())
                .lastName(person.getLastName())
                .firstName(person.getFirstName())
                .dateOfBirth(person.getDateOfBirth())
                .dateOfBirthFormatted(person.getDateOfBirth().format(DateUtils.DATE_FORMATTER))
                .age(CommonUtils.calculateAge(person.getDateOfBirth()))
                .placeOfBirth(person.getPlaceOfBirth())
                .phone(PhoneNumberUtils.buildListPhone(person.getPhone(), person.getMobilePhone(), person.getWorkPhone()))
                .email(child.getPerson() != null && child.getPerson().getEmail() != null ? child.getPerson().getEmail() : "")
                .families(familyMembers)
                .department(person.getDepartment().getCode())
                .build();
    }

    public List<ChildDto> getChildrenForNextcloudUpdate() {
        return childRepository.findByNeedNextcloudUpdate(true)
                .stream().map(Child::toChildDto)
                .toList();
    }

    public List<ChildDto> getChildrenForNextcloudFolders() {
        return childRepository.findByNeedNextcloudFolders(true)
                .stream()
                .filter(c -> !BooleanUtils.isTrue(c.getNeedNextcloudUpdate()))
                .map(Child::toChildDto)
                .toList();
    }

    @Transactional
    public void setNeedNextcloudFolders(ChildDto childDto, boolean value) {
        Child child = childRepository.getReferenceById(childDto.getChildId());
        child.setNeedNextcloudFolders(value);
        childRepository.save(child);
    }

    @Transactional
    public void setNeedNextcloudUpdate(ChildDto childDto, boolean value) {
        Child child = childRepository.getReferenceById(childDto.getChildId());
        child.setNeedNextcloudUpdate(value);
        childRepository.save(child);
    }

    public ChildDto findByUniqueIdAndDepartmentCode(String externalId, String departmentCode) {
        Department department = departmentRepository.findByCode(departmentCode);
        if (department == null) {
            throw new ResourceNotExistException("No department exists with code " + departmentCode);
        }
        Child child = childRepository.findByExternalIdAndPersonDepartment(externalId, department);
        if (child == null) {
            throw new ResourceNotExistException("No child exists with externalId : " + externalId + " and department code : " + departmentCode);
        }
        return child.toChildDto();
    }

    @Transactional
    public void createUser(ChildUserDto childUserDto) throws KeycloakException, ParseException, IOException,
            ProfileWihoutPermissionException {
        log.info("user child creation for child : {}", childUserDto.getChildId());
        if (StringUtils.isNotBlank(childUserDto.getEmail())) {
            childUserDto.setEmail(childUserDto.getEmail().toLowerCase().trim());
        }
        Child child = findByChildId(childUserDto.getChildId());

        Profile profile = userService.calculateChildProfile(child);

        Department department = departmentRepository.getReferenceById(child.getDepartment().getPermissionDepartementId());
        List<ProfilePermission> permissionsByDepartment = profilePermissionRepository.findAllByProfileAndDepartment(profile, department);

        if (permissionsByDepartment.isEmpty()) {
            throw new ProfileWihoutPermissionException(profile.getProfileCode(),true);
        } else {
            User userExist = userService.findByEmail(childUserDto.getEmail());
            String errorMessage = "Email déjà utilisé par un autre utilisateur";
            if (userExist == null) {
                try {
                    boolean skipAlreadyExists = true;
                    boolean createInNextcloud = true;
                    CommonUtils.checkEmailAllowList(childUserDto.getEmail(), department.toDto());

                    child.getPerson().setEmail(childUserDto.getEmail());

                    CreateUserDto createUserDto = new CreateUserDto(child.getPerson(), UserStatus.ACTIVE, profile, skipAlreadyExists);
                    User user = userService.createUser(createUserDto, createInNextcloud);
                    child.setUser(user);
                    saveChild(child);
                } catch (KeycloakException _) {
                    throw new ResourceAlreadyExistException(errorMessage);
                }
            } else {
                throw new ResourceAlreadyExistException(errorMessage);
            }
        }
    }

    public String getChildIdentifier(Long childId) {
        return this.childRepository.findByChildId(childId).getNextcloudGroup();
    }

    public void createChild(ChildCsvDto data, Department department) {
        //Create Person entity
        Person person = personService.createChildPerson(data, department);

        //Create Child
        Child child = new Child();
        child.setPerson(person);
        child.setDepartment(department);
        child.setExternalId(data.getExternalId());
        child.setNeedNextcloudUpdate(true);
        child.setNeedNextcloudFolders(true);
        child.updateFromCsv(data);
        child.setNextcloudGroup(nextcloudUserService.buildNextcloudGroup(child.toChildDto()));
        child.setVaultCreationStatus(EnumVaultCreationStatus.VAULT_NOT_CREATED.toString());
        child.setVaultTransferStatus(EnumVaultTransferStatus.NOT_INITIALIZED.toString());
        Child childSaved = childRepository.save(child);
        trackingEventService.create(EnumTrackingEvent.CREATE_CHILD, null, childSaved.toChildDto());
    }

    @Transactional
    public void deleteAllMappingByDepartment(Department department) {
        childFamilyRepository.deleteAllBySourceDepartmentAndChildDepartment(true, department);
        childProfessionalRepository.deleteAllBySourceDepartmentAndChildDepartment(true, department);
        List<ChildStructure> childStructures = childStructureRepository.findAllBySourceDepartmentAndChildDepartment(true, department);
        this.deleteAllChildFromStructure(childStructures);
        childStructureRepository.deleteAllBySourceDepartmentAndChildDepartment(true, department);
    }

    public void deleteAllChildFromStructure(List<ChildStructure> childStructures) {

        List<Child> children = childStructures
                .stream()
                .map(childStruct -> findByChildId(childStruct.getChildId()))
                .toList();

        List<ProfessionalStructure> professionalsStruct = childStructures
                .stream()
                .flatMap(childStruct -> professionalStructureRepository.findAllByStructureId(childStruct.getStructureId()).stream())
                .toList();

        List<Professional> professionals = professionalsStruct
                .stream()
                .map(proStruct -> professionalRepository.
                        findById(proStruct.getProfessionalId()).orElseThrow(() -> new RuntimeException("Professional not found")))
                .toList();


        List<ChildProfessional> childProfessionals = children.stream()
                .flatMap(child -> childProfessionalRepository.findByChildId(child.getChildId()).stream())
                .filter(childPro -> professionals.stream()
                        .anyMatch(pro -> pro.getId().equals(childPro.getProfessionalId())))
                .toList();

        childProfessionalRepository.deleteAll(childProfessionals);

    }

    public Child findByExternalIdAndPersonDepartment(String childExternalId, Department department) {
        return childRepository.findByExternalIdAndPersonDepartment(childExternalId, department);
    }

    public List<Child> findAllByPersonDepartment(Department department) {
        return childRepository.findAllByPersonDepartment(department);
    }

    public void save(Child child) {
        childRepository.save(child);
    }


    public void createVault(VaultClientDto vaultClientToCreate) throws Exception {
        String childId = vaultClientToCreate.getChildId();
        try {
            VaultBeneficiaryDto beneficiary = vaultService.createVaultForChild(vaultClientToCreate);
            vaultService.sendAccountCreatedNotification(vaultClientToCreate, beneficiary);
            trackingEventService.createAsync(EnumTrackingEvent.VAULT_CREATION, Long.valueOf(childId));
        } catch (Exception e) {
            log.error("Error creating vault for child with id {}: {}", childId, e.getMessage());
            throw e;
        }
    }

    public VaultStatusDto getVaultStatus(String childId) {
        Child child = findByChildId(Long.valueOf(childId));
        return vaultService.getVaultStatusForChild(child);
    }

    public List<ChildDto> getChildrenForVaultProcessing() {
        List<Child> childToProcess = childRepository.getByVaultTransferStatus(EnumVaultTransferStatus.PENDING.toString());
        childToProcess.addAll(childRepository.getByVaultTransferStatus(EnumVaultTransferStatus.PROCESSING.toString()));
        return childToProcess.stream()
                .filter(c -> c.getVaultId() != null)
                .map(Child::toChildDto)
                .toList();
    }

    @Transactional
    public void updateVaultTransferStatus(ChildDto childDto, EnumVaultTransferStatus status) {
        Child child = findByChildId(childDto.getChildId());
        child.setVaultTransferStatus(status.toString());
    }

}
