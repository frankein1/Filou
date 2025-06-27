// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.service.csv.contacts;

import com.docaposte.ase.csv.dto.ErrorLineCsvDto;
import com.docaposte.ase.csv.dto.ReportCsvDto;
import com.docaposte.ase.entity.Department;
import com.docaposte.ase.entity.contacts.Contact;
import com.docaposte.ase.entity.contacts.ContactsNeedType;
import com.docaposte.ase.entity.contacts.NeedType;
import com.docaposte.ase.enums.EnumContactCategory;
import com.docaposte.ase.enums.EnumContactFunction;
import com.docaposte.ase.enums.EnumContactType;
import com.docaposte.ase.repository.ContactsNeedTypeRepository;
import com.docaposte.ase.repository.ContactsRepository;
import com.docaposte.ase.repository.DepartmentRepository;
import com.docaposte.ase.repository.NeedTypeRepository;
import com.docaposte.ase.util.CommonUtils;
import com.docaposte.ase.util.PhoneNumberUtils;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

@Service
@Slf4j
public class CsvContactService {
    private final DepartmentRepository departmentRepository;
    private final ContactsRepository contactsRepository;
    private final ContactsNeedTypeRepository contactsNeedTypeRepository;
    private final NeedTypeRepository needTypeRepository;

    public CsvContactService(DepartmentRepository departmentRepository, ContactsRepository contactsRepository,
                             ContactsNeedTypeRepository contactsNeedTypeRepository, NeedTypeRepository needTypeRepository) {
        this.departmentRepository = departmentRepository;
        this.contactsRepository = contactsRepository;
        this.contactsNeedTypeRepository = contactsNeedTypeRepository;
        this.needTypeRepository = needTypeRepository;
    }
    //externalId;
    // contact_type;
    // contact_firstName;
    // contact_lastName;
    // contact_function;
    // contact_reportingStructure;
    // contact_phoneNumber;
    // contact_email;
    // contact_category;
    // contact_denomination;
    // contact_url;
    // contact_departmentId

    @Transactional
    public ResponseEntity<ReportCsvDto> importContacts(@Valid MultipartFile file, String codeDepartement) {
        log.info("Importing contacts from CSV file for department: {}", codeDepartement);
        long startTime = System.currentTimeMillis();

        ReportCsvDto reportCsvDtos = new ReportCsvDto();
        reportCsvDtos.setErrors(new ArrayList<>());

        Long lineNumber = 1L;
        Long nbElementsCreated = 0L;
        Long nbElementsUpdated = 0L;


        try (BufferedReader reader = new BufferedReader(new InputStreamReader(file.getInputStream()))) {
            String line;
            boolean isFirstLine = true;

            //VARIABLES DURING PROCESSING
            Department currentDepartment = null;
            //si le département n'est pas encore trouvé, on le cherche
            currentDepartment = departmentRepository.findByCode(codeDepartement);
            //normalement, la recherche ne devrait pas renvoyer null car les user sont déjà créé (import CSV déjà effectué)
            if (currentDepartment == null) {
                log.error("Le département avec l'ID {} n'existe pas", codeDepartement);
                return ResponseEntity.badRequest()
                        .body(new ReportCsvDto("Le département avec le code " + codeDepartement + " n'existe pas", 0, 0, new ArrayList<>(), null));
            }

            List<Contact> contactsInDB = contactsRepository.findByDepartmentAndOwnerIdIsNull(currentDepartment);
            // On crée un HashMap pour stocker les contacts existants par leur externalId
            HashMap<String, Contact> existingContactsMap = new HashMap<>();
            for (Contact contact : contactsInDB) {
                existingContactsMap.put(contact.getExternalId(), contact);
            }

            //TRAITEMENT DU FICHIER CSV
            while ((line = reader.readLine()) != null) {
                // Ignorer l'entête
                if (isFirstLine) {
                    isFirstLine = false;
                    continue;
                }
                String[] values = line.split(";", -1);
                if (values.length < 11) {
                    log.warn("Skipping line {}: insufficient data", lineNumber);
                    lineNumber++;
                    continue;
                }
                if(!isContactCorrectlyDefined(values, reportCsvDtos, lineNumber)) {
                    lineNumber++;
                    continue;
                }

                String externalId = values[0].trim();
                // On vérifie si le contact est déjà existant
                Contact contactToEdit = existingContactsMap.get(externalId);
                if(contactToEdit == null){contactToEdit = new Contact();nbElementsCreated++;}
                else{
                    nbElementsUpdated++;
                    existingContactsMap.remove(externalId);
                }
                updateContact(contactToEdit, currentDepartment, values, reportCsvDtos, lineNumber);
                // On sauvegarde le contact
                contactsRepository.save(contactToEdit);
                //compute needTypes
                updateNeedTypes(contactToEdit, values, reportCsvDtos, lineNumber);
                lineNumber++;
            }

            //On retire les contacts qui n'ont pas été mis à jour ou créés (ils ne sont plus dans le fichier CSV)
            for(Contact contact : existingContactsMap.values()) {
                if(contact.getExternalId() != null && !contact.getExternalId().isEmpty()) {
                    reportCsvDtos.getErrors().add(new ErrorLineCsvDto(
                            -1L,
                            List.of("Contact with external ID " + contact.getExternalId() + " not found in CSV file. -> deleted")
                    ));
                    nbElementsUpdated++;
                }
                //delete all need types associated with the contact
                List<ContactsNeedType> contactsNeedTypes = contactsNeedTypeRepository.findByContact(contact);
                contactsNeedTypeRepository.deleteAll(contactsNeedTypes);

                contactsRepository.delete(contact);
            }
        }
        catch (IOException e) {
            throw new RuntimeException(e);
        }

        long endTime = System.currentTimeMillis();
        long duration = endTime - startTime;
        reportCsvDtos.setNbElementsCreated(nbElementsCreated.intValue());
        reportCsvDtos.setNbElementsUpdated(nbElementsUpdated.intValue());
        log.info("CSV computed for contact in {} ms", duration);
        return ResponseEntity.ok()
                .body(reportCsvDtos);
    }

