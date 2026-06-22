// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.service;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

import com.docaposte.ase.dto.forms.*;
import com.docaposte.ase.entity.*;
import com.docaposte.ase.entity.forms.*;
import com.docaposte.ase.enums.EnumProfile;
import com.docaposte.ase.repository.*;
import com.docaposte.ase.service.mappers.CommentaryMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import com.docaposte.ase.config.security.SecurityContext;
import com.docaposte.ase.dto.UserDto;
import com.docaposte.ase.enums.AnswerFormStatus;
import com.docaposte.ase.util.CommonUtils;

import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@AllArgsConstructor
@Slf4j
public class AnswerFormService {

    private final AnswerFormRepository answerFormRepository;
    private final ProfessionalService professionalService;
    private final ChildProfessionalService childProfessionalService;
    private final ChildService childService;
    private final ThematicSheetService thematicSheetService;
    private final FormRepository formRepository;
    private final FormService formService;
    private final UserService userService;
    private final ThematicSheetRepository thematicSheetRepository;
    private final ThematicFormRepository thematicFormRepository;
    private final CommentaryRepository commentaryRepository;
    private final FamilyService familyService;
    private final ChildFamilyService childFamilyService;
    private final PermissionService permissionService;

    public List<AnswerForm> getAllAnswerForms() {
        return answerFormRepository.findAll();
    }

    public List<AnswerForm> findAllByUserId(Long userID) {
        return answerFormRepository.findAllByChildId(userID);
    }

    public Optional<AnswerForm> getAnswerFormById(Long id) {
        return answerFormRepository.findById(id);
    }

    public AnswerForm saveAnswerForm(AnswerForm answerForm) {
        return answerFormRepository.save(answerForm);
    }

    public void deleteAnswerForm(Long id) {
        answerFormRepository.deleteById(id);
    }

    public AutonomyDto getData(String childId) {

        UserDto currentUser = SecurityContext.getUser();
        Professional professional = professionalService.findByUser(userService.findByIdUser(currentUser.getIdUser()));
        Family family = familyService.findByUser(userService.findByIdUser(currentUser.getIdUser()));

        if (professional != null) {
            return getDataForPro(childId, professional);
        } else if (family != null) {
            return getDataForFamily(childId, family);
        } else {
            throw new IllegalArgumentException("No professional id defined in the context");
        }
    }

    public Page<ChildrenFormDto> getChildrenForm(int page, int size, String childId) {

        UserDto currentUser = SecurityContext.getUser();

        Professional professional = professionalService.findByUser(userService.findByIdUser(currentUser.getIdUser()));
        Family family = familyService.findByUser(userService.findByIdUser(currentUser.getIdUser()));

        if (professional != null) {
            return getChildrenFormForPro(professional, childId, page, size);
        } else if (family != null) {
            return getChildrenFormForFamily(family, childId, page, size);
        } else {
            throw new IllegalArgumentException("No professional or parent id defined in the context");
        }
    }

    public AutonomyDto getDataForPro(String childId, Professional professional) {

        AutonomyDto autonomyDto = new AutonomyDto();

        List<ChildProfessional> childProfessionals = new ArrayList<>();
        if(childId.isEmpty()) {
            childProfessionals.addAll(childProfessionalService.findByProfessionalId(professional.getId()));
        } else {
            childProfessionals.add(childProfessionalService.findByProfessionalIdAndChildId(
                    professional.getId(), Long.parseLong(childId)));
        }

        List<ChildAutonomyDto> childrenDto = childProfessionals.stream()
                .filter(Objects::nonNull)
                .filter(childPro -> CommonUtils.hasAgeForAutonomy(childPro.getChild().toChildDto()))
                .map(childPro -> ChildAutonomyDto.builder()
                        .childId(childPro.getChildId())
                        .childName(childService.findByChildId(childPro.getChildId()).getFirstAndLastName())
                        .build()).filter(Objects::nonNull).collect(Collectors.toList());

        Department department = professional.getPerson().getDepartment();

        List<ThematicListDto> thematicList = thematicSheetService.findAllByDepartment(department)
                .stream()
                .map(thematicSheet -> ThematicListDto.builder()
                        .thematicId(thematicSheet.getId())
                        .thematic(thematicSheet.getTitle())
                        .build())
                .collect(Collectors.toList());

        autonomyDto.setThematicList(thematicList);
        autonomyDto.setChildren(childrenDto);

        return autonomyDto;
    }

