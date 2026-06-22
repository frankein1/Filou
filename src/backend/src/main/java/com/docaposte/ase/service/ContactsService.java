// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.docaposte.ase.config.security.SecurityContext;
import com.docaposte.ase.dto.ChildDto;
import com.docaposte.ase.dto.UserDto;
import com.docaposte.ase.dto.contacts.ContactDto;
import com.docaposte.ase.dto.contacts.NeedTypeItemDto;
import com.docaposte.ase.entity.Child;
import com.docaposte.ase.entity.ChildProfessional;
import com.docaposte.ase.entity.Department;
import com.docaposte.ase.entity.Education;
import com.docaposte.ase.entity.Health;
import com.docaposte.ase.entity.Hobbies;
import com.docaposte.ase.entity.Professional;
import com.docaposte.ase.entity.contacts.Contact;
import com.docaposte.ase.entity.contacts.ContactsNeedType;
import com.docaposte.ase.entity.contacts.NeedType;
import com.docaposte.ase.enums.EnumContactCategory;
import com.docaposte.ase.enums.EnumContactType;
import com.docaposte.ase.enums.EnumProfile;
import com.docaposte.ase.enums.contacts.EnumNeedType;
import com.docaposte.ase.repository.ChildProfessionalRepository;
import com.docaposte.ase.repository.ChildRepository;
import com.docaposte.ase.repository.ContactsNeedTypeRepository;
import com.docaposte.ase.repository.ContactsRepository;
import com.docaposte.ase.repository.DepartmentRepository;
import com.docaposte.ase.repository.NeedTypeRepository;
import com.docaposte.ase.service.mappers.ContactMapper;
import com.docaposte.ase.util.PhoneNumberUtils;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class ContactsService {
    private final ChildRepository childRepository;
    private final ContactsRepository contactsRepository;
    private final ChildProfessionalRepository childProfessionalRepository;
    private final ProfessionalService professionalService;
    private final EducationService educationService;
    private final HealthService healthService;
    private final HobbiesService hobbiesService;
    private final DepartmentRepository departmentRepository;
    private final NeedTypeRepository needTypeRepository;
    private final ContactsNeedTypeRepository contactsNeedTypeRepository;

    @Value("${app.default-department-code}")
    private String defaultDepartmentCode;

    @Transactional
    public List<ContactDto> generateContactsForCurrentChild() {
        ChildDto currChild = SecurityContext.getChild();
        if (currChild == null) {
            throw new IllegalArgumentException("No child id defined in the context");
        }
        Long childId = currChild.getChildId();
        log.debug("getContacts for childId : {}", childId);

        Child child = childRepository.findByChildId(childId);

        List<ChildProfessional> childrenProfessionals = childProfessionalRepository.findByChildId(child.getChildId());

        List<ContactDto> contacts = new ArrayList<>();

        List<Integer> profiles = List.of(EnumProfile.REFERENT.getId(),EnumProfile.FAMILY_ASSISTANT.getId(),EnumProfile.EDUCATOR.getId());

        childrenProfessionals
                .forEach(childPro -> {
                    Professional pro = professionalService.findById(childPro.getProfessionalId());
                    //check if there is a phone number and if the profile is in the list
                    Map<String, String> phoneMap = PhoneNumberUtils.getPhonesNumbers(pro.getPerson());
                    if (!phoneMap.isEmpty() && profiles.contains(pro.getUser().getProfile().getProfileIdExt())) {
                        contacts.add(ContactDto.builder()
                                .id(null)
                                .contactType(EnumContactType.PERSON)
                                .category(EnumContactCategory.ASE.getType())
                                .phoneNumber(phoneMap.get("PHONE") != null ? phoneMap.get("PHONE") : null)
                                .mobilePhone(phoneMap.get("MOBILE") != null ? phoneMap.get("MOBILE") : null)
                                .workPhone(phoneMap.get("WORK") != null ? phoneMap.get("WORK") : null)
                                .email(pro.getPerson().getEmail())
                                .function(pro.getActorType() != null ? pro.getActorType() : pro.getUser().getProfile().getProfileLabel())
                                .firstName(pro.getPerson().getFirstName())
                                .lastName(pro.getPerson().getLastName())
                                .contactName(pro.getLastName() + " " + pro.getFirstName())
                                .needTypes(this.getNeedTypeForContactToGenerate(EnumNeedType.REF_ASE))
                                .build());
                    }
                });

        List<Education> educations = educationService.findAllByChild(child);
        if (educations != null && !educations.isEmpty()) {
            educations.forEach(education -> {
                contacts.addAll(educationService.getEducationMembersContact(education,
                        this.getNeedTypeForContactToGenerate(EnumNeedType.CPE),
                        this.getNeedTypeForContactToGenerate(EnumNeedType.SCHOOL_PRONOTE)));
            });
        }

        Health health = healthService.findByChild(child);
        if (health != null) {
            contacts.addAll(healthService.getHealthContact(health, this.getNeedTypeForContactToGenerate(EnumNeedType.MAIN_DOCTOR)));
        }

        Hobbies hobbies = hobbiesService.findByChild(child);
        if(hobbies != null) {
            contacts.addAll(hobbiesService.getHobbiesContact(hobbies));
        }

        contacts.addAll(this.getCustomContacts());

        //get generic contacts for the department
        //get the child department
        Department childDep = child.getDepartment();
        contacts.addAll(getGenericContactForDepartment(childDep));
        //get generic contacts for generic department
        Department genericDep = departmentRepository.findByCode(defaultDepartmentCode);
        contacts.addAll(getGenericContactForDepartment(genericDep));
        return contacts;
    }

    private List<NeedTypeItemDto> getNeedTypeForContactToGenerate(EnumNeedType needType) {
        if (needType == null) {
            return new ArrayList<>();
        }
        List<NeedTypeItemDto> needTypeList = new ArrayList<>();
        for(String needCode : needType.getNeedCodes()) {
            NeedType needTypeInDb = needTypeRepository.getByNeedCode(needCode);
            if (needTypeInDb == null) {
                log.error("Need type not found in DB for code: {}", needCode);
                throw new RuntimeException("Need type not found in DB for code: " + needCode);
            }
            else{
                needTypeList.add(new NeedTypeItemDto(needTypeInDb.getNeedCode(),needTypeInDb.getNeedLabel()));
            }
        }
        return needTypeList;
    }

    private List<ContactDto> getGenericContactForDepartment(Department department) {
        if(department == null){
            log.error("Department is null");
            throw new RuntimeException("Bad department");
        }
        List<Contact> genericContacts = contactsRepository.findByDepartmentAndPersonIdIsNull(department);
        List<ContactDto> contactDtosToSend = new ArrayList<>();
        if(genericContacts == null || genericContacts.isEmpty()){
            log.error("No generic contacts found for department: {}", department.getCode());
            return Collections.emptyList();
        }
        else{
            for(Contact contact : genericContacts){
                contactDtosToSend.add(ContactMapper.toDto(contact, getNeedTypeForContact(contact)));
            }
        }
        return contactDtosToSend;
    }

    private List<NeedTypeItemDto> getNeedTypeForContact(Contact contact) {
        if (contact == null) {
            return new ArrayList<>();
        }
        List<ContactsNeedType> contactsNeedTypes = contactsNeedTypeRepository.findByContact(contact);
        if (contactsNeedTypes == null || contactsNeedTypes.isEmpty()) {
            return new ArrayList<>();
        }
        List<NeedType> needTypesFromDB = contactsNeedTypes.stream().map(ContactsNeedType::getNeedType).collect(Collectors.toUnmodifiableList());
        List<NeedTypeItemDto> needTypeMap = new ArrayList<>();
        for (NeedType needType : needTypesFromDB) {
            needTypeMap.add(new NeedTypeItemDto(needType.getNeedCode(), needType.getNeedLabel()));
        }
        return needTypeMap;
    }

    @Transactional
    public List<ContactDto> getCustomContacts() {
        UserDto userDto = SecurityContext.getUser();
        if (userDto.getChildId() == null) {
            throw new RuntimeException("No child ID found in the security context");
        }
        //map child_id with id_person
        Child child = childRepository.findByChildId(userDto.getChildId());
        if (child == null) {
            throw new IllegalArgumentException("No child found with id: " + userDto.getChildId());
        }
        List<Contact> customContacts =  new ArrayList<>(this.contactsRepository.findByPersonId(child.getPerson().getId()));
        List<ContactDto> contactDtosToSend = new ArrayList<>();
        for(Contact contact : customContacts){
            contactDtosToSend.add(ContactMapper.toDto(contact, getNeedTypeForContact(contact)));
        }
        return contactDtosToSend;
    }

    @Transactional
    public Boolean saveOrEdit(ContactDto contactDto) {
        log.debug("addContacts");
        ChildDto currChild = SecurityContext.getChild();
        if (currChild == null) {
            throw new IllegalArgumentException("No child id defined in the context");
        }
        Long childId = currChild.getChildId();
        if (childId == null) {
            log.error("No childId found in the context");
            throw new IllegalArgumentException("No childId found in the context");
        }
        Long currPersonId = currChild.getPerson().getId();

        if(contactDto.getId() != null) {
            Optional<Contact> contactInDb = getContactById(contactDto.getId());
            // Check if the contact already exists in the database
            if (contactInDb.isPresent() && canEditContact(contactInDb.get(), currPersonId)) {
                log.debug("Edit contact with id : {}", contactDto.getId());
                this.updateContact(contactInDb.get(), contactDto);
                contactsRepository.save(contactInDb.get());
                return true;
            }
            else {
                log.error("Contact does not belong to the current child");
                return false;
            }
        }

        else {
            log.debug("Create contact for childId: {}", childId);
            Contact contactToCreate = ContactMapper.toEntity(contactDto);
            // map child_id with id_person
            Child child = childRepository.findByChildId(childId);
            if (child == null) {
                throw new IllegalArgumentException("No child found with id: " + childId);
            }
            contactToCreate.setPersonId(child.getPerson().getId());
            Contact contactInDB = this.contactsRepository.save(contactToCreate);
            //save the need types
            updateNeedType(contactInDB, contactDto);
            return true;
        }
    }

    private Optional<Contact> getContactById(Long id) {
        Optional<Contact> contactInDb = contactsRepository.findById(id);
        if (contactInDb.isPresent()) {
            return contactInDb;
        } else {
            log.error("Contact not found in DB");
            throw new IllegalArgumentException("Contact not found in DB");
        }
    }

    @Transactional
    protected void updateContact(Contact contactFromDB, ContactDto contactFromUI) {
        contactFromDB.setContactType(contactFromUI.getContactType().name());
        contactFromDB.setFirstName(contactFromUI.getFirstName());
        contactFromDB.setLastName(contactFromUI.getLastName());
        contactFromDB.setFunction(contactFromUI.getFunction());
        contactFromDB.setReportingStructure(contactFromUI.getReportingStructure());
        contactFromDB.setPhoneNumber(contactFromUI.getPhoneNumber());
        contactFromDB.setEmail(contactFromUI.getEmail());
        contactFromDB.setCategory(contactFromUI.getCategory());
        contactFromDB.setDenomination(contactFromUI.getDenomination());
        contactFromDB.setUrl(contactFromUI.getUrl());
        contactFromDB.setFavorite(contactFromUI.getIsFavorite());

        //TODO: UPDATE NEED_TYPE WITH NEW STRUCTURE
        updateNeedType(contactFromDB, contactFromUI);
    }

    private void updateNeedType(Contact contactFromDB, ContactDto contactFromUI) {
        //simply delete the existing needType existing in db
        if(contactFromUI.getNeedTypes() == null){
            List<ContactsNeedType> contactsNeedTypesInDB = contactsNeedTypeRepository.findByContact(contactFromDB);
            contactsNeedTypeRepository.deleteAll(contactsNeedTypesInDB);
        }
        else{
            //get all existing relation for the contact
            List<ContactsNeedType> contactsNeedTypesInDB = contactsNeedTypeRepository.findByContact(contactFromDB);
            //convert the list to a list of needType code
            List<String> contactsNeedTypesInDBList = contactsNeedTypesInDB.stream()
                    .map(ContactsNeedType::getNeedType)
                    .map(NeedType::getNeedCode)
                    .collect(Collectors.toList());
            //foreach needType from the UI
            for (NeedTypeItemDto needTypeFromUI : contactFromUI.getNeedTypes()) {
                String needTypeCode = needTypeFromUI.getKey();


                //we're looking for the needType in the DB
                NeedType needTypeInDb = this.needTypeRepository.getByNeedCode(needTypeCode);
                if(needTypeInDb == null){
                    log.error("Need type not found in DB for code: {}", needTypeCode);
                    throw new RuntimeException("Need type not found in DB for code: " + needTypeCode);
                }
                //if there is no needType Relation in the DB, we create a new one
                if (!contactsNeedTypesInDBList.contains(needTypeCode)) {
                    ContactsNeedType contactsNeedType = new ContactsNeedType();
                    contactsNeedType.setContact(contactFromDB);
                    contactsNeedType.setNeedType(needTypeInDb);
                    contactsNeedTypeRepository.save(contactsNeedType);
                }
                //remove the needType (existing, or newly created) from the list
                contactsNeedTypesInDBList.remove(needTypeCode);
            }
            //if it remains some needType in the DB, delete them (they are not in the UI anymore)
            for (String contactsNeedTypeToRemove : contactsNeedTypesInDBList) {
                //get the needType obj
                NeedType needTypeEq = this.needTypeRepository.getByNeedCode(contactsNeedTypeToRemove);
                //get the relation between the object and the contact
                ContactsNeedType contactsNeedType = contactsNeedTypeRepository.findByContactAndNeedType(contactFromDB, needTypeEq);
                //if it's find, delete it
                if (contactsNeedType != null) {
                    contactsNeedTypeRepository.delete(contactsNeedType);
                }
            }
        }
    }

    @Transactional
    public Boolean deleteContact(Long contactId) {
        log.debug("deleteContact with id : {}", contactId);
        ChildDto currChild = SecurityContext.getChild();
        if (currChild == null) {
            throw new IllegalArgumentException("No child id defined in the context");
        }
        Long ownerId = currChild.getPerson().getId();
        if(ownerId == null){
            log.error("No ownerId found in the context");
            throw new IllegalArgumentException("No ownerId found in the context");
        }

        Optional<Contact> contactInDb = contactsRepository.findById(contactId);
        if (contactInDb.isPresent()) {
            //contact can be deleted
            Contact contact = contactInDb.get();
            if(canEditContact(contact, ownerId)){
                contactsRepository.delete(contact);
                return true;
            }
            else {
                log.debug("Contact does not belong to the current child");
                return false;
            }
        }
        else {
            log.debug("Contact not found in DB");
            return false;
        }
    }

    private boolean canEditContact(Contact contact, Long ownerId) {
        //combote contact.getOwnerId() != null && contact.getDepartment() == null -> not a generic contact
        //check if the owner is the current child
        return contact.getPersonId() != null && contact.getDepartment() == null
                && contact.getPersonId().equals(Objects.requireNonNull(ownerId));
    }

    public List<NeedTypeItemDto> getNeedTypeList() {
        List<NeedTypeItemDto> needTypeList = new ArrayList<>();
        List<NeedType> needTypes = needTypeRepository.findAll();
        for (NeedType needType : needTypes) {
            needTypeList.add(new NeedTypeItemDto(needType.getNeedCode(), needType.getNeedLabel()));
        }
        return needTypeList;
    }
}