    private void updateNeedTypes(Contact contactToEdit, String[] values, ReportCsvDto reportCsvDtos, Long lineNumber) {
        String contactNeedTypes = values[12].trim();
        if (contactNeedTypes.isEmpty()) {
            return;
        }
        List<String> needTypesSplit = List.of(contactNeedTypes.split(","));
        if (needTypesSplit.isEmpty()) {
            reportCsvDtos.getErrors().add(new ErrorLineCsvDto(
                    lineNumber,
                    List.of("No need types defined for contact with external ID: " + contactToEdit.getExternalId()))
            );
        }
        else{
            //on recupere les needTypes deja associés au contact (s'il y en a)
            List<ContactsNeedType> existingContactsNeedTypes = contactsNeedTypeRepository.findByContact(contactToEdit);
            // On supprime les needTypes qui ne sont plus dans le fichier CSV
            for (ContactsNeedType contactsNeedType : existingContactsNeedTypes) {
                if (!needTypesSplit.contains(contactsNeedType.getNeedType().getNeedCode())) {
                    contactsNeedTypeRepository.delete(contactsNeedType);
                }
            }
            // On ajoute les needTypes au contact
            for (String needTypeCode : needTypesSplit) {
                NeedType needTypeToAdd = needTypeRepository.getByNeedCode(needTypeCode);
                if (needTypeToAdd == null) {
                    reportCsvDtos.getErrors().add(new ErrorLineCsvDto(lineNumber, List.of("Need type with code " + needTypeCode + " not found -> no add")));
                }
                else{
                    ContactsNeedType contactsNeedType = contactsNeedTypeRepository.findByContactAndNeedType(contactToEdit, needTypeToAdd);
                    if(contactsNeedType == null){
                        contactsNeedType = new ContactsNeedType(contactToEdit, needTypeToAdd);
                        contactsNeedTypeRepository.save(contactsNeedType);
                    }
                }
            }
            log.info("Need types added to contact with external ID: {}", contactToEdit.getExternalId());
        }
        return;

    }

