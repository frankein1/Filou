// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.service;


import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.docaposte.ase.dto.SmsContentDto;
import com.docaposte.ase.entity.Person;
import com.docaposte.ase.http.SmsClient;
import com.docaposte.ase.util.PhoneNumberUtils;

import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@Data
@RequiredArgsConstructor
public class SmsService {

    @Value("${app.sms.enabled}")
    private boolean smsEnabled;
    @Value("${app.sms.sender:}")
    private String smsSender;
    @Value("${app.sms.api-key:}")
    private String apiKey;
    @Value("${app.sms.white-list:}")
    private String[] whilteListArray;

    private final SmsClient smsClient;

    public boolean sendMessage(String message, Person person) {
        if (!smsEnabled) {
            log.warn("SMS notification not sent because disabled, person id : " + person.getId());
            return false;
        }
        if (StringUtils.isAnyEmpty(smsSender, apiKey)) {
            log.warn("SMS notification not sent because some parameters are missing, person id : " + person.getId());
            return false;
        }
        log.info("Preparing to send SMS to person id {}", person.getId());
        String phoneNumber = getPhoneNumber(person);
        if (phoneNumber != null) {
            List<String> whiteList = List.of(whilteListArray);
            if (!whiteList.isEmpty() && !whiteList.contains(phoneNumber)) {
                log.info("SMS not sent because not in the white list, person id : " + person.getId());
            } else {
                smsClient.send(SmsContentDto.builder()
                        .content(message)
                        .recipient(phoneNumber)
                        .sender(smsSender)
                        .unicodeEnabled(false)
                        .build());
                log.info("SMS Notification sent, person id : " + person.getId());
            }
        } else {
            log.info("No valid phone number to send SMS notification, person id : " + person.getId());
        }
        return true;
    }


    private String getPhoneNumber(Person person) {
        return Stream.of(person.getMobilePhone(), person.getWorkPhone(), person.getPhone())
                .map(PhoneNumberUtils::getValidMobileNumber)
                .filter(Objects::nonNull)
                .findFirst()
                .orElse(null);
    }

}
