// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.dto;

import java.util.List;
import java.util.Map;

import com.docaposte.ase.entity.Child;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationParams {

    UserDto userPro;
    UserDto userRecipient;
    Map<String, String> extraParams;
    List<String> recipients;
    Child child;
    Long answerFormId;
    String password;
    String username;
    String vaultUrl;
}
