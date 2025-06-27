// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.controller;

import java.util.List;

import com.docaposte.ase.dto.forms.UtilsCardDto;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.docaposte.ase.dto.forms.FormLinkDto;
import com.docaposte.ase.service.FormLinkService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping(value = "/base", produces = "application/json")
@RequiredArgsConstructor
@Slf4j
public class FormLinkController {

    private final FormLinkService formLinkService;

    @GetMapping("/lastanswer/urls")
    public ResponseEntity<List<UtilsCardDto>> getUrlsFromLastAnswer(){
        return ResponseEntity.ok(formLinkService.getBASEUrls());
    }

    @PostMapping("/clicked/url")
    public ResponseEntity<Void> clickedUrls(@RequestBody FormLinkDto url){
        return ResponseEntity.ok(formLinkService.clickedUrl(url));
    }
}
