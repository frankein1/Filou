// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.controller;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

import org.apache.commons.io.IOUtils;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import com.docaposte.ase.aop.Track;
import com.docaposte.ase.config.security.SecurityContext;
import com.docaposte.ase.dto.ChildDto;
import com.docaposte.ase.dto.CreateAlbumDto;
import com.docaposte.ase.dto.DocumentContentDto;
import com.docaposte.ase.dto.DocumentDto;
import com.docaposte.ase.dto.FilePreviewRequestDto;
import com.docaposte.ase.dto.FolderDto;
import com.docaposte.ase.dto.MessageResponseDto;
import com.docaposte.ase.dto.MoveFileDto;
import com.docaposte.ase.dto.MoveSouvenirsDto;
import com.docaposte.ase.dto.PathFolderDto;
import com.docaposte.ase.dto.QuotaDto;
import com.docaposte.ase.dto.RenameDocumentDto;
import com.docaposte.ase.dto.SouvenirsByYearDto;
import com.docaposte.ase.dto.UploadFileDto;
import com.docaposte.ase.dto.UserDto;
import com.docaposte.ase.enums.EnumPermissionLevel;
import com.docaposte.ase.nextcloud.NextcloudFileContext;
import com.docaposte.ase.service.ChildService;
import com.docaposte.ase.service.PermissionService;
import com.docaposte.ase.service.nextcloud.NextcloudFileService;
import com.docaposte.ase.util.CommonUtils;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping(value = "/document", produces = "application/json")
@RequiredArgsConstructor
@Slf4j
public class DocumentController {

    private final NextcloudFileService nextcloudFileService;
    private final ChildService childService;
    private final PermissionService permissionService;

    @PreAuthorize("@authenticationService.hasDocumentPermissions(authentication)")
    @PostMapping("/sub-folders/create")
    @Track(code = "DOC_CREATE_SUB_FOLDER", change = true)
    public ResponseEntity<MessageResponseDto> createSubFolders(@Valid @RequestBody FolderDto subFolder)
            throws IOException {
        String nameFolder = nextcloudFileService.createSubFolders(subFolder, getNextcloudContext(EnumPermissionLevel.EDIT));
        return new ResponseEntity<>(new MessageResponseDto("Le dossier " + nameFolder + " a bien été créé "),
                HttpStatus.CREATED);
    }

    @PreAuthorize("@authenticationService.hasDocumentPermissions(authentication)")
    @PostMapping("/folders/create")
    @Track(code = "DOC_CREATE_FOLDER", change = true)
    public void createFolder(@Valid @RequestBody PathFolderDto pathFolder) throws IOException {
        nextcloudFileService.createFoldersIfNotExist(getNextcloudContext(EnumPermissionLevel.EDIT), pathFolder.getPath());
    }


    @PreAuthorize("@authenticationService.hasDocumentPermissions(authentication)")
    @PostMapping("/folders/delete")
    @Track(code = "DOC_DELETE", change = true)
    public ResponseEntity<MessageResponseDto> deleteFolders(@Valid @RequestBody PathFolderDto folder)
            throws IOException {
        String nameFolder = nextcloudFileService.deleteFolders(folder, getNextcloudContext(EnumPermissionLevel.DELETE));
        return new ResponseEntity<>(new MessageResponseDto("Le dossier " + nameFolder + " a bien été supprimé."),
                HttpStatus.OK);
    }

    @PreAuthorize("@authenticationService.hasDocumentPermissions(authentication)")
    @PostMapping("/folders/delete-content")
    @Track(code = "DOC_DELETE_CONTENT", change = true)
    public void deleteFolderContent(@Valid @RequestBody PathFolderDto folder) throws IOException {
        nextcloudFileService.deleteFolderContent(folder.getPath(), getNextcloudContext(EnumPermissionLevel.DELETE));
    }

    @PreAuthorize("@authenticationService.hasDocumentPermissions(authentication)")
    @GetMapping("/list-last")
    public ResponseEntity<List<DocumentDto>> listThreeLast() throws IOException {
        return new ResponseEntity<>(nextcloudFileService.listLastThreeDocuments(getNextcloudContext()), HttpStatus.OK);
    }

    @PreAuthorize("@authenticationService.hasDocumentPermissions(authentication)")
    @GetMapping("/list-by-category")
    @Track(code = "DOC_LIST")
    public ResponseEntity<List<DocumentDto>> listFolders() {
        return new ResponseEntity<>(nextcloudFileService.listDocumentsByCategory(getNextcloudContext()), HttpStatus.OK);
    }

    @PreAuthorize("hasAnyAuthority('SOUVENIR_VIEW')")
    @GetMapping("/souvenir/list-albums")
    @Track(code = "SOUVENIR_ALBUM_LIST")
    public ResponseEntity<List<DocumentDto>> listAlbumsSouvenir() throws IOException {
        return new ResponseEntity<>(nextcloudFileService.listAlbumsSouvenir(getNextcloudContext()), HttpStatus.OK);
    }

