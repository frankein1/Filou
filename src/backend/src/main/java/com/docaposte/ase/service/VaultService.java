// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.service;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import com.docaposte.ase.entity.DocumentCategory;
import com.docaposte.ase.repository.DocumentCategoryRepository;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.docaposte.ase.config.security.SecurityContext;
import com.docaposte.ase.dto.ChildDto;
import com.docaposte.ase.dto.DocumentContentDto;
import com.docaposte.ase.dto.DocumentDto;
import com.docaposte.ase.dto.NextcloudFileDto;
import com.docaposte.ase.dto.NotificationParams;
import com.docaposte.ase.dto.QuotaDto;
import com.docaposte.ase.dto.TrackingEventData;
import com.docaposte.ase.dto.VaultClientDto;
import com.docaposte.ase.dto.VaultStatusDto;
import com.docaposte.ase.dto.contacts.ContactDto;
import com.docaposte.ase.dto.vault.VaultBeneficiaryDto;
import com.docaposte.ase.dto.vault.VaultFolderDto;
import com.docaposte.ase.dto.vault.VaultFoldersCollectionDTO;
import com.docaposte.ase.entity.Child;
import com.docaposte.ase.entity.Department;
import com.docaposte.ase.entity.Notification;
import com.docaposte.ase.entity.contacts.Contact;
import com.docaposte.ase.enums.EnumSizeUnits;
import com.docaposte.ase.enums.EnumTrackingEvent;
import com.docaposte.ase.enums.vault.EnumVaultCreationStatus;
import com.docaposte.ase.enums.vault.EnumVaultTransferStatus;
import com.docaposte.ase.exceptions.vault.VaultQuotaExceeded;
import com.docaposte.ase.exceptions.vault.VaultSendError;
import com.docaposte.ase.http.VaultClient;
import com.docaposte.ase.http.dto.ContactBody;
import com.docaposte.ase.http.dto.FolderCreationBody;
import com.docaposte.ase.http.dto.VaultCreationBody;
import com.docaposte.ase.nextcloud.NextcloudFileContext;
import com.docaposte.ase.repository.ChildRepository;
import com.docaposte.ase.repository.ContactsRepository;
import com.docaposte.ase.repository.DepartmentRepository;
import com.docaposte.ase.service.mappers.ContactMapper;
import com.docaposte.ase.service.nextcloud.NextcloudFileService;
import com.docaposte.ase.util.ByteArrayMultipartFile;
import com.fasterxml.jackson.core.JsonProcessingException;