    public AutonomyDto getDataForFamily(String childId, Family family) {

        AutonomyDto autonomyDto = new AutonomyDto();

        List<ChildFamily> childFamilies = childId.isEmpty() ?
                childFamilyService.findAllByFamilyIdAndParentalAuthority(
                        family.getFamilyId(), true) :
                childFamilyService.findAllByFamilyIdAndChildId(
                        family.getFamilyId(), Long.parseLong(childId));

        List<ChildAutonomyDto> childrenDto = childFamilies.stream()
                .filter(childFamily -> CommonUtils.hasAgeForAutonomy(childFamily.getChild().toChildDto()))
                .map(childFamily -> ChildAutonomyDto.builder()
                        .childId(childFamily.getChildId())
                        .childName(childService.findByChildId(childFamily.getChildId()).getFirstAndLastName())
                        .build()).filter(Objects::nonNull).toList();

        Department department = family.getPerson().getDepartment();

        List<ThematicListDto> thematicList = thematicSheetService.findAllByDepartment(department)
                .stream()
                .map(thematicSheet -> ThematicListDto.builder()
                        .thematicId(thematicSheet.getId())
                        .thematic(thematicSheet.getTitle())
                        .build())
                .collect(Collectors.toList());

        autonomyDto.setThematicList(thematicList);
        autonomyDto.setChildren(childrenDto);

        return autonomyDto;
    }

    public Page<ChildrenFormDto> getChildrenFormForPro(
            Professional professional, String childId,
            int page, int size) {

        List<ChildrenFormDto> childrenList = new ArrayList<>();

        List<ChildProfessional> childProfessionals = new ArrayList<>();
        if(childId.isEmpty()) {
            childProfessionals.addAll(childProfessionalService.findByProfessionalId(professional.getId()));
        } else {
            childProfessionals.add(childProfessionalService.findByProfessionalIdAndChildId(
                    professional.getId(), Long.parseLong(childId)));
        }

        childProfessionals.stream()
                .filter(it -> CommonUtils.hasAgeForAutonomy(it.getChild().toChildDto()))
                .forEach(childrenPro -> {
                    Child child = childService.findByChildId(childrenPro.getChildId());
                    List<AnswerForm> answerFormList = findAllByUserId(child.getChildId());
                    if (answerFormList.isEmpty()) {
                        childrenList.add(ChildrenFormDto.builder()
                                .childId(child.getChildId())
                                .childName(child.getFirstAndLastName())
                                .sentDate(null)
                                .status(AnswerFormStatus.NONE.getStatus())
                                .startedDate(null)
                                .endedDate(null)
                                .formName(null)
                                .formId(null)
                                .childAge((CommonUtils.calculateAgeChild(child.getDateOfBirth())))
                                .answerFormId(null)
                                .build());
                    } else {
                        answerFormList.forEach(answerForm -> childrenList.add(ChildrenFormDto.builder()
                                .childId(child.getChildId())
                                .childName(child.getFirstAndLastName())
                                .sentDate(answerForm.getSentDate())
                                .status(getStatus(answerForm.getStatus()))
                                .startedDate(answerForm.getStartedDate())
                                .endedDate(answerForm.getEndedDate())
                                .formName(formService.getFormById(answerForm.getFormId()).getTitle())
                                .formId(formService.getFormById(answerForm.getFormId()).getId())
                                .childAge((CommonUtils.calculateAgeChild(child.getPerson().getDateOfBirth())))
                                .answerFormId(answerForm.getId())
                                .build()));
                    }
                });

        return new PageImpl<>(childrenList, PageRequest.of(page, size), childrenList.size());
    }