    @PreAuthorize("hasAnyAuthority('SOUVENIR_VIEW')")
    @GetMapping("/souvenir/list-by-year")
    @Track(code = "SOUVENIR_LIST_ALL")
    public ResponseEntity<List<SouvenirsByYearDto>> listAllSouvenirs() throws IOException {
        return new ResponseEntity<>(nextcloudFileService.listAllSouvenirs(getNextcloudContext()), HttpStatus.OK);
    }

    @PreAuthorize("hasAnyAuthority('SOUVENIR_VIEW')")
    @GetMapping("/souvenir/list-by-album")
    @Track(code = "SOUVENIR_LIST_BY_ALBUM")
    public ResponseEntity<List<DocumentDto>> listSouvenirsByAlbum(@RequestParam("albumName") String albumName) throws IOException {
        return new ResponseEntity<>(nextcloudFileService.listSouvenirsByAlbum(getNextcloudContext(), albumName), HttpStatus.OK);
    }

    @PreAuthorize("hasAnyAuthority('SOUVENIR_VIEW')")
    @GetMapping("/souvenir/list-favorites")
    public ResponseEntity<List<DocumentDto>> listFavoriteSouvenirs() throws IOException {
        return new ResponseEntity<>(nextcloudFileService.listFavoriteSouvenirs(getNextcloudContext()), HttpStatus.OK);
    }

    @PreAuthorize("hasAnyAuthority('SOUVENIR_EDIT')")
    @PostMapping("/souvenir/move-list")
    @Track(code = "SOUVENIR_MOVE_LIST", change = true)
    public void moveSouvenirsToAlbum(@Valid @RequestBody MoveSouvenirsDto moveSouvenirsDto) throws IOException {
        nextcloudFileService.moveSouvenirsToAlbum(getNextcloudContext(EnumPermissionLevel.DELETE), moveSouvenirsDto);
    }

    @PreAuthorize("hasAnyAuthority('SOUVENIR_EDIT')")
    @PostMapping("/souvenir/update-info")
    @Track(code = "SOUVENIR_UPDATE_INFO", change = true)
    public void updateSouvenirInfo(@Valid @RequestBody DocumentDto souvenir)  {
        nextcloudFileService.updateSouvenirInfo(getNextcloudContext(EnumPermissionLevel.EDIT), souvenir);
    }

    @PreAuthorize("hasAnyAuthority('SOUVENIR_EDIT')")
    @PostMapping("/souvenir/create-album")
    @Track(code = "SOUVENIR_CREATE_ALBUM", change = true)
    public void createAlbumSouvenir(@Valid @RequestBody CreateAlbumDto pathFolder) throws IOException {
        nextcloudFileService.createAlbumSouvenir(getNextcloudContext(EnumPermissionLevel.EDIT), pathFolder.getName());
    }

    @PostMapping("/souvenir/preview")
    @Track(code = "SOUVENIR_PREVIEW")
    public byte[] filePreview(@Valid @RequestBody FilePreviewRequestDto uploadFile) {
        return nextcloudFileService.filePreview(uploadFile);
    }

    @GetMapping("/souvenir")
    @PreAuthorize("hasAnyAuthority('SOUVENIR_VIEW')")
    @Track(code = "SOUVENIR_GET_INFO")
    public ResponseEntity<DocumentDto> getSouvenirInfo(
            @RequestParam("albumName") String albumName,
            @RequestParam("souvenirName") String souvenirName) throws IOException {
        DocumentDto souvenir = nextcloudFileService.getSouvenirInfo(getNextcloudContext(), albumName, souvenirName);
        return ResponseEntity.status(HttpStatus.OK).body(souvenir);
    }

    @GetMapping("/souvenir/content")
    @PreAuthorize("hasAnyAuthority('SOUVENIR_VIEW')")
    @Track(code = "SOUVENIR_GET_CONTENT")
    public ResponseEntity<StreamingResponseBody> getSouvenirContent(
            @RequestParam("albumName") String albumName,
            @RequestParam("souvenirName") String souvenirName) throws IOException {
        InputStream content = nextcloudFileService.getSouvenirContent(getNextcloudContext(), albumName, souvenirName);
        StreamingResponseBody stream = outputStream -> IOUtils.copy(content, outputStream);
        return ResponseEntity.status(HttpStatus.OK).body(stream);
    }

    @PreAuthorize("@authenticationService.hasDocumentPermissions(authentication)")
    @PostMapping("/file/upload/document")
    @Track(code = "DOC_CREATE_CONTENT", change = true)
    public void uploadDocument(@Valid @ModelAttribute UploadFileDto uploadFile) throws IOException, HttpMediaTypeNotSupportedException {
        nextcloudFileService.uploadDocument(uploadFile, getNextcloudContext(EnumPermissionLevel.EDIT));
    }

