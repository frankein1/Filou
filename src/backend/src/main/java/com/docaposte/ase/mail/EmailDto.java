// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.mail;

import lombok.Builder;
import lombok.Data;

@Builder
@Data
public class EmailDto {

    private String subject;
    private String htmlContent;
    private String to;
    private String replyTo;
    private byte[] attachmentContent;
    private String attachmentMimeType;
    private String attachmentFileName;
    private Long userId;
}
