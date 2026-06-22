// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.manager;

import com.docaposte.ase.config.security.SecurityContext;
import com.docaposte.ase.dto.*;
import com.docaposte.ase.entity.*;
import com.docaposte.ase.enums.*;
import com.docaposte.ase.exception.KeycloakException;
import com.docaposte.ase.service.*;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.RandomStringUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
@AllArgsConstructor
public class StructureManager {

    private final ProfessionalService professionalService;
    private final ProfessionalStructureService professionalStructureService;
    private final StructureService structureService;
    private final ProfileService profileService;
    private final PermissionService permissionService;
    private final ChildProfessionalService childProfessionalService;
    private final NextcloudUpdateService nextcloudUpdateService;
    private PersonService personService;
    private ChildStructureService childStructureService;

    @Transactional
    public CreateProfessionalResponse createUpdateProfessional(ProfessionalStructureDTO proStructureDto) throws KeycloakException {
        log.info("Add/Update educator or assistant for structure : {}", proStructureDto.getStructureId());
        boolean sourceDepartment = false;

        checkProfile(proStructureDto);

        if (StringUtils.isNotBlank(proStructureDto.getProfessionalEmail())) {
            proStructureDto.setProfessionalEmail(proStructureDto.getProfessionalEmail().toLowerCase().trim());
        }
        boolean isCreation = proStructureDto.getProfessionalId() == null;
        String entityName = "";
        // Vérification avant ajout
        if (isCreation) {
            Professional professional = null;
            try {
                professional = checkToAddProfessional(proStructureDto);
            } catch (Exception e) {
                log.info(e.getMessage());
                return CreateProfessionalResponse.builder()
                        .error(true)
                        .message(e.getMessage())
                        .build();
            }
            // Récupération de la structure
            Structure structure = structureService.findById(proStructureDto.getStructureId());

            // Create pro and assign to structure
            if (professional == null) {
                professional = professionalService.createProForStructure(
                        structure,
                        proStructureDto.getProfessionalEmail(),
                        proStructureDto.getProfessionalFirstName(),
                        proStructureDto.getProfessionalLastName(),
                        EnumProfile.valueOf(proStructureDto.getProfileCode()),
                        proStructureDto.getCity(),
                        sourceDepartment, true);
                professionalStructureService.assignProfessionalWithStructure(structure, professional, sourceDepartment);
            } else {
                professional.getUser().setStatus(UserStatus.ACTIVE);
                professionalStructureService.assignProfessionalWithStructure(structure, professional, sourceDepartment);
            }
            // Associate Children
            handleChildAssociations(proStructureDto, professional);
            proStructureDto.setProfessionalId(professional.getId());

            ProfessionalStructure proStruct = professionalStructureService.findByStructureIdAndProfessionalId(structure.getId(), professional.getId());
            proStruct.setManageRight(proStructureDto.isDroitsGestion());
            professionalStructureService.save(proStruct);

            manageRight(professional, proStructureDto.isDroitsGestion());

        } else {
            ProfessionalStructure proStructure = professionalStructureService.findByStructureIdAndProfessionalId(
                    proStructureDto.getStructureId(), proStructureDto.getProfessionalId());
            Professional professional = proStructure.getProfessional();
            Structure structure = proStructure.getStructure();

            professionalService.updateProInDataBase(proStructureDto, professional);
            updateProfessionalProfile(proStructure, professional, EnumProfile.valueOf(proStructureDto.getProfileCode()));

            // Gestion des associations enfants
            handleChildAssociations(proStructureDto, professional);

            // Récupération de la structure
            // Détermination du profil et du rôle

            proStructure.setManageRight(proStructureDto.isDroitsGestion());
            professionalStructureService.save(proStructure);

            manageRight(professional, proStructureDto.isDroitsGestion());
        }

        // Message de confirmation
        String message = isCreation
                ? entityName + " mis à jour avec succès !"
                : entityName + " ajouté avec succès !";

        log.info(message);
        return CreateProfessionalResponse.builder().message(message).build();
    }

    private CreateProfessionalResponse buildResponseProAlreadyExists(Professional professional) {
        return CreateProfessionalResponse.builder()
                .professional(ProfessionalStructureDTO.builder()
                        .professionalFirstName(professional.getFirstName())
                        .professionalLastName(professional.getLastName())
                        .profileCode(professional.getUser().getProfile().getProfileCode())
                        .build())
                .message("USER_EXISTS")
                .build();
    }