    public Page<ChildrenFormDto> getChildrenFormForFamily(
            Family family, String childId,
            int page, int size) {

        List<ChildrenFormDto> childrenList = new ArrayList<>();

        List<ChildFamily> childFamily;

        String profileCode = family.getUser().getProfile().getProfileCode();

        if (!childId.isEmpty()) {
            childFamily = childFamilyService.findAllByFamilyIdAndChildId(
                    family.getFamilyId(), Long.parseLong(childId));
        } else if (profileCode.equals(EnumProfile.SUPERVISOR.name())
                || profileCode.equals(EnumProfile.TRUSTED_THIRD_PARTY.name())) {
            childFamily = childFamilyService.findByFamilyId(family.getFamilyId());
        } else {
            childFamily = childFamilyService.findAllByFamilyIdAndParentalAuthority(
                    family.getFamilyId(), true);
        }

        childFamily.stream()
                .filter(it -> CommonUtils.hasAgeForAutonomy(it.getChild().toChildDto()))
                .forEach(childrenFamily -> {
                    Child child = childService.findByChildId(childrenFamily.getChildId());
                    List<AnswerForm> answerFormList = findAllByUserId(child.getChildId());
                    if (answerFormList.isEmpty()) {
                        childrenList.add(ChildrenFormDto.builder()
                                .childId(child.getChildId())
                                .childName(child.getFirstAndLastName())
                                .sentDate(null)
                                .status(AnswerFormStatus.NONE.getStatus())
                                .startedDate(null)
                                .endedDate(null)
                                .formName(null)
                                .formId(null)
                                .childAge((CommonUtils.calculateAgeChild(child.getDateOfBirth())))
                                .answerFormId(null)
                                .build());
                    } else {
                        answerFormList.forEach(answerForm -> childrenList.add(ChildrenFormDto.builder()
                                .childId(child.getChildId())
                                .childName(child.getFirstAndLastName())
                                .sentDate(answerForm.getSentDate())
                                .status(getStatus(answerForm.getStatus()))
                                .startedDate(answerForm.getStartedDate())
                                .endedDate(answerForm.getEndedDate())
                                .formName(formService.getFormById(answerForm.getFormId()).getTitle())
                                .formId(formService.getFormById(answerForm.getFormId()).getId())
                                .childAge((CommonUtils.calculateAgeChild(child.getPerson().getDateOfBirth())))
                                .answerFormId(answerForm.getId())
                                .build()));
                    }
                });

        List<ChildrenFormDto> dtoList = new ArrayList<>(childrenList);
        return new PageImpl<>(dtoList, PageRequest.of(page, size), childrenList.size());
    }

    public String getStatus(AnswerFormStatus status) {
        switch (status) {
            case NOT_STARTED:
                return "Non_commencé";
            case STARTED:
                return "En_cours";
            case FINISHED:
                return "Finalisé";
            default:
                return "Non défini";
        }
    }