    private void updateContact(Contact contactToEdit, Department currentDepartment, String[] values, ReportCsvDto reportCsvDtos, Long lineNumber) {
        List<ErrorLineCsvDto> errorsLineCsvDto = new ArrayList<>();

        String externalId = values[0].trim();
        String contactType = values[1].trim();
        String contactFirstName = values[2].trim();
        String contactLastName = values[3].trim();
        String contactFunction = values[4].trim();
        String contactReportingStructure = values[5].trim();
        String contactPhoneNumber = values[6].trim();
        String contactEmail = values[7].trim();
        String contactCategory = values[8].trim();
        String contactDenomination = values[9].trim();
        String contactUrl = values[10].trim();

        // On met à jour les informations du contact
        contactToEdit.setExternalId(externalId);
        if(EnumContactType.valueOf(contactType) == EnumContactType.PERSON) {
            contactToEdit.setContactType(contactType);
            contactToEdit.setDepartment(currentDepartment);
            contactToEdit.setFirstName(contactFirstName);
            contactToEdit.setLastName(contactLastName);
            contactToEdit.setCategory(contactCategory);
            contactToEdit.setFunction(contactFunction);
            contactToEdit.setReportingStructure(contactReportingStructure.isEmpty() ? null : contactReportingStructure);
            contactToEdit.setPhoneNumber(contactPhoneNumber);
            contactToEdit.setEmail(contactEmail);
            contactToEdit.setDenomination(null);
            contactToEdit.setUrl(null);
            contactToEdit.setOwnerId(null); // Owner is not set in this context
            contactToEdit.setFavorite(false); // Default value for favorite
            logOtherPresentAttributes(EnumContactType.valueOf(contactType), values, errorsLineCsvDto, lineNumber);
        }
        else if(EnumContactType.valueOf(contactType) == EnumContactType.ENTITY) {
            contactToEdit.setContactType(contactType);
            contactToEdit.setDepartment(currentDepartment);
            contactToEdit.setDenomination(contactDenomination);
            contactToEdit.setCategory(contactCategory);
            contactToEdit.setPhoneNumber(contactPhoneNumber.isEmpty() ? null : PhoneNumberUtils.formatForTel(contactPhoneNumber));
            contactToEdit.setEmail(null);
            contactToEdit.setFirstName(null);
            contactToEdit.setLastName(null);
            contactToEdit.setFunction(null);
            contactToEdit.setReportingStructure(null);
            contactToEdit.setFavorite(false); // Default value for favorite
            contactToEdit.setOwnerId(null); // Owner is not set in this context
            //check if the url is valid
            if(contactUrl.isEmpty()){
                contactToEdit.setUrl(null);
            }
            else if(CommonUtils.isValidURL(contactUrl)) {
                contactToEdit.setUrl(contactUrl);
            }
            else {
                errorsLineCsvDto.add(new ErrorLineCsvDto(lineNumber, List.of("Invalid URL format: " + contactUrl)));
                contactToEdit.setUrl(null);
            }
            logOtherPresentAttributes(EnumContactType.valueOf(contactType), values, errorsLineCsvDto, lineNumber);
            reportCsvDtos.getErrors().addAll(errorsLineCsvDto);
        }
        else{
            //cannot know the contact type
            errorsLineCsvDto.add(new ErrorLineCsvDto(lineNumber, List.of("Unknown contact type: " + contactType)));
            reportCsvDtos.getErrors().addAll(errorsLineCsvDto);
        }
    }

    private void logOtherPresentAttributes(EnumContactType enumContactType, String[] values, List<ErrorLineCsvDto> errorsLineCsvDto, Long lineNumber) {
        String externalId = values[0].trim();
        String contactType = values[1].trim();
        String contactFirstName = values[2].trim();
        String contactLastName = values[3].trim();
        String contactFunction = values[4].trim();
        String contactReportingStructure = values[5].trim();
        String contactPhoneNumber = values[6].trim();
        String contactEmail = values[7].trim();
        String contactCategory = values[8].trim();
        String contactDenomination = values[9].trim();
        String contactUrl = values[10].trim();
        String contactDepartmentId = values[11].trim();

        if(enumContactType == EnumContactType.PERSON) {
            if(!contactDenomination.isEmpty()){
                errorsLineCsvDto.add(new ErrorLineCsvDto(lineNumber, List.of("Denomination should not be set for a person contact: " + contactDenomination)));
                log.warn("Denomination should not be set for a person contact: {}", contactDenomination);
            }
            if(!contactUrl.isEmpty()){
                errorsLineCsvDto.add(new ErrorLineCsvDto(lineNumber, List.of("URL should not be set for a person contact: " + contactUrl)));
                log.warn("URL should not be set for a person contact: {}", contactUrl);
            }
        }
        if(enumContactType == EnumContactType.ENTITY) {
            if(!contactFirstName.isEmpty()){
                errorsLineCsvDto.add(new ErrorLineCsvDto(lineNumber, List.of("First name should not be set for an entity contact: " + contactFirstName)));
                log.warn("First name should not be set for an entity contact: {}", contactFirstName);
            }
            if(!contactLastName.isEmpty()){
                errorsLineCsvDto.add(new ErrorLineCsvDto(lineNumber, List.of("Last name should not be set for an entity contact: " + contactLastName)));
                log.warn("Last name should not be set for an entity contact: {}", contactLastName);
            }
            if(!contactFunction.isEmpty()){
                errorsLineCsvDto.add(new ErrorLineCsvDto(lineNumber, List.of("Function should not be set for an entity contact: " + contactFunction)));
                log.warn("Function should not be set for an entity contact: {}", contactFunction);
            }
            if(!contactReportingStructure.isEmpty()){
                errorsLineCsvDto.add(new ErrorLineCsvDto(
                        lineNumber,
                        List.of("Reporting structure should not be set for an entity contact: " + contactReportingStructure)
                ));
                log.warn("Reporting structure should not be set for an entity contact: {}", contactReportingStructure);
            }
            if(!contactEmail.isEmpty()){
                errorsLineCsvDto.add(new ErrorLineCsvDto(lineNumber, List.of("Email should not be set for an entity contact: " + contactEmail)));
                log.warn("Email should not be set for an entity contact: {}", contactEmail);
            }
        }
    }

