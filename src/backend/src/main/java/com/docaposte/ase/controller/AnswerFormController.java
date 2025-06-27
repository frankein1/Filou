// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.controller;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.docaposte.ase.config.security.SecurityContext;
import com.docaposte.ase.dto.forms.AnswerFormDto;
import com.docaposte.ase.dto.forms.AutonomyDto;
import com.docaposte.ase.dto.forms.ChildrenFormDto;
import com.docaposte.ase.dto.forms.CommentaryDto;
import com.docaposte.ase.dto.forms.InvitationDto;
import com.docaposte.ase.service.AnswerFormService;
import com.docaposte.ase.service.NotificationService;
import com.docaposte.ase.service.PermissionService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping(value = "/answer-form", produces = "application/json")
public class AnswerFormController {

    private final AnswerFormService answerFormService;
    private final NotificationService notificationService;
    private final PermissionService permissionService;

    @PreAuthorize("hasAnyAuthority('AUTONOMY_MANAGE_VIEW')")
    @GetMapping("/get-children-form")
    public ResponseEntity<Page<ChildrenFormDto>> getChildrenForm(int page, int size, String childId) {
        permissionService.checkUserHasRightsOnChild(SecurityContext.getUser().getIdUser(), childId);
        return ResponseEntity.ok(answerFormService.getChildrenForm(page, size, childId));
    }

    @PreAuthorize("hasAnyAuthority('AUTONOMY_MANAGE_VIEW')")
    @GetMapping("/get-data")
    public ResponseEntity<AutonomyDto> getData(String childId) {
        permissionService.checkUserHasRightsOnChild(SecurityContext.getUser().getIdUser(), childId);
        return ResponseEntity.ok(answerFormService.getData(childId));
    }

    @PreAuthorize("hasAnyAuthority('AUTONOMY_MANAGE_EDIT')")
    @PostMapping("/send-invitation")
    public void sendInvitation(@RequestBody InvitationDto invitationDto) {
        List<AnswerFormDto> answerForms = answerFormService.createForm(invitationDto);
        notificationService.saveNotificationInvitation(answerForms);
    }

    @PreAuthorize("hasAnyAuthority('AUTONOMY_ANSWER_COMMENT_EDIT')")
    @GetMapping("/comments")
    public ResponseEntity<List<CommentaryDto>> getCommentsFromAnswer(@RequestParam Long answerformId){
        log.info("Get comments from answer with id: {}", answerformId);
        return ResponseEntity.ok(answerFormService.getCommentsFromAnswer(answerformId, SecurityContext.getUser().getIdUser()));
    }

    @PreAuthorize("hasAnyAuthority('AUTONOMY_ANSWER_COMMENT_EDIT')")
    @PostMapping("/save-comments")
    public ResponseEntity<Boolean> saveComments(@RequestBody List<CommentaryDto> commentaryDtoList) {
        return ResponseEntity.ok(answerFormService.saveComments(commentaryDtoList, SecurityContext.getUser().getIdUser()));
    }
}