    @Transactional
    public List<AnswerFormDto> createForm(InvitationDto invitationDto) {
        UserDto currentUser = SecurityContext.getUser();

        Professional pro = professionalService.
                findByUser(userService.findByIdUser(currentUser.getIdUser()));

        //we generate a new form
        Form finalForm = formRepository.save(Form.builder()
                .title(invitationDto.getPurpose())
                .user(professionalService.findByUser(userService.findByIdUser(currentUser.getIdUser())).getUser())
                .build());

        //we associate the thematic sheets to the form
        for (ThematicListDto thematicListDto : invitationDto.getThematicList()) {
            if (thematicSheetRepository.findById(thematicListDto.getThematicId()).isEmpty()) {
                throw new IllegalArgumentException("Thematic sheet not found");
            }
            Optional<ThematicSheet> thematicSheetToFind = thematicSheetRepository.findById(thematicListDto.getThematicId());
            if (thematicSheetToFind.isPresent()) {
                thematicFormRepository.save(ThematicForm.builder()
                        .form(finalForm)
                        .thematicSheet(thematicSheetRepository.findById(thematicListDto.getThematicId()).isPresent()
                                ? thematicSheetToFind.get()
                                : null)
                        .build());
            } else {
                throw new IllegalArgumentException("Thematic sheet not found");
            }
        }

        List<AnswerForm> answerForms = invitationDto.getChildren()
                .stream()
                .map(child -> AnswerForm.builder()
                        .childId(child.getChildId())
                        .formId(finalForm.getId())
                        .sentDate(invitationDto.getSentDate())
                        .status(AnswerFormStatus.NOT_STARTED)
                        .proId(pro.getId())
                        .build())
                .collect(Collectors.toList());

        answerFormRepository.saveAll(answerForms);

        return answerForms.stream()
                .map(answerForm -> AnswerFormDto.builder()
                        .id(answerForm.getId())
                        .formId(answerForm.getFormId())
                        .childId(answerForm.getChildId())
                        .proId(answerForm.getProId())
                        .status(answerForm.getStatus())
                        .build())
                .collect(Collectors.toList());
    }

    public Boolean isFormToAnswer(Long childId) {
        if (childId != null) {
            return !this.answerFormRepository.findAllByChildId(childId).isEmpty();
        }
        return false;
    }

    @Transactional
    public boolean saveComments(List<CommentaryDto> commentaryDtoList, Long userId) {
        Professional professional = professionalService.findByUserId(userId);
        for (CommentaryDto commentaryDto : commentaryDtoList) {
            AnswerForm answerForm = answerFormRepository.findById(commentaryDto.getAnswerFormId()).get();
            permissionService.checkUserHasRightsOnChild(userId, answerForm.getChildId());
            log.info("Saving Comments for AnswerForm : {}", commentaryDto.getAnswerFormId());
            //edit commentary if already exist
            if (commentaryDto.getId() != null) {
                if (commentaryDto.getCommentary() == null) {
                    commentaryRepository.deleteById(commentaryDto.getId());
                } else {
                    Commentary com = commentaryRepository.findById(commentaryDto.getId()).get();
                    com.setComment(commentaryDto.getCommentary());
                    com.setCreatedDate(Instant.now());
                    commentaryRepository.save(com);
                }
            }
            //we create it
            else {
                switch (commentaryDto.getType()) {
                    case ANSWER_GENERAL,ANSWER_ACTION:
                        commentaryRepository.save(Commentary.builder()
                                .comment(commentaryDto.getCommentary())
                                .thematicSheet(null)
                                .answerForm(answerForm)
                                .author(professional)
                                .createdDate(Instant.now())
                                .commentaryType(commentaryDto.getType())
                                .build());
                        break;
                    default:
                        commentaryRepository.save(Commentary.builder()
                                .comment(commentaryDto.getCommentary())
                                .thematicSheet(thematicSheetRepository.findById(commentaryDto.getThematicSheetId()).get())
                                .answerForm(answerForm)
                                .createdDate(Instant.now())
                                .author(professional)
                                .commentaryType(commentaryDto.getType())
                                .build());

                }
            }
        }
        return true;
    }

    public List<CommentaryDto> getCommentsFromAnswer(Long answerformId, Long userId) {
        AnswerForm answerForm = answerFormRepository.getReferenceById(answerformId);
        permissionService.checkUserHasRightsOnChild(userId, answerForm.getChildId());
        List<Commentary> commentaries = this.commentaryRepository.getCommentariesByAnswerForm(answerForm);
        return commentaries.stream()
                .map(CommentaryMapper::toDto)
                .toList();
    }
}