    public CreateProfessionalResponse getExistingProfessional(ProfessionalStructureDTO proStructureDto) {
        try {
            Professional professional = checkToAddProfessional(proStructureDto);
            if (professional != null) {
                return buildResponseProAlreadyExists(professional);
            }
            return CreateProfessionalResponse.builder().build();
        } catch (Exception e) {
            log.info(e.getMessage());
            return CreateProfessionalResponse.builder()
                    .error(true)
                    .message(e.getMessage())
                    .build();
        }
    }

    private void checkProfile(ProfessionalStructureDTO proStructureDto) {
        Profile profile = profileService.findByProfileCode(proStructureDto.getProfileCode());
        if (profile == null
                || EnumProfile.valueOf(profile.getProfileCode()) == EnumProfile.ADMIN
                || profile.getProfileType() != EnumProfileType.PROFESSIONAL) {
            throw new AccessDeniedException("Access denied : wrong profile code");
        }
        if (EnumProfile.valueOf(profile.getProfileCode()) != EnumProfile.FAMILY_ASSISTANT) {
            proStructureDto.setCity(null);
        }
    }

    private void updateProfessionalProfile(ProfessionalStructure proStructure, Professional professional, EnumProfile profileCode) {
        EnumProfile actualProfileCode = EnumProfile.valueOf(professional.getUser().getProfile().getProfileCode());
        if (!actualProfileCode.equals(profileCode)) {
            professional.getUser().setProfile(profileService.findByProfileCode(profileCode));
            log.info("Update professional {} with profile {}",
                    professional.getUser().getIdUser(),
                    professional.getUser().getProfile().getProfileCode());
        }
    }

    public void manageRight(Professional pro, Boolean isManageRight) {
        Permission permission = permissionService.findByPermissionCode(EnumPermission.STRUCTURE_EDIT.name());
        PermissionUserOverride override = permissionService.findByUserAndPermission(pro.getUser(), permission);
        if (BooleanUtils.isTrue(isManageRight) && override == null) {
            log.info("Add structure override permission for user {}", pro.getUser().getIdUser());
            permissionService.save(
                    PermissionUserOverride.builder()
                            .user(pro.getUser())
                            .permission(permission)
                            .overrideType(PermissionOverrideType.ALLOW)
                            .build()
            );
        }
    }

    @Transactional
    public void deleteProfessional(Long proId, Long structureId) {
        log.info("Delete professional {} for structure {}", proId, structureId);
        Professional professional = professionalService.findById(proId);
        Structure structure = structureService.findById(structureId);
        User user = professional.getUser();

        //Delete all children Professional links for this structure
        List<ChildProfessional> proStructureList =
                childProfessionalService.findChildrenByProfessionalAndStructure(professional.getId(), structureId);
        proStructureList.forEach(childProfessionalService::delete);

        //Delete Professional Structure link
        professionalStructureService.deleteAllByProfessionalIdAndStructureId(professional.getId(), structure.getId());
    }

    /**
     * Gère l'association des enfants au professionnel.
     */
    private void handleChildAssociations(ProfessionalStructureDTO professionalDTO, Professional professional) {
        childProfessionalService.deleteByProIdAndSourceDepartment(professional.getId(), false);
        List<Long> alreadyExistingChildrenIds =
                childProfessionalService.findByProfessionalIdAndSourceDepartment(professional.getId(), true)
                        .stream().map(ChildProfessional::getChildId).collect(Collectors.toList());

        if (professionalDTO.getChildren() != null && !professionalDTO.getChildren().isEmpty()) {
            List<ChildProfessional> childProfessionals = professionalDTO.getChildren().stream()
                    .filter(childProfessional -> !alreadyExistingChildrenIds.contains(childProfessional.getChildId()))
                    .map(childDto -> new ChildProfessional(childDto.getChildId(), professional.getId(), false))
                    .collect(Collectors.toList());
            childProfessionalService.createAllChildPro(childProfessionals);
            nextcloudUpdateService.updateProChildren(professional.getId());
        }
    }

