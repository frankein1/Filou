// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.docaposte.ase.entity.forms.AnswerForm;

public interface AnswerFormRepository extends JpaRepository<AnswerForm, Long> {
    List<AnswerForm> getAnswerFormByChildId(Long childId);

    AnswerForm getAnswerFormById(Long id);

    List<AnswerForm> findAllByChildId(Long userId);

    Optional<AnswerForm> findFirstByChildIdAndEndedDateIsNotNullOrderByEndedDateDesc(Long childId);

    @Query(value =
        """
        select af.* from answer_form af where af.sent_date < :date and af.answer_status = :status
            and NOT EXISTS (
                SELECT 1 from notification n
                    join notification_model model on n.id_notification_model = model.id_notification_model
                    where n.id_child = af.child_id and model.sub_type = :subType
            )
        """, nativeQuery = true)
    List<AnswerForm> getAnswerFormNotStarted(
            @Param("date") Instant date,
            @Param("status")  String status,
            @Param("subType") String notifSubType);

    @Query(value =
            """
            select af.* from answer_form af where af.started_date is not null and af.started_date < :date and af.answer_status = :status
                and NOT EXISTS (
                    SELECT 1 from notification n
                        join notification_model model on n.id_notification_model = model.id_notification_model
                        where n.id_child = af.child_id and model.sub_type = :subType
                )
            """, nativeQuery = true)
        List<AnswerForm> getAnswerFormNotFinished(
                @Param("date") Instant date,
                @Param("status")  String status,
                @Param("subType") String notifSubType);

    List<AnswerForm> getByFormId(Long id);

    void deleteAllByFormId(Long formId);
}
