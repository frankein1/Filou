// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.util;

import org.apache.commons.lang3.BooleanUtils;
import org.springframework.stereotype.Component;

import com.docaposte.ase.entity.ChildFamily;
import com.docaposte.ase.enums.RightType;

@Component
public class FamilyUtils {

    public static final String OUI = "OUI";
    public static final String MEDIATISEE = "MEDIATISEE";
    public static final String MEDIATISE_EST_ACCORDE = "Un droit de visite Médiatisé est accordé";
    public static final String MEDIATISE = "Médiatisé ";
    public static final String NOT_PROVIDED = "Non renseigné";

    public String buildRight(ChildFamily childFamily, RightType type) {
        String notRight = type.getNoRightMessage();

        String frequency = type == RightType.HOUSING
                ? childFamily.getHousingFrequency()
                : childFamily.getOutingFrequency();

        boolean right = type == RightType.HOUSING
                ? BooleanUtils.isTrue(childFamily.getHousingRight())
                : BooleanUtils.isTrue(childFamily.getOutingRight());

        String frequencyLabel = (frequency == null || frequency.isEmpty())
                ? type.getDefaultRightMessage()
                : frequency;

        return right ? frequencyLabel : notRight;
    }

    public String buildRightVisiting(ChildFamily childFamily, RightType type) {
        String notRight = type.getNoRightMessage();
        String defaultRight = type.getDefaultRightMessage();
        String notProvided = type.getNotProvided();

        String right = childFamily.getVisitationRight();
        String frequency = childFamily.getVisitationFrequency();

        if (OUI.equals(right)) {
            return (frequency == null || frequency.isEmpty()) ? defaultRight : frequency;
        } else if (MEDIATISEE.equals(right)) {
            return (frequency == null || frequency.isEmpty())
                    ? MEDIATISE_EST_ACCORDE
                    : MEDIATISE + frequency;
        }else if (NOT_PROVIDED.equals(right)) {
            return notProvided;
        }
        return notRight;
    }

}