    public Professional checkToAddProfessional(ProfessionalStructureDTO professionalDTO) {
        String email = professionalDTO.getProfessionalEmail();
        Long structureId = professionalDTO.getStructureId();
        Structure structure = structureService.findById(structureId);

        // Vérifier si l'email existe déjà dans la table PRO pour ce département
        Optional<Professional> existingProfessional = professionalService.findByPersonEmailAndPersonDepartment(email, structure.getDepartment());

        if (existingProfessional.isPresent()) {
            Professional professional = existingProfessional.get();
            // Vérifier si ce professionnel est déjà lié à la structure
            ProfessionalStructure structurePro = professionalStructureService.findByStructureIdAndProfessionalId(structureId, professional.getId());
            if (structurePro != null) {
                throw new RuntimeException("Le professionel est déjà actif dans cette structure");
            }
            return professional;
        } else if (personService.findByEmail(email) != null) {
            throw new RuntimeException("L'email est déjà utilisée dans un autre département");
        }
        return null;
    }

    public void checkStructurePermission(Professional pro) {
        if (EnumProfile.valueOf(pro.getUser().getProfile().getProfileCode()) != EnumProfile.STRUCTURE_MANAGER) {
            manageRight(pro, true);
        }
    }

    @Transactional
    public List<StructureDto> getStructuresWithAdminRights(Long userId) {
        List<ProfessionalStructure> professionalStructures = professionalStructureService.findAllByUserId(userId);
        List<StructureDto> structures = professionalStructures.stream()
                .filter(s -> BooleanUtils.isTrue(s.getManageRight()))
                .map(ps -> {
                    StructureDto dto = ps.getStructure().toDto();
                    dto.setManageRight(ps.getManageRight());
                    return dto;
                }).toList();
        Map<Long, StructureDto> structureMap = structures
                .stream()
                .filter(structure -> structure.isStructure())
                .collect(Collectors.toMap(s -> s.getId(), s -> s));
        structures.stream()
                .filter(s -> s.getType() == EnumStructureType.UNIT && s.getParentStructureId() != null)
                .forEach(s -> {
                    StructureDto parentStructure = structureMap.get(s.getParentStructureId());
                    if (parentStructure != null) {
                        parentStructure.getUnitList().add(s);
                    } else {
                        StructureDto structure = structureService.findById(s.getParentStructureId()).toDto();
                        structure.getUnitList().add(s);
                        structureMap.put(s.getParentStructureId(), structure);
                    }
                });
        return structureMap.values().stream().toList();
    }

    public List<StructureDto> getStructuresByUserId(Long userId) {
        List<ProfessionalStructure> professionalStructures = professionalStructureService.findAllByUserId(userId);
        return professionalStructures.stream()
                .map(ps -> {
                    StructureDto dto = ps.getStructure().toDto();
                    dto.setManageRight(ps.getManageRight());
                    return dto;
                }).toList();
    }

    private StructureDto getStructureByUserIdAndStructureId(Long userId, Long structureId) {
        return getStructuresByUserId(userId).stream()
                .filter(s -> s.getId().equals(structureId))
                .findAny().orElse(null);
    }

    @Transactional
    public StructureDto createStructureUnit(ProfessionalStructureDTO proStructure, UserDto user) {
        Professional pro = professionalService.findByUserId(user.getIdUser());
        //Create the new unit
        Structure structure = Structure.builder()
                .structureName(proStructure.getStructureName())
                .createdDate(Instant.now())
                .sourceDepartment(false)
                .type(EnumStructureType.UNIT)
                .parentStructureId(proStructure.getStructureId())
                .department(pro.getDepartment())
                .externalId(RandomStringUtils.secure().nextNumeric(15))
                .build();
        structureService.save(structure);

        //Add children in the new unit
        proStructure.getChildren().forEach(childDto -> {
            ChildStructure childStructure = ChildStructure.builder()
                    .childId(childDto.getChildId())
                    .sourceDepartment(false)
                    .createdDate(Instant.now())
                    .structureId(structure.getId())
                    .build();
            childStructureService.save(childStructure);
        });

        //Every admin of the structure can manage the unit
        professionalStructureService.findAllByStructureId(proStructure.getStructureId())
                .stream()
                .filter(ps -> BooleanUtils.isTrue(ps.getManageRight()))
                .forEach(ps -> {
                    ProfessionalStructure professionalStructure = ProfessionalStructure.builder()
                            .structureId(structure.getId())
                            .professionalId(ps.getProfessionalId())
                            .sourceDepartment(false)
                            .manageRight(true)
                            .build();
                    professionalStructureService.save(professionalStructure);
                    assignChildrenToManager(structure, pro, false);
                });
        return structure.toDto();
    }

