// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.controller;

import com.docaposte.ase.config.security.SecurityContext;
import com.docaposte.ase.dto.PersonDto;
import com.docaposte.ase.dto.forms.AnswerFormDto;
import com.docaposte.ase.dto.forms.FormDto;
import com.docaposte.ase.manager.AutonomyManager;
import com.docaposte.ase.service.FormService;
import com.docaposte.ase.service.NotificationService;
import com.docaposte.ase.service.PermissionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(value = "/form", produces = "application/json")
@RequiredArgsConstructor
@Slf4j
public class FormController {

    private final FormService formsService;
    private final NotificationService notificationService;
    private final PermissionService permissionService;
    private final AutonomyManager autonomyManager;

    @PreAuthorize("hasAnyAuthority('AUTONOMY_ANSWER_VIEW', 'AUTONOMY_MANAGE_VIEW')")
    @GetMapping("/get")
    public ResponseEntity<FormDto> getFormById(@RequestParam Long formId) {
        log.info("Getting form with id: {} ",formId);
        return ResponseEntity.ok(formsService.getFormById(formId));
    }

    @PreAuthorize("hasAnyAuthority('AUTONOMY_ANSWER_VIEW')")
    @GetMapping("/answer/get")
    public ResponseEntity<AnswerFormDto> getFormToAnswer(@RequestParam Long answerformId) {
        log.info("Getting answerform with id: {} ",answerformId);
        AnswerFormDto answerForm = formsService.getAnswerFormFromId(answerformId, true);
        permissionService.checkUserHasRightsOnChild(SecurityContext.getUser().getIdUser(), answerForm.getChildId());
        return ResponseEntity.ok(answerForm);
    }

    @PreAuthorize("hasAnyAuthority('AUTONOMY_ANSWER_EDIT')")
    @PostMapping("/answer/confirm")
    public ResponseEntity<Boolean> confirmAnswer(@RequestBody AnswerFormDto answerFormDto) throws Exception {
        log.info("Confirm answer form with id: {} ", answerFormDto.getId());
        Boolean isUpdated = formsService.updateFormStatus(answerFormDto.getId());
        if (Boolean.TRUE.equals(isUpdated)) {
            notificationService.saveNotificationFormComplete(answerFormDto);
        }
        return ResponseEntity.ok(isUpdated);
    }

    @PreAuthorize("hasAnyAuthority('AUTONOMY_ANSWER_EDIT')")
    @PostMapping("/answer")
    public ResponseEntity<Boolean> updateAnswer(@RequestBody AnswerFormDto answerFormDto) throws Exception {
        log.info("Received answer for form: {}",answerFormDto.getFormId());
        return ResponseEntity.ok(formsService.updateAnswerForm(answerFormDto, SecurityContext.getUser()));
    }

    @PreAuthorize("hasAnyAuthority('AUTONOMY_ANSWER_VIEW')")
    @GetMapping("/answer/export")
    public byte[] exportAsWord(@RequestParam Long answerFormId){
        return autonomyManager.exportAsWord(answerFormId, SecurityContext.getUser());
    }

    @PreAuthorize("hasAnyAuthority('AUTONOMY_LIST_VIEW')")
    @GetMapping("/answers/all")
    public ResponseEntity<List<AnswerFormDto>> getAllShowableAnswerDto(){
        log.info("Get all form to answer");
        return ResponseEntity.ok(formsService.getAllFormToAnswer());
    }

    @PreAuthorize("hasAnyAuthority('AUTONOMY_ANSWER_VIEW')")
    @GetMapping("/childinfo")
    public ResponseEntity<PersonDto> getChildInfo(@RequestParam Long answerId){
        log.info("Get child info for form: {}", answerId);
        return ResponseEntity.ok(formsService.getChildInfoFromAnswerId(answerId, SecurityContext.getUser()));
    }

}


