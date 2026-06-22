// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.manager;

import com.docaposte.ase.dto.ChildDto;
import com.docaposte.ase.dto.UserDto;
import com.docaposte.ase.dto.forms.AnswerFormDto;
import com.docaposte.ase.dto.forms.CommentaryDto;
import com.docaposte.ase.dto.forms.FormDto;
import com.docaposte.ase.service.AnswerFormService;
import com.docaposte.ase.service.ChildService;
import com.docaposte.ase.service.FormService;
import com.docaposte.ase.service.WordService;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
@AllArgsConstructor
public class AutonomyManager {

    private final FormService formsService;
    private final WordService wordService;
    private final AnswerFormService answerFormService;
    private final ChildService childService;

    @Transactional
    public byte[] exportAsWord(Long answerFormId, UserDto user) {
        log.info("Exporting answerForm {} as Word document", answerFormId);
        AnswerFormDto answerForm = formsService.getAnswerFormFromId(answerFormId, true);
        ChildDto child = childService.findByChildId(answerForm.getChildId()).toChildDto();
        FormDto form = formsService.getFormById(answerForm.getFormId());
        List<CommentaryDto> comments = answerFormService.getCommentsFromAnswer(answerForm.getId(), user.getIdUser());
        try {
            return wordService.generateAutonomyDocument(answerForm, form, comments, child);
        } catch (Exception e) {
            log.error("Error while exporting answerForm {} as Word", answerFormId, e);
            return null;
        }
    }
}