    @Transactional
    public void updateStructureUnit(ProfessionalStructureDTO professionalStructureDTO, UserDto user) {
        Long structureId = professionalStructureDTO.getStructureId();
        Structure structure = structureService.findById(structureId);
        structure.setStructureName(professionalStructureDTO.getStructureName());
        Professional pro = professionalService.findByUserId(user.getIdUser());
        ProfessionalStructure proStructureUser =
                professionalStructureService.findByStructureIdAndProfessionalId(structureId, pro.getId());
        if (proStructureUser == null || !BooleanUtils.isTrue(proStructureUser.getManageRight())
                || proStructureUser.getStructure().isSourceDepartment()) {
            throw new AccessDeniedException("User ins not allowed to delete this structure");
        }
        Set<Long> existingIds = childStructureService.findByStructureId(structureId)
                .stream().map(ChildStructure::getChildId).collect(Collectors.toSet());
        Set<Long> newIds = professionalStructureDTO.getChildren()
                .stream().map(ChildDto::getChildId).collect(Collectors.toSet());

        //Add new ones
        var toAdd = new HashSet<>(newIds);
        toAdd.removeAll(existingIds);
        toAdd.forEach(childId -> {
            ChildStructure childStructure = ChildStructure.builder()
                    .childId(childId)
                    .sourceDepartment(false)
                    .createdDate(Instant.now())
                    .structureId(structureId)
                    .build();
            childStructureService.save(childStructure);
        });

        //Remove
        var toRemove = new HashSet<>(existingIds);
        toRemove.removeAll(newIds);
        toRemove.forEach(childId -> {
            ChildStructure childStructure = childStructureService.findByChildIdAndStructureId(childId, structureId);
            if (childStructure != null) {
                childStructureService.delete(childStructure);
            }
            professionalStructureService.findAllByStructureId(structureId).forEach(proStructure -> {
                List<ChildProfessional> childProList =
                        childProfessionalService.findChildrenByProfessionalAndStructure(proStructure.getProfessionalId(), structureId);
                childProList.stream()
                        .filter(cp -> !cp.isSourceDepartment())
                        .filter(cp -> cp.getChildId().equals(childId))
                        .forEach(childProfessionalService::delete);
            });
        });
    }

    @Transactional
    public void deleteStructureUnit(Long structureId, UserDto user) {
        Structure structure = structureService.findById(structureId);
        Professional pro = professionalService.findByUserId(user.getIdUser());
        ProfessionalStructure proStructureUser =
                professionalStructureService.findByStructureIdAndProfessionalId(structureId, pro.getId());
        if (proStructureUser == null || !BooleanUtils.isTrue(proStructureUser.getManageRight())
                || proStructureUser.getStructure().isSourceDepartment()) {
            throw new AccessDeniedException("User ins not allowed to delete this structure");
        }
        professionalStructureService.findAllByStructureId(structureId).forEach(proStructure -> {
            List<ChildProfessional> childProList =
                    childProfessionalService.findChildrenByProfessionalAndStructure(proStructure.getProfessionalId(), structureId);
            childProList.stream()
                    .filter(cp -> !cp.isSourceDepartment())
                    .forEach(childProfessionalService::delete);
            professionalStructureService.delete(proStructure);
        });
        childStructureService.findByStructureId(structureId)
                .forEach(childStructureService::delete);
        structureService.delete(structure);
    }

    public List<ChildDto> getChildByStructure(Long structureId) {
        Long userId = SecurityContext.getUser().getIdUser();
        StructureDto structure = getStructureByUserIdAndStructureId(userId, structureId);
        if (structure == null) {
            //Check if structure is a parent structure of unit of the user
            boolean structureIsParentOfUnit = getStructuresByUserId(userId)
                    .stream()
                    .filter(s -> BooleanUtils.isTrue(s.getManageRight()))
                    .anyMatch(s -> structureId.equals(s.getParentStructureId()));
            if (!structureIsParentOfUnit) {
                throw new AccessDeniedException("User not allowed to access this structure");
            }
        } else if (!BooleanUtils.isTrue(structure.getManageRight())) {
            throw new AccessDeniedException("User not allowed to access this structure");
        }
        return childStructureService.findChildrenByStructureId(structureId)
                .stream()
                .map(Child::toChildDto)
                .toList();
    }


    public Page<ProfessionalStructureDTO> getProfessionalStructures(Long structureId, String searchValue, Pageable pageable) {
        UserDto currentUser = SecurityContext.getUser();
        StructureDto structure = getStructureByUserIdAndStructureId(currentUser.getIdUser(), structureId);
        Page<ProfessionalStructureDTO> professionalStructures = professionalStructureService.
                findByTypeStructure(searchValue, structure.getId(), pageable);

        professionalStructures.forEach(dto -> {
            List<ChildDto> children =
                    childProfessionalService.findChildrenByProfessionalAndStructure(dto.getProfessionalId(), structureId)
                            .stream()
                            .map(cp -> {
                                ChildDto childDto = cp.getChild().toChildDto();
                                childDto.setSourceDepartment(dto.getSourceDepartment());
                                return childDto;
                            }).toList();
            dto.setChildren(children);
        });

        return professionalStructures;
    }

    public List<ProfileDto> getStructureProfiles() {
        List<EnumProfile> visibleProfiles = List.of(EnumProfile.UNIT_MANAGER,
                EnumProfile.COORDINATOR,
                EnumProfile.FAMILY_ASSISTANT,
                EnumProfile.EDUCATOR);
        List<ProfileDto> profiles = profileService.findAll()
                .stream().map(Profile::toDto).toList();
        profiles.stream()
                .filter(p -> visibleProfiles.contains(p.getCode()))
                .forEach(p -> p.setVisible(true));
        return profiles;
    }

    /**
     * The rule to apply when a structure manager is not in the CSV structure file :
     * - If the pro is related with children when remove the admin rights
     * - otherwise the pro is removed from the structures and units
     */
    public void removeManagersWithoutRights(Structure structure, Professional proManager) {
        professionalStructureService.findAllByStructureId(structure.getId())
                .stream()
                .filter(proStructure -> proStructure.getStructure().isStructure())
                .filter(proStructure -> BooleanUtils.isTrue(proStructure.getSourceDepartment()))
                .forEach(proStructure -> {
                    Professional pro = proStructure.getProfessional();
                    if (proManager == null
                            || !proManager.getPerson().getEmail().equalsIgnoreCase(pro.getEmail())) {
                        deleteProIfNoChildrenLinked(pro, structure);
                        if (structure.getType() == EnumStructureType.STRUCTURE) {
                            //Repeat for sub units
                            structureService.getByParentStructureId(structure.getId())
                                    .stream()
                                    .filter(unit -> unit.getType() == EnumStructureType.UNIT)
                                    .forEach(unit -> deleteProIfNoChildrenLinked(pro, unit));
                        }
                    }
                });
    }

    private void deleteProIfNoChildrenLinked(Professional pro, Structure structure) {
        List<ChildProfessional> children =
                childProfessionalService.findChildrenByProfessionalAndStructure(pro.getId(), structure.getId());
        if (children.isEmpty()) {
            //Remove User from structure because no children and not manager anymore
            deleteProfessional(pro.getId(), structure.getId());
        } else {
            //Remove admin rights
            log.info("Removing manage rights of pro {} from the structure {}", pro.getId(), structure.getId());
            ProfessionalStructure proStructure =
                    professionalStructureService.findByStructureIdAndProfessionalId(structure.getId(), pro.getId());
            if (proStructure != null) {
                proStructure.setManageRight(false);
                proStructure.setSourceDepartment(false);
            }
        }
    }

    public void assignChildrenToManager(Structure structure, Professional pro, boolean sourceDepartment) {
        childStructureService.findChildrenByStructureId(structure.getId())
                .stream()
                .forEach(child -> {
                    childProfessionalService.createChildPro(child, pro, sourceDepartment);
                });
    }

    public void assignChildToManagers(Child child, Structure structure) {
        List<ProfessionalStructure> prosInStruct = professionalStructureService.findAllByStructureId(structure.getId());
        professionalStructureService.findAllByStructureId(structure.getId())
                .stream()
                .filter(ps -> BooleanUtils.isTrue(ps.getManageRight()))
                .forEach(ps -> {
                    childProfessionalService.createChildPro(child, ps.getProfessional(), false);
                });
    }
}
