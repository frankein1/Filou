// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.http;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;

import com.docaposte.ase.dto.SmsContentDto;

@FeignClient(name = "sms-client", url = "${app.sms.url}", configuration = SmsFeignConfiguration.class, dismiss404 = true)
public interface SmsClient {

    @PostMapping("/v3/transactionalSMS/sms")
    void send(SmsContentDto content);

}
