// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.controller;

import java.util.List;
import java.util.Map;

import com.docaposte.ase.dto.contacts.NeedTypeItemDto;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.docaposte.ase.aop.Track;
import com.docaposte.ase.dto.contacts.ContactDto;
import com.docaposte.ase.service.ContactsService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping(value = "/contacts", produces = "application/json")
@RequiredArgsConstructor
@Slf4j
public class ContactController {
    private final ContactsService contactService;

    @GetMapping("/get")
    @Track(code = "GET_CHILDREN_CONTACTS")
    @PreAuthorize("hasAnyAuthority('CONTACTS_VIEW')")
    public ResponseEntity<List<ContactDto>> getContacts() {
        log.debug("Getting contacts");
        List<ContactDto> contacts =  contactService.generateContactsForCurrentChild();
        return new ResponseEntity<>(contacts, HttpStatus.OK);
    }

    @PostMapping("/saveOrEdit")
    @Track(code = "ADD_CHILDREN_CONTACTS", change = true)
    @PreAuthorize("hasAnyAuthority('CONTACTS_EDIT')")
    public ResponseEntity<Boolean> saveOrEdit(@RequestBody ContactDto contactDto) {
        log.debug("Saving or editing contact");
        return new ResponseEntity<>(contactService.saveOrEdit(contactDto), HttpStatus.OK);
    }

    @DeleteMapping("/delete")
    @Track(code = "DELETE_CHILDREN_CONTACTS", change = true)
    @PreAuthorize("hasAnyAuthority('CONTACTS_EDIT')")
    public ResponseEntity<Boolean> deleteContact(@RequestBody Long contactId) {
        log.debug("Deleting contact with ID: {}", contactId);
        return new ResponseEntity<>(contactService.deleteContact(contactId), HttpStatus.OK);
    }

    @GetMapping("/needTypeList")
    @Track(code = "GET_CHILDREN_CONTACTS_TYPE_LIST")
    @PreAuthorize("hasAnyAuthority('CONTACTS_EDIT')")
    public ResponseEntity<List<NeedTypeItemDto>> getNeedTypeList() {
        log.debug("Getting need type list");
        return new ResponseEntity<>(contactService.getNeedTypeList(), HttpStatus.OK);
    }

}