import feign.FeignException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class VaultService {

    private static final Path SOUVENIRS_ROOT_PATH = Paths.get("Souvenirs");
    private static final Path DOCUMENT_ROOT_PATH = Paths.get("Documents");
    private static final Path ROOT_PATH = Paths.get("/");

    @Value("${app.vault.url}")
    private String vaultUrl;
    @Value("${app.default-department-code}")
    private String defaultDepartmentCode;

    private final ChildRepository childRepository;
    private final NextcloudFileService nextcloudFileService;
    private final VaultClient vaultClient;
    private final ContactsRepository contactsRepository;
    private final DepartmentRepository departmentRepository;
    private final NotificationService notificationService;
    private final TrackingEventService trackingEventService;
    private final DocumentCategoryRepository documentCategoryRepository;


    @Transactional
    public VaultBeneficiaryDto createVaultForChild(VaultClientDto vaultClientToCreate)  {
        Child childInDb = childRepository.findByChildId(Long.valueOf(vaultClientToCreate.getChildId()));
        if (childInDb == null) {
            log.error("Child not found in the database for ID: {}", vaultClientToCreate.getChildId());
            throw new RuntimeException("Child not found in the database for ID: " + vaultClientToCreate.getChildId());
        }
        if (StringUtils.isEmpty(childInDb.getPerson().getEmail())) {
            log.error("Email is empty, can not create vault for id : {}", vaultClientToCreate.getChildId());
            throw new RuntimeException("Email is empty, can not create vault for id: " + vaultClientToCreate.getChildId());
        }

        ZonedDateTime zonedDateTime = childInDb.getDateOfBirth().atStartOfDay(ZoneId.systemDefault());
        Instant dateOfBirth = zonedDateTime.toInstant();

        VaultCreationBody request = new VaultCreationBody(
                dateOfBirth.toString(),
                vaultClientToCreate.getPhoneNumber(),
                childInDb.getFirstName(),
                childInDb.getLastName(),
                childInDb.getPerson().getEmail(),
                String.valueOf(childInDb.getChildId())
                );

        try {
            VaultBeneficiaryDto beneficiary = vaultClient.createVault(request);
            Long beneficiaryId = beneficiary.getId();

            childInDb.setVaultCreationStatus(EnumVaultCreationStatus.VAULT_CREATED.toString());
            childInDb.setVaultTransferStatus(EnumVaultTransferStatus.PENDING.toString());
            childInDb.setVaultId(beneficiaryId);
            childInDb.setVaultCreationDate(Instant.now());
            childRepository.save(childInDb);
            log.info("Vault created successfully for child with id: {}", childInDb.getChildId());
            return beneficiary;
        } catch (FeignException.UnprocessableEntity e) {
            throw new RuntimeException("Un coffre-fort existe déjà pour l'enfant : " + childInDb.getChildId(), e);
        }
    }

    @Transactional
    public void sendAccountCreatedNotification(VaultClientDto vaultClientToCreate, VaultBeneficiaryDto beneficiary) {
        Child childInDb = childRepository.findByChildId(Long.valueOf(vaultClientToCreate.getChildId()));
        if (childInDb == null) {
            log.error("Child not found in the database for ID: {}", vaultClientToCreate.getChildId());
            throw new RuntimeException("Child not found in the database for ID: " + vaultClientToCreate.getChildId());
        }

        log.info("Sending email with credentials for child with id :", childInDb.getChildId());

        //SAVE THE NOTIFICATION AND GET IT
        Notification notificationInDB = this.notificationService.createNotificationVaultCreation(childInDb);

        //BUILD NOTIF PARAMS
        NotificationParams params = new NotificationParams();
        params.setVaultUrl(vaultUrl);
        params.setPassword(beneficiary.getUser().getPlainPassword());
        params.setChild(childInDb);
        params.setUserRecipient(childInDb.getUser().toDto());
        params.setUserPro(SecurityContext.getUser());
        params.setUsername(childInDb.getPerson().getEmail());

        //PROCESS THE NOTIFICATION [mention of vault creation, the process will be different]
        notificationService.process(notificationInDB.getNotificationId(),params);
        log.info("Notification processed successfully for vault creation for child with id: {}", childInDb.getChildId());

    }

    public VaultStatusDto getVaultStatusForChild(Child child) {
        log.info("Getting vault status for child: {}", child.getChildId());
        return new VaultStatusDto(
                child.getVaultCreationStatus(),
                child.getVaultTransferStatus()
                );
    }

    /**
     * Upload documents to the vault for a given child.
     * @param vaultId is the ID of the vault to which documents should be uploaded.
     * @param nextcloudFileContext is the context containing information about the Nextcloud file and its owner.
     * @throws Exception
     */
    @Transactional
    public void computeDocuments(Long vaultId, NextcloudFileContext nextcloudFileContext) throws IOException {
        log.info("Compute documents for vault: {}", vaultId);
        List<DocumentCategory> docCategoriesToSend = documentCategoryRepository.findBySendToVaultIsTrue();
        List<DocumentDto> documentListToProcess = nextcloudFileService.listDocuments(nextcloudFileContext);
        boolean quotaExceeded = isQuotaExceeded(nextcloudFileContext);
        Child child = childRepository.getReferenceById(nextcloudFileContext.getChild().getChildId());
        if(quotaExceeded) {
            log.error("Quota exceeded for vault: {}", vaultId);
            throw new VaultQuotaExceeded("Quota exceeded for vault: " + vaultId);
        }
        for(DocumentDto doc : documentListToProcess) {
            try {
                if (isDocumentValidToSend(doc, child, docCategoriesToSend)) {
                    //check if the document is already processed
                    NextcloudFileDto nextcloudFile = nextcloudFileService.getNextcloudFileByFileId(doc.getFileId());
                    if (nextcloudFile == null) {
                        log.warn("No NextcloudFile found for document {}", doc.getFileId());
                        continue;
                    } else {
                        //if not processed, add to vault
                        if (!nextcloudFile.isVaultProcessed()) {
                            log.info("Processing document: {}", doc.getFileId());
                            String documentPath = doc.getPath();
                            VaultFolderDto documentFolder = createOrGetParentFolder(documentPath, vaultId, child);
                            if (documentFolder == null) {
                                log.warn("No parent folder found for document {}", doc.getFileId());
                                continue;
                            }
                            DocumentContentDto documentToTransfer = nextcloudFileService.downloadDocuments(
                                    nextcloudFileContext,
                                    doc.getPath(),
                                    false
                                    );
                            sendDocument(doc.getFileId(),documentToTransfer, vaultId, documentFolder);
                            nextcloudFileService.markFileAsVaultProcessed(doc.getFileId());
                            trackingEventService.createWithData(EnumTrackingEvent.VAULT_FILE_SENT,
                                    TrackingEventData.builder().fileId(doc.getFileId()).build(),
                                    nextcloudFileContext.getChild());
                        } else {
                            log.info("Document already processed {}", doc.getFileId());
                        }
                    }
                }
            } catch (Exception e) {
                log.error("Error while sending document {} to vault", doc.getFileId(), e);
            }
        }
        log.info("Compute documents DONE for vault: {}", vaultId);
    }

    private boolean isDocumentValidToSend(DocumentDto doc, Child child, List<DocumentCategory> docCategoriesToSend) {
        if (doc.isDirectory()) {
            return false;
        }
        String docCategory = getDocumentCategory(doc.getPath(), child);
        if (docCategory != null && docCategory.equals(SOUVENIRS_ROOT_PATH.toString())) {
            return true;
        }
        String docName = getDocumentName(doc.getPath(), child);
        return docName != null && docCategoriesToSend.stream().anyMatch(cat -> cat.getCategoryLabel().equals(docCategory)
            && docName.equals(cat.getDocumentName()));
    }

    private Path getDocumentCleanPath(String path, Child child) {
        Path p = Paths.get(path);
        Path nextcloudGroupPath = ROOT_PATH.resolve(child.getNextcloudGroup());
        if (p.startsWith(nextcloudGroupPath)) {
            p = nextcloudGroupPath.relativize(p);
        }
        return p;
    }

    private String getDocumentCategory(String path, Child child) {
        Path cleanPath = getDocumentCleanPath(path, child);
        return cleanPath.getName(0).toString();
    }

    private String getDocumentName(String path, Child child) {
        Path cleanPath = getDocumentCleanPath(path, child);
        if (cleanPath.getNameCount() < 2) {
            return null;
        }
        return cleanPath.getName(1).toString();
    }

    private boolean isQuotaExceeded(NextcloudFileContext fileContext) throws IOException {
        QuotaDto quotaOnNextcloud = nextcloudFileService.getQuotaInfos(EnumSizeUnits.BYTES,fileContext);
        String departmentCode = fileContext.getChild().getPerson().getDepartmentCode();
        if (quotaOnNextcloud == null) {
            log.error("Failed to retrieve quota information from Nextcloud");
            return true; // assume quota exceeded if we can't retrieve it
        }
        //fetch department quota
        Long vaultQuotaForDepartment = getVaultQuotaForDepartment(departmentCode);
        if (vaultQuotaForDepartment == null) {
            log.error("Failed to retrieve vault quota for department: {}", departmentCode);
            throw new IOException("Failed to retrieve vault quota for department: " + departmentCode);
        }
        //Quota exceeded if the vault quota for the department is less than the used quota on Nextcloud
        return vaultQuotaForDepartment < quotaOnNextcloud.getQuota_used();
    }

    private Long getVaultQuotaForDepartment(String departmentCode) {
        Department department = departmentRepository.findByCode(departmentCode);
        if (department == null) {
            log.error("Department not found for code: {}", departmentCode);
            return null; // or throw an exception
        }
        return department.getVaultQuotaSize();
    }

    /**
     * Set new status to the child to indicate that the vault transfer is pending.
     * Later, a scheduler will trigger the transfer of data to the vault.
     * @param childToCompute is the child entity for whom the vault transfer is being initiated.
     * @return
     */
    public void transferDatasToVault(Child childToCompute) {
        //edit vault status
        childToCompute.setVaultTransferStatus(EnumVaultTransferStatus.PENDING.toString());
        childRepository.save(childToCompute);
    }

    /**
     * Send a document to the vault.
     * @param doc is the document content to be sent.
     * @param beneficiaryId is the ID of the beneficiary to whom the document belongs.
     * @param documentFolder is the ID of the folder in which the document should be stored.
     * @throws IOException
     */
    public void sendDocument(String fileId, DocumentContentDto doc, Long beneficiaryId, VaultFolderDto documentFolder) throws IOException, VaultSendError {
        if(doc == null || doc.getSingleFileContent() == null) {
            throw new IllegalArgumentException("Document content cannot be null or empty");
        }
        if(beneficiaryId == null) {
            throw new IllegalArgumentException("Beneficiary ID cannot be null or empty");
        }
        if(documentFolder == null) {
            throw new IllegalArgumentException("Folder ID cannot be null");
        }

        byte[] fileBytes = doc.getSingleFileContent().readAllBytes();
        String filename = doc.getDocumentName();

        MultipartFile multipartFile = new ByteArrayMultipartFile(
                fileBytes,
                filename,
                "file",
                "application/octet-stream"
                );
        try{
            vaultClient.uploadDocument(multipartFile, beneficiaryId, documentFolder.getId());
            log.info("Sending DONE documents with id {} for vault: {}", fileId, beneficiaryId);
        }
        catch (FeignException e) {
            log.error("Error when uploading document with id {} to vault: {}. Status: {}, message: {}",
                    fileId, beneficiaryId, e.status(), e.getMessage());
            throw new VaultSendError("Failed to upload document: " + e.getMessage());
        } catch (Exception e) {
            log.error("Unexpected error while uploading document", e);
            throw new VaultSendError("Unexpected error : " + e.getMessage());
        }
    }



    /**
     * Create or manage a folder in the vault based on the provided path.
     * @param path is the absolute path to the folder in the vault, e.g. /folder1/folder2/folder3
     * @param vaultId is the vaultId to which the folder should be created or managed
     * @param child
     * @return the ID of the last folder created or found
     * @throws JsonProcessingException
     */
    public VaultFolderDto createOrGetParentFolder(String path, Long vaultId, Child child) throws JsonProcessingException {
        //Remove Nextcloud group
        Path p = Paths.get(path);
        Path nextcloudGroupPath = ROOT_PATH.resolve(child.getNextcloudGroup());
        if (p.startsWith(nextcloudGroupPath)) {
            p = nextcloudGroupPath.relativize(p);
        }

        //If not a souvenir add document root path
        if(!p.startsWith(SOUVENIRS_ROOT_PATH)){
            p = DOCUMENT_ROOT_PATH.resolve(p.normalize());
        }

        VaultFoldersCollectionDTO folderStructDto = vaultClient.getFoldersTree(vaultId);

        Path pathTmp = ROOT_PATH;
        VaultFolderDto parentFolder = null;
        for (int i = 0; i < p.getNameCount() - 1; i++) {
            Path pathPart = p.getName(i);
            pathTmp = pathTmp.resolve(pathPart);
            VaultFolderDto existingFolder = getExistingFolderInVault(pathTmp, folderStructDto);
            if (existingFolder == null) {
                //create folder in vault
                log.info("Create folder in Vault for child {}", child.getChildId());
                Long parentFolderId = parentFolder == null ? null : parentFolder.getId();
                parentFolder = vaultClient.createFolder(new FolderCreationBody(parentFolderId, vaultId, false, pathPart.toString()));
            } else {
                parentFolder = existingFolder;
            }
        }
        return parentFolder;
    }

    public static VaultFolderDto getExistingFolderInVault(Path path, VaultFoldersCollectionDTO vaultFolders) {
        if (vaultFolders == null || vaultFolders.getMembers() == null) {
            return null;
        }
        for (VaultFolderDto folder : vaultFolders.getMembers()) {
            VaultFolderDto existingFolder = getExistingFolderInVault(path, folder);
            if (existingFolder != null) {
                return existingFolder;
            }
        }
        return null;
    }

    private static VaultFolderDto getExistingFolderInVault(Path path, VaultFolderDto folder) {
        if (folder == null) {
            return null;
        }

        if (path.getNameCount() == 1) {
            return folder.getNom().equals(path.getFileName().toString()) ? folder : null;
        }

        if (!folder.getNom().equals(path.getName(0).toString())) {
            return null;
        }

        List<VaultFolderDto> subFolders = folder.getSubFolders();
        if (subFolders != null) {
            for (VaultFolderDto sub : subFolders) {
                VaultFolderDto existingFolder = getExistingFolderInVault(path.subpath(1, path.getNameCount()), sub);
                if (existingFolder != null) {
                    return existingFolder;
                }
            }
        }
        return null;
    }

    /**
     * Upload contacts for a given vault.
     * @param vaultId is the ID of the vault to which contacts should be uploaded.
     * @param nextcloudFileContext is the context containing information about the Nextcloud file and its owner.
     * @throws JsonProcessingException
     */
    @Transactional
    public void computeContacts(Long vaultId, NextcloudFileContext nextcloudFileContext) throws JsonProcessingException {
        Set<ContactDto> contactsListToProcess =  buildContactList(nextcloudFileContext.getChild());
        log.info("{} contacts to send to vault {} for child {}", contactsListToProcess.size(), vaultId, nextcloudFileContext.getChild().getChildId());
        for(ContactDto contactToProcess : contactsListToProcess) {
            ContactBody contactConverted = new ContactBody();

            String firstName = StringUtils.firstNonBlank(contactToProcess.getFirstName(), "-");
            String lastName = StringUtils.firstNonBlank(contactToProcess.getLastName(), contactToProcess.getDenomination());

            contactConverted.setPrenom(firstName);
            contactConverted.setNom(lastName);
            contactConverted.setTelephone(contactToProcess.getPhoneNumber());
            contactConverted.setEmail(contactToProcess.getEmail() != null ? contactToProcess.getEmail() : "");
            contactConverted.setCommentaire(contactToProcess.getUrl() != null ? contactToProcess.getUrl() : "");

            fillEmptyFields(contactConverted);
            contactConverted.setBeneficiaireId(vaultId);
            contactConverted.setBeneficiaire("/api/v3/beneficiaries/" + vaultId);
            contactConverted.setBPrive(false);

            if (StringUtils.isAnyBlank(contactConverted.getPrenom(), contactConverted.getNom(), contactConverted.getTelephone())) {
                log.info("Contact {} skipped because a mandatory field is missing", contactToProcess.getId());
                continue;
            }
            try {
                vaultClient.createContact(contactConverted);
                trackingEventService.createWithData(EnumTrackingEvent.VAULT_CONTACT_SENT,
                        TrackingEventData.builder().contactId(contactToProcess.getId().toString()).build(),
                        nextcloudFileContext.getChild());
                log.info("Contact with id {} created successfully for vault: {}", contactToProcess.getId(), vaultId);
            } catch (FeignException e) {
                log.error("Failed to create contact with id {} for vault: {}. Status: {}, message: {}",
                        contactToProcess.getId(), vaultId, e.status(), e.getMessage());
                throw new VaultSendError("Failed to create contact: " + e.getMessage());
            } catch (Exception e) {
                log.error("Unexpected error while creating contact", e);
                throw new VaultSendError("Unexpected error : " + e.getMessage());
            }
        }
        log.info("Compute contacts DONE for vault: {}", vaultId);
    }

    private Set<ContactDto> buildContactList(ChildDto childDto) {
        List<Contact> contats = contactsRepository.findByPersonId(childDto.getPerson().getId());
        contats.addAll(contactsRepository.findByDepartmentAndPersonIdIsNull(departmentRepository.findByCode(childDto.getPerson().getDepartmentCode())));
        contats.addAll(contactsRepository.findByDepartmentAndPersonIdIsNull(departmentRepository.findByCode(defaultDepartmentCode)));
        return contats.stream().map(c -> ContactMapper.toDto(c, List.of())).collect(Collectors.toSet());
    }

    /**
     * Fill empty fields in the ContactBody object with default values.
     * @param contact is the ContactBody object to be filled.
     * @return the ContactBody object with all fields filled.
     */
    private void fillEmptyFields(ContactBody contact) {
        if(contact.getEmail() == null || contact.getEmail().isEmpty()) {
            contact.setEmail("");
        }
        if(contact.getAssociation() == null || contact.getAssociation().isEmpty()) {
            contact.setAssociation("");
        }
        if(contact.getBeneficiaire() == null || contact.getBeneficiaire().isEmpty()) {
            contact.setBeneficiaire("");
        }
        if(contact.getCommentaire() == null || contact.getCommentaire().isEmpty()) {
            contact.setCommentaire("");
        }
    }
}