    private boolean isContactCorrectlyDefined(String[] values, ReportCsvDto reportCsvDtos, Long lineNumber) {
        String externalId = values[0].trim();
        String contactType = values[1].trim();
        String contactFirstName = values[2].trim();
        String contactLastName = values[3].trim();
        String contactFunction = values[4].trim();
        String contactCategory = values[8].trim();
        String contactDenomination = values[9].trim();

        try{
            EnumContactType.valueOf(contactType);
        }
        catch (IllegalArgumentException e){
            reportCsvDtos.getErrors().add(new ErrorLineCsvDto(lineNumber, List.of("Unknown contact type: " + contactType)));
            return false;
        }

        if(EnumContactType.valueOf(contactType) == EnumContactType.PERSON) {
            if(externalId.isEmpty()){
                reportCsvDtos.getErrors().add(new ErrorLineCsvDto(lineNumber, List.of("External ID is required for person contacts")));
            }
            if(contactFirstName.isEmpty()){
                reportCsvDtos.getErrors().add(new ErrorLineCsvDto(lineNumber, List.of("First name is required for person contacts")));
            }
            if(contactLastName.isEmpty()){
                reportCsvDtos.getErrors().add(new ErrorLineCsvDto(lineNumber, List.of("Last name is required for person contacts")));
            }
            if(contactCategory.isEmpty()){
                reportCsvDtos.getErrors().add(new ErrorLineCsvDto(lineNumber, List.of("Category is required for person contacts")));
            }
            if(contactFunction.isEmpty()){
                reportCsvDtos.getErrors().add(new ErrorLineCsvDto(lineNumber, List.of("Function is required for person contacts")));
            }

            try{
                EnumContactCategory.valueOf(contactCategory);
            }
            catch (IllegalArgumentException e){
                reportCsvDtos.getErrors().add(new ErrorLineCsvDto(lineNumber, List.of("Unknown contact category: " + contactCategory)));
                return false;
            }

            try{
                EnumContactFunction.valueOf(contactFunction);
            }
            catch (IllegalArgumentException e){
                reportCsvDtos.getErrors().add(new ErrorLineCsvDto(lineNumber, List.of("Unknown contact function: " + contactFunction)));
                return false;
            }

            return !externalId.isEmpty() && !contactFirstName.isEmpty() && !contactLastName.isEmpty() &&
                   !contactCategory.isEmpty() && !contactFunction.isEmpty();
        } else if(EnumContactType.valueOf(contactType) == EnumContactType.ENTITY) {
            if(externalId.isEmpty()){
                reportCsvDtos.getErrors().add(new ErrorLineCsvDto(lineNumber, List.of("External ID is required for entity contacts")));
            }
            if(contactDenomination.isEmpty()){
                reportCsvDtos.getErrors().add(new ErrorLineCsvDto(lineNumber, List.of("Denomination is required for entity contacts")));
            }
            if(contactCategory.isEmpty()){
                reportCsvDtos.getErrors().add(new ErrorLineCsvDto(lineNumber, List.of("Category is required for entity contacts")));
            }

            try{
                EnumContactCategory.valueOf(contactCategory);
            }
            catch (IllegalArgumentException e){
                reportCsvDtos.getErrors().add(new ErrorLineCsvDto(lineNumber, List.of("Unknown contact category: " + contactCategory)));
                return false;
            }

            return !externalId.isEmpty() && !contactDenomination.isEmpty() && !contactCategory.isEmpty();
        }
        else{
            reportCsvDtos.getErrors().add(new ErrorLineCsvDto(lineNumber, List.of("Unknown contact type: " + contactType)));
            return false;
        }
    }
}
