// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.docaposte.ase.config.security.SecurityContext;
import com.docaposte.ase.dto.ProfessionalStructureDTO;
import com.docaposte.ase.dto.UserDto;
import com.docaposte.ase.entity.ChildProfessional;
import com.docaposte.ase.entity.Permission;
import com.docaposte.ase.entity.PermissionUserOverride;
import com.docaposte.ase.entity.Professional;
import com.docaposte.ase.entity.ProfessionalStructure;
import com.docaposte.ase.entity.Structure;
import com.docaposte.ase.entity.User;
import com.docaposte.ase.enums.EnumPermission;
import com.docaposte.ase.enums.EnumProfile;
import com.docaposte.ase.enums.EnumTypeProStructure;
import com.docaposte.ase.enums.PermissionOverrideType;
import com.docaposte.ase.enums.UserStatus;
import com.docaposte.ase.exception.KeycloakException;
import com.docaposte.ase.repository.PermissionUserOverrideRepository;
import com.docaposte.ase.repository.PersonRepository;
import com.docaposte.ase.repository.ProfessionalRepository;
import com.docaposte.ase.repository.ProfessionalStructureRepository;
import com.docaposte.ase.repository.StructureRepository;
import com.docaposte.ase.repository.UserRepository;

import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@AllArgsConstructor
@Slf4j
public class ProfessionalStructureService {
    public static final String STRUCTURE_TYPE = "STRUCTURE";
    public static final String OK = "OK";
    private final ProfessionalRepository professionalRepository;
    private final StructureRepository structureRepository;
    private final ProfessionalService professionalService;
    private final ProfessionalStructureRepository professionalStructureRepository;
    private final ChildProfessionalService childProfessionalService;
    private final PersonRepository personRepository;
    private final StructureService structureService;
    private final UserRepository userRepository;
    private final NextcloudUpdateService nextcloudUpdateService;
    private final PermissionService permissionService;
    private final PermissionUserOverrideRepository permissionUserOverrideRepository;

    @Transactional
    public ResponseEntity<String> ajouterOrUpdateEducateur(ProfessionalStructureDTO proStructureDto) throws KeycloakException {
        log.info("Add/Update educator or assistant for structure : [structureid : {}]",
                proStructureDto.getStructureId());
        if (StringUtils.isNotBlank(proStructureDto.getProfessionalEmail())) {
            proStructureDto.setProfessionalEmail(proStructureDto.getProfessionalEmail().toLowerCase().trim());
        }
        UserDto userDto = SecurityContext.getUser();
        boolean isUpdate = proStructureDto.getProfessionalId() != null;
        String entityName = "";
        // Vérification avant ajout
        if (!isUpdate) {
            String verificationMessage = checkToAddEducator(proStructureDto, userDto);
            if (!OK.equals(verificationMessage)) {
                log.info(verificationMessage);
                return ResponseEntity.badRequest().body(verificationMessage);
            }
            // Récupération de la structure
            Structure structure = structureRepository.findById(proStructureDto.getStructureId())
                    .orElseThrow(() -> new RuntimeException("Structure not found for ID: " + proStructureDto.getStructureId()));
            // Détermination du profil et du rôle
            String profileCode = getProfileStructure(proStructureDto.getStructureType().name());

            entityName = profileCode.equals(EnumProfile.EDUCATOR.name()) ?
                    EnumTypeProStructure.EDUCATOR.getProfile() : EnumTypeProStructure.ASSISTANT.getProfile();

            // Create pro and assign to structure
            Professional professionalSaved = professionalService.createProForStructure(
                    structure,
                    proStructureDto.getProfessionalEmail(),
                    proStructureDto.getProfessionalFirstName(),
                    proStructureDto.getProfessionalLastName(),
                    EnumProfile.valueOf(profileCode),
                    proStructureDto.getCity(),
                    false);
            // Associate Children
            handleChildAssociations(proStructureDto, professionalSaved);
            proStructureDto.setProfessionalId(professionalSaved.getId());

            ProfessionalStructure proStruct = professionalStructureRepository.findByStructureIdAndProfessionalId(structure.getId(), professionalSaved.getId());
            proStruct.setManageRight(proStructureDto.isDroitsGestion());
            professionalStructureRepository.save(proStruct);

            manageRight(professionalSaved, proStructureDto.isDroitsGestion());

        } else {

            Professional professional = professionalService.findById(proStructureDto.getProfessionalId());

            // Détermination du profil et du rôle
            String profileCode = getProfileStructure(proStructureDto.getStructureType().name());


            entityName = profileCode.equals(EnumProfile.EDUCATOR.name()) ?
                    EnumTypeProStructure.EDUCATOR.getProfile() : EnumTypeProStructure.ASSISTANT.getProfile();

            professionalService.updateProInDataBase(proStructureDto, professional, profileCode);

            childProfessionalService.deleteAllByProfessionalId(professional.getId());


            // Gestion des associations enfants
            handleChildAssociations(proStructureDto, professional);

            // Récupération de la structure
            Structure structure = structureRepository.findById(proStructureDto.getStructureId())
                    .orElseThrow(() -> new RuntimeException("Structure not found for ID: " + proStructureDto.getStructureId()));
            // Détermination du profil et du rôle

            ProfessionalStructure proStruct = professionalStructureRepository.findByStructureIdAndProfessionalId(structure.getId(), professional.getId());
            proStruct.setManageRight(proStructureDto.isDroitsGestion());
            professionalStructureRepository.save(proStruct);

            manageRight(professional, proStructureDto.isDroitsGestion());
        }

        // Message de confirmation
        String message = isUpdate
                ? entityName + " mis à jour avec succès !"
                : entityName + " ajouté avec succès !";

        log.info(message);
        return ResponseEntity.ok(message);
    }