    @PreAuthorize("hasAnyAuthority('SOUVENIR_EDIT')")
    @PostMapping("/file/upload/souvenir")
    @Track(code = "SOUVENIR_CREATE", change = true)
    public void uploadSouvenir(@Valid @ModelAttribute UploadFileDto uploadFile) throws IOException, HttpMediaTypeNotSupportedException {
        nextcloudFileService.uploadSouvenir(uploadFile, getNextcloudContext(EnumPermissionLevel.EDIT));
    }

    @PreAuthorize("@authenticationService.hasDocumentPermissions(authentication)")
    @PostMapping("/file/delete")
    public void deleteFile(@Valid @RequestBody PathFolderDto uploadFile) throws IOException {
        nextcloudFileService.deleteFile(uploadFile, getNextcloudContext(EnumPermissionLevel.DELETE));
    }

    @PreAuthorize("@authenticationService.hasDocumentPermissions(authentication)")
    @PostMapping("/file/move")
    @Track(code = "DOC_MOVE", change = true)
    public void moveFile(@Valid @RequestBody MoveFileDto moveFileDto) throws IOException {
        nextcloudFileService.moveFile(getNextcloudContext(EnumPermissionLevel.DELETE), moveFileDto.getSourceFilePath(), moveFileDto.getDestinationFolderPath());
    }

    @PreAuthorize("@authenticationService.hasDocumentPermissions(authentication)")
    @PostMapping("/rename")
    @Track(code = "DOC_RENAME", change = true)
    public void renameDocument(@Valid @RequestBody RenameDocumentDto renameDocumentDto) throws IOException {
        nextcloudFileService.renameDocument(renameDocumentDto, getNextcloudContext(EnumPermissionLevel.DELETE));
    }

    @PreAuthorize("@authenticationService.hasDocumentPermissions(authentication)")
    @Track(code = "FILE_DOWWLOAD")
    @PostMapping("/file/download")
    public ResponseEntity<StreamingResponseBody> downloadFile(@Valid @RequestBody PathFolderDto folderDto,
            HttpServletResponse response) throws IOException {
        DocumentContentDto documentContent = nextcloudFileService.downloadDocuments(getNextcloudContext(EnumPermissionLevel.VIEW), folderDto.getPath(), false);
        HttpHeaders headers = new HttpHeaders();
        StreamingResponseBody stream = null;
        if (documentContent.getSingleFileContent() != null) {
            stream = outputStream -> {
                try (InputStream autoCloseIn = documentContent.getSingleFileContent()) {
                    IOUtils.copy(autoCloseIn, outputStream);
                }
            };
            headers.add(HttpHeaders.CONTENT_DISPOSITION,
                    String.format("attachment; filename=\"%s\"", documentContent.getDocumentName()));
            headers.setContentType(CommonUtils.getMediaType(documentContent.getContentType()));
        }
        return ResponseEntity.status(HttpStatus.OK).headers(headers).body(stream);
    }

    @PreAuthorize("@authenticationService.hasDocumentPermissions(authentication)")
    @Track(code = "FILE_DOWWLOAD")
    @PostMapping("/file/streaming-download")
    public ResponseEntity<StreamingResponseBody> downloadLargeFile(@RequestParam String path,
            @RequestParam Long childId, @RequestParam String nextcloudToken,
            HttpServletResponse response) throws IOException {
        permissionService.checkUserHasRightsOnChild(SecurityContext.getUser().getIdUser(), childId);
        ChildDto childDto = childService.findByChildId(childId).toChildDto();
        UserDto userDto = SecurityContext.getUser();
        userDto.setNextcloudToken(nextcloudToken);
        NextcloudFileContext context = new NextcloudFileContext(userDto, childDto, EnumPermissionLevel.VIEW);
        DocumentContentDto documentContent = nextcloudFileService.downloadDocuments(context, path, true);
        StreamingResponseBody stream = outputStream -> {
            try {
                nextcloudFileService.addDocumentToStream(documentContent, context, outputStream);
            } catch (Exception e) {
                log.error("Error during document download", e);
            }
        };
        HttpHeaders headers = new HttpHeaders();
        headers.add(HttpHeaders.CONTENT_DISPOSITION,
                String.format("attachment; filename=\"%s\"", documentContent.getDocumentName()));
        headers.setContentType(CommonUtils.getMediaType(documentContent.getContentType()));
        return ResponseEntity.status(HttpStatus.OK).headers(headers).body(stream);
    }

    private NextcloudFileContext getNextcloudContext() {
        return new NextcloudFileContext(SecurityContext.getUser(), SecurityContext.getChild(), EnumPermissionLevel.VIEW);
    }

    private NextcloudFileContext getNextcloudContext(EnumPermissionLevel permLevel) {
        return new NextcloudFileContext(SecurityContext.getUser(), SecurityContext.getChild(), permLevel);
    }

    @GetMapping("/file/get-quota-infos")
    public ResponseEntity<QuotaDto> getQuotaInfos() throws IOException {
        QuotaDto quota = nextcloudFileService.getQuotaInfos();
        return ResponseEntity.ok(quota);
    }
}