    public void manageRight(Professional pro, Boolean isManageRight) {
        Permission permission = permissionService.findByPermissionCode(EnumPermission.STRUCTURE_EDIT.name());
        PermissionUserOverride override = permissionUserOverrideRepository.findByUserAndPermission(pro.getUser(), permission);
        if (BooleanUtils.isTrue(isManageRight) && override == null) {
            log.info("Add structure override permission for user {}", pro.getUser().getIdUser());
            permissionUserOverrideRepository.save(
                    PermissionUserOverride.builder()
                            .user(pro.getUser())
                            .permission(permission)
                            .overrideType(PermissionOverrideType.ALLOW)
                            .build()
            );
        } else if (BooleanUtils.isFalse(isManageRight) && override != null) {
            log.info("Remove structure override permission for user {}", pro.getUser().getIdUser());
            permissionUserOverrideRepository.delete(override);
        }
    }

    void deleteAllByProfessionalIdAndStructureId(Long proId, Long structId) {
        professionalStructureRepository.deleteAllByProfessionalIdAndStructureId(proId, structId);
    }

    @Transactional
    public void deleteEducatorOrAssistant(Long proId, Long structId) {
        log.info("Delete educator or assistant [proId : {}] for structure [structureId : {}]",
                proId,
                structId);

        Professional professional = professionalService.findById(proId);
        Structure structure = structureService.findById(structId)
                .orElseThrow(() -> new RuntimeException("Structure not found for ID: " + structId));
        User user = professional.getUser();

        //Delete all children Professional links
        childProfessionalService.deleteByProfessionalId(professional.getId());

        //Delete Professional Structure link
        deleteAllByProfessionalIdAndStructureId(professional.getId(), structure.getId());

        //Disable User
        user.setStatus(UserStatus.TO_LOCK);
        userRepository.save(user);
    }

    public String getProfileStructure(String structureType) {
        return STRUCTURE_TYPE.equals(structureType)
                ? EnumProfile.EDUCATOR.name()
                : EnumProfile.FAMILY_ASSISTANT.name();
    }

    /**
     * Gère l'association des enfants au professionnel.
     */
    private void handleChildAssociations(ProfessionalStructureDTO professionalDTO, Professional professional) {
        if (professionalDTO.getProfessionalId() != null) {
            childProfessionalService.deleteByProfessionalId(professionalDTO.getProfessionalId());
        }

        if (professionalDTO.getChildren() != null && !professionalDTO.getChildren().isEmpty()) {
            List<ChildProfessional> childProfessionals = professionalDTO.getChildren().stream()
                    .map(childDto -> new ChildProfessional(childDto.getChildId(), professional.getId(), false))
                    .collect(Collectors.toList());

            childProfessionalService.createAllChildPro(childProfessionals);
            nextcloudUpdateService.updateProChildren(professional.getId());
        }
    }

    public String checkToAddEducator(ProfessionalStructureDTO professionalDTO, UserDto userDto) {
        String email = professionalDTO.getProfessionalEmail();
        Long structureId = userDto.getStructureId();
        Structure structure = structureRepository.findById(structureId)
                .orElseThrow(() -> new RuntimeException("Structure not found for ID: " + structureId));

        // Vérifier si l'email existe déjà dans la table PRO pour ce département
        Optional<Professional> existingProfessional = professionalRepository.findByPersonEmailAndPersonDepartment(email, structure.getDepartment());

        if (existingProfessional.isPresent()) {
            Professional professional = existingProfessional.get();

            // Vérifier si ce professionnel est déjà lié à la structure
            boolean alreadyInStructure = professionalStructureRepository.existsByProfessionalIdAndStructureId(professional.getId(), structureId);

            if (alreadyInStructure) {
                return "Le compte est existant et actif";
            } else {
                return "L'email existe déjà dans le département, voir avec l'administrateur de l'application";
            }
        }

        // Vérifier si l'email existe dans un autre département
        if (personRepository.findByEmail(email) != null) {
            return "L'email existe déjà dans un autre département";
        }

        return "OK"; // Autorisation d'ajout
    }
}
