// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.service.nextcloud;


import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URISyntaxException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.rmi.UnexpectedException;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import javax.xml.namespace.QName;

import com.github.sardine.DavQuota;
import com.github.sardine.DavResource;
import com.github.sardine.Sardine;
import com.github.sardine.impl.SardineException;
import com.github.sardine.util.SardineUtil;
import org.apache.commons.compress.archivers.zip.ZipArchiveEntry;
import org.apache.commons.compress.archivers.zip.ZipArchiveOutputStream;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.tika.config.TikaConfig;
import org.apache.tika.exception.TikaException;
import org.apache.tika.io.TikaInputStream;
import org.apache.tika.metadata.Metadata;
import org.apache.tika.metadata.TikaCoreProperties;
import org.apache.tika.mime.MediaType;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.util.UriComponentsBuilder;
import org.w3c.dom.Element;

import com.docaposte.ase.config.security.SecurityContext;
import com.docaposte.ase.dto.AclDto;
import com.docaposte.ase.dto.ChildDto;
import com.docaposte.ase.dto.DocumentContentDto;
import com.docaposte.ase.dto.DocumentDto;
import com.docaposte.ase.dto.FileMetadata;
import com.docaposte.ase.dto.FilePreviewRequestDto;
import com.docaposte.ase.dto.FolderDto;
import com.docaposte.ase.dto.GroupRequestDto;
import com.docaposte.ase.dto.MoveSouvenirsDto;
import com.docaposte.ase.dto.NextcloudFileDto;
import com.docaposte.ase.dto.PathFolderDto;
import com.docaposte.ase.dto.QuotaDto;
import com.docaposte.ase.dto.RenameDocumentDto;
import com.docaposte.ase.dto.SouvenirsByMonthDto;
import com.docaposte.ase.dto.SouvenirsByYearDto;
import com.docaposte.ase.dto.UploadFileDto;
import com.docaposte.ase.dto.UserDto;
import com.docaposte.ase.entity.Child;
import com.docaposte.ase.entity.DocumentCategory;
import com.docaposte.ase.entity.NextcloudFile;
import com.docaposte.ase.entity.User;
import com.docaposte.ase.enums.EnumSizeUnits;
import com.docaposte.ase.enums.FilePermission;
import com.docaposte.ase.exceptions.document.DirectoryAlreadyExistException;
import com.docaposte.ase.exceptions.document.PathNotFoundException;
import com.docaposte.ase.exceptions.groupFolders.ResourceNotExistException;
import com.docaposte.ase.http.NextcloudAdminClient;
import com.docaposte.ase.http.NextcloudUserClient;
import com.docaposte.ase.nextcloud.NextcloudFileContext;
import com.docaposte.ase.repository.ChildRepository;
import com.docaposte.ase.repository.DocumentCategoryRepository;
import com.docaposte.ase.repository.NextcloudFileRepository;
import com.docaposte.ase.repository.UserRepository;
import com.docaposte.ase.util.CommonUtils;
import com.docaposte.ase.util.DateUtils;
import com.docaposte.ase.util.NextcloudUtils;
import com.drew.imaging.ImageMetadataReader;
import com.drew.imaging.ImageProcessingException;
import com.drew.metadata.exif.ExifSubIFDDirectory;

import jakarta.transaction.Transactional;
import jakarta.transaction.Transactional.TxType;
import jakarta.validation.Valid;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.ForbiddenException;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class NextcloudFileService extends NextcloudAbstractService {

    private NextcloudUserClient nextcloudUserClient;
    private NextcloudFileRepository nextcloudFileRepository;
    private DocumentCategoryRepository documentCategoryRepository;
    private ChildRepository childRepository;

    private static final String REMOTE_DAV_FILE = "/remote.php/dav/files/";
    private static final String TYPE_DIRECTORY = "directory";
    public static final List<MediaType> DOCUMENT_MEDIA_TYPES =
            List.of(MediaType.image("png"), MediaType.image("jpg"), MediaType.image("jpeg"), MediaType.application("pdf"));
    public static final List<MediaType> SOUVENIR_MEDIA_TYPES =
            List.of(MediaType.image("png"), MediaType.image("jpg"), MediaType.image("jpeg"));
    private static final String SOUVENIRS_FOLDER = "Souvenirs";
    private static final String ALL_SOUVENIRS_FOLDER = "Tous";
    private static final TikaConfig TIKA_CONFIG;

    static {
        try {
            TIKA_CONFIG = new TikaConfig();
        } catch (Exception e) {
            throw new ExceptionInInitializerError(e);
        }
    }
    private static final String NAMESPACE_OC = "http://owncloud.org/ns";
    private static final String PREFIX_OC = "oc";
    private static final String QNAME_PERMISSIONS = "permissions";
    private static final String QNAME_FILEID = "fileid";
    private static final String QNAME_DISPLAYNAME = "displayname";
    private static final String NAMESPACE_NC = "http://nextcloud.org/ns";
    private static final String PREFIX_NC = "nc";
    private static final String QNAME_AC_LIST = "inherited-acl-list";

    public NextcloudFileService(NextcloudAdminClient nextcloudClient, NextcloudUserClient nextcloudUserClient, UserRepository userRepository,
                                NextcloudFileRepository nextcloudFileRepository,
                                DocumentCategoryRepository documentCategoryRepository,
                                ChildRepository childRepository) {
        super(nextcloudClient, userRepository);
        this.nextcloudUserClient = nextcloudUserClient;
        this.nextcloudFileRepository = nextcloudFileRepository;
        this.documentCategoryRepository = documentCategoryRepository;
        this.childRepository = childRepository;
    }

    public String buildGroupName(GroupRequestDto groupFolders) {
        String[] dateArray = groupFolders.getDateOfBirth().split("-");
        String date = dateArray[0] + dateArray[1] + dateArray[2];
        return String.format("%s_%s_%s_%s", groupFolders.getFamilyName(), groupFolders.getFirstName(), date,
                groupFolders.getId());
    }

    public String createSubFolders(FolderDto subFolder, NextcloudFileContext context) throws IOException {
        log.info("Creating Nextcloud sub folder : {}", subFolder.getName());
        boolean isExistDirectory = isExistDirectory(subFolder, context);
        boolean isExistParentDirectory = isExistParentDirectory(subFolder, context);
        Sardine sardine = getSardine(context);
        if (!isExistParentDirectory) {
            throw new PathNotFoundException("Le chemin " + subFolder.getPath() + " n'existe pas.");
        } else if (isExistDirectory && !subFolder.isSkipAlreadyExists()) {
            throw new DirectoryAlreadyExistException("Le dossier " + subFolder.getName() + " existe déjà.");
        } else if (isExistDirectory && subFolder.isSkipAlreadyExists()) {
            log.warn("The sub folder already exists {}, process continues", createPath(subFolder.getPath(), subFolder.getName()));
        } else {
            sardine.createDirectory(buildNextcloudUrlEncoded(context, subFolder.getPath(), subFolder.getName()));
            log.info("Child {} - Folder created : {}", context.getChild().getChildId(), subFolder.getName());
            return subFolder.getName();
        }
        return subFolder.getName();
    }

    public String deleteFolders(PathFolderDto pathFolderDto, NextcloudFileContext context) throws IOException {
        log.info("Deleting Nextcloud folders");
        Sardine sardine = getSardine(context);
        boolean isExistDirectory = isExistPath(pathFolderDto.getPath(), context);
        if (isExistDirectory) {
            try {
                sardine.delete(buildNextcloudUrlEncoded(context, pathFolderDto.getPath()));
            } catch (SardineException e) {
                isExistDirectory = isExistPath(pathFolderDto.getPath(), context);
                if (isExistDirectory) {
                    throw e;
                } else {
                    log.warn("Eror during folder deletion but folder has been deleted => nextcloud bug to take care of");
                }
            }
            log.info("Folder deleted");
            log.debug("Folder deleted {}", pathFolderDto.getPath());
            return pathFolderDto.getPath();
        } else if (pathFolderDto.isSkipAlreadyExists()) {
            log.debug("No error but folder does not exist");
            return "Le chemin " + pathFolderDto.getPath() + " n'existe pas.";
        } else {
            throw new PathNotFoundException("Le chemin " + pathFolderDto.getPath() + " n'existe pas.");
        }
    }

    public void uploadDocument(@Valid UploadFileDto uploadFile, NextcloudFileContext nextcloudContext) throws HttpMediaTypeNotSupportedException, IOException {
        log.info("Uploading file");
        uploadFile(uploadFile, nextcloudContext, DOCUMENT_MEDIA_TYPES);
    }

    public void uploadSouvenir(@Valid UploadFileDto uploadFile, NextcloudFileContext nextcloudContext) throws HttpMediaTypeNotSupportedException, IOException {
        log.info("Uploading souvenir");
        uploadFile(uploadFile, nextcloudContext, SOUVENIR_MEDIA_TYPES);
    }

    public void uploadFile(UploadFileDto uploadFile, NextcloudFileContext context, List<MediaType> acceptedMediaTypes)
            throws IOException, HttpMediaTypeNotSupportedException {
        log.info("Uploafing file");
        Sardine sardine = getSardine(context);

        MultipartFile file = uploadFile.getFile();
        try {
            if (file.isEmpty()) {
                throw new BadRequestException("File is empty");
            }
            if (!isMimeTypeValide(file, acceptedMediaTypes)) {
                throw new HttpMediaTypeNotSupportedException("Wrong media type, it should be : PDF, JPG or PNG");
            }
            List<FilePermission> permissions = getPermissions(context, uploadFile.getPath());
            if (!permissions.contains(FilePermission.WRITE)) {
                throw new ForbiddenException("Pas de droit d'écriture sur ce dossier");
            }

            String fileRelativePath = createPath(uploadFile.getPath(), uploadFile.getFile().getOriginalFilename()).toString();
            String fileFullPath = buildNextcloudUrlEncoded(context, fileRelativePath);
            try (InputStream inputStream = file.getInputStream()) {
                sardine.put(fileFullPath, inputStream);
            }

            Child persistedChild = childRepository.findById(context.getChild().getChildId())
                    .orElseThrow(() -> new IllegalStateException("Child not found"));

            //Save document Metadata like photo taken date
            saveMetadata(context, fileRelativePath, uploadFile, persistedChild);

        } catch (SardineException e) {
            if (HttpStatusCode.valueOf(e.getStatusCode()) == HttpStatus.NOT_FOUND) {
                throw new PathNotFoundException("Le chemin " + uploadFile.getPath() + " n'existe pas.");
            }
            throw e;
        }
    }

    private void saveMetadata(NextcloudFileContext context, String fileRelativePath, UploadFileDto uploadFile, Child persistedChild) throws IOException {
        DocumentDto document = getDocument(context, fileRelativePath);
        if(document != null){
            nextcloudFileRepository.deleteById(document.getFileId());
        }
        else{
            throw new ResourceNotExistException("Le chemin vers le fichier " + fileRelativePath + " est introuvable");
        }

        FileMetadata metadata = new FileMetadata();
        metadata.setUploadDate(Instant.now().toString());
        if (uploadFile.getSouvenirOriginalDate() != null) {
            metadata.setOriginalDate(uploadFile.getSouvenirOriginalDate().toString());
        } else {
            Instant originalDate = getOriginalDate(uploadFile.getFile().getInputStream());
            if (originalDate != null) {
                metadata.setOriginalDate(originalDate.toString());
            }
        }
        metadata.setDescription(uploadFile.getSouvenirDescription());
        metadata.setPlace(uploadFile.getSouvenirPlace());
        metadata.setName(uploadFile.getSouvenirName());
        metadata.setAuthorKeycloakId(context.getUser().getKeycloakId());

        NextcloudFile nextcloudFile = NextcloudFile
                .builder()
                .fileId(document.getFileId())
                .metadata(metadata)
                .createdDate(Instant.now())
                .child(persistedChild)
                .build();
        nextcloudFileRepository.save(nextcloudFile);
    }

    private DocumentDto getDocument(NextcloudFileContext context, String fileRelativePath) throws IOException {
        List<DocumentDto> docs = this.listDocuments(context, fileRelativePath, 0);
        if (docs == null || docs.isEmpty() || docs.size() > 1) {
            return null;
        }
        return docs.get(0);
    }

    private Instant getOriginalDate(InputStream inputStream) {
        try {
            com.drew.metadata.Metadata metadata = ImageMetadataReader.readMetadata(inputStream);
            ExifSubIFDDirectory directory = metadata.getFirstDirectoryOfType(ExifSubIFDDirectory.class);
            if (directory != null && directory.getDateOriginal() != null) {
                return directory.getDateOriginal().toInstant();
            }
        } catch (ImageProcessingException | IOException _) {
            log.error("Error while getting capture date of photo");
        }
        return null;
    }

    private boolean isMimeTypeValide(MultipartFile file, List<MediaType> acceptedMediaTypes) throws IOException {
        try {
            MediaType mimeType = detectFileType(file.getInputStream(), file.getName());
            boolean isValid = acceptedMediaTypes.contains(mimeType);
            if (!isValid) {
                log.warn("FileUpload - Media type not accepted, detected type is : " + mimeType);
            }
            return isValid;
        } catch (TikaException e) {
            log.error("Error getting media type with Tika", e);
            return false;
        }
    }

    public MediaType detectFileType(InputStream stream, String fileName) throws IOException, TikaException {
        Metadata metadata = new Metadata();
        metadata.set(TikaCoreProperties.RESOURCE_NAME_KEY, fileName);
        return TIKA_CONFIG.getDetector().detect(TikaInputStream.get(stream), metadata);
    }


    private String buildNextcloudUrlEncoded(NextcloudFileContext context, String rootPath, String... morePath) {
        Objects.requireNonNull(context.getChild(), "Child should not be null");
        String nextcloudGroup = context.getChild().getNextcloudGroup();
        Objects.requireNonNull(nextcloudGroup, "Nextcloud group should not be null");

        Path path = createPath(rootPath, morePath);
        checkPermissions(path, nextcloudGroup, context);
        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(buildRemoteFilesUrl())
                .pathSegment(getNextcloudId(context));

        // Add child group if not already present
        if (!createPath("/", path.toString()).startsWith(createPath("/", nextcloudGroup))) {
            uriBuilder.pathSegment(nextcloudGroup);
        }
        path.iterator().forEachRemaining(p -> uriBuilder.pathSegment(p.getFileName().toString()));
        return uriBuilder.encode().toUriString();
    }

    private void checkPermissions(Path path, String nextcloudGroup, NextcloudFileContext context) {
        UserDto user = context.getUser();
        if (user != null) {
            int indexCategory = 0;
            if (path.startsWith(createPath("/", nextcloudGroup))) {
                indexCategory = 1;
            }
            if (path.getNameCount() <= indexCategory) {
                throw new IllegalArgumentException("Not access to child root directory in Nextcloud : " + path);
            }
            String category = path.getName(indexCategory).toString();
            if (StringUtils.isBlank(category)) {
                throw new IllegalArgumentException("Document category is mandatory to access Nextcloud resources : " + path);
            }
            //Check Permission if user exists, otherwise this is backend internal call like scheduler
            if (context.getPermissionLevel() == null) {
                throw new IllegalArgumentException("Permission level is mandatory to access Nextcloud resources : " + path);
            }
            if (!hasUserPermissionOnCategory(category, user, context)) {
                throw new ForbiddenException("User has no access for this Nextcloud resource " + path);
            }
        }
    }

    private boolean hasUserPermissionOnCategory(String category, UserDto user, NextcloudFileContext context) {
        DocumentCategory docCategory = documentCategoryRepository.getFirstByCategoryLabel(category);
        if (docCategory == null) {
            log.info("Document category requested does not exist : " + category);
            return false;
        } else {
            String permission = docCategory.getPermissionCode() + "_" + context.getPermissionLevel().name();
            return user.getPermissions().contains(permission);
        }
    }

    private List<FilePermission> getPermissions(NextcloudFileContext context, String relativeDirectoryPath)
            throws IOException {
        List<DocumentDto> docs = listDocuments(context, relativeDirectoryPath, 0);
        if (docs == null || docs.isEmpty()) {
            throw new PathNotFoundException("Le chemin " + relativeDirectoryPath + " n'existe pas.");
        } else if (docs.size() == 1) {
            return docs.get(0).getPermissions();
        } else {
            throw new UnexpectedException("There should not be many results when checking directory permissions");
        }
    }

    public void createFoldersIfNotExist(NextcloudFileContext context, String pathString) throws IOException {
        log.info("Creating Nextcloud folder : {}", pathString);
        Path fullPath = Path.of(pathString);
        Path onGoingPath = Path.of("/");
        String nextclopudGroup = context.getChild().getNextcloudGroup();
        for (int i = 0; i < fullPath.getNameCount(); i++) {
            if (!pathEquals(fullPath.getName(i).toString(), nextclopudGroup)) {
                createSubFolders(FolderDto.builder().path(onGoingPath.toString()).name(fullPath.getName(i).toString())
                        .skipAlreadyExists(true).build(), context);
            }
            onGoingPath = onGoingPath.resolve(fullPath.getName(i));
        }
    }

    public void renameDocument(RenameDocumentDto renameDocumentDto, NextcloudFileContext context) throws IOException {
        log.info("Rename document : {} into {}", renameDocumentDto.getPath(), renameDocumentDto.getNewName());
        Sardine sardine = getSardine(context);
        boolean isExistPath = isExistPath(renameDocumentDto.getPath(), context);
        if (isExistPath) {
            boolean override = false;
            Path actualPath = Paths.get(renameDocumentDto.getPath());
            Path newPath = replaceLastPart(actualPath, renameDocumentDto.getNewName());
            sardine.move(buildNextcloudUrlEncoded(context, renameDocumentDto.getPath()),
                    buildNextcloudUrlEncoded(context, newPath.toString()), override);
        } else {
            throw new PathNotFoundException("Le chemin " + renameDocumentDto.getPath() + " n'existe pas.");
        }
    }

    public void setPermissions(NextcloudFileContext context, List<AclDto> acls, String path) throws IOException {
        Sardine sardine = getSardine(context);
        Element permissionElt = NextcloudUtils.createAclListElement(acls);
        sardine.patch(buildNextcloudUrlEncoded(context, context.getChild().getNextcloudGroup(), path), List.of(permissionElt), List.of());
    }

    public void deleteFile(PathFolderDto uploadFile, NextcloudFileContext context) throws IOException {
        log.info("Deleting file :{}", uploadFile.getPath());
        Sardine sardine = getSardine(context);
        DocumentDto document = getDocument(context, uploadFile.getPath());
        if (document != null) {
            sardine.delete(buildNextcloudUrlEncoded(context, uploadFile.getPath()));
            nextcloudFileRepository.deleteById(document.getFileId());
        } else {
            throw new PathNotFoundException("Le chemin " + uploadFile.getPath() + " n'existe pas.");
        }
    }

    public boolean isExistParentDirectory(FolderDto folder, NextcloudFileContext context) throws IOException {
        Sardine sardine = getSardine(context);
        String nextcloudGroup = context.getChild().getNextcloudGroup();
        Path rootPath = createPath("/", nextcloudGroup);
        //Don't need to check for child root folder, it should exist
        if (pathEquals(rootPath.toString(), folder.getPath())) {
            return true;
        }
        return sardine.exists(buildNextcloudUrlEncoded(context, folder.getPath()));
    }

    public boolean isExistDirectory(FolderDto folder, NextcloudFileContext context) throws IOException {
        Sardine sardine = getSardine(context);
        return sardine.exists(buildNextcloudUrlEncoded(context, folder.getPath(), folder.getName()));
    }

    public boolean isExistPath(String path, NextcloudFileContext context) throws IOException {
        Sardine sardine = getSardine(context);
        return sardine.exists(buildNextcloudUrlEncoded(context, path));
    }

    public List<DocumentDto> listLastThreeDocuments(NextcloudFileContext nextcloudContext) {
        return listDocumentsByCategory(nextcloudContext)
                .stream()
                .flatMap(docCategory -> docCategory.getDocuments().stream())
                .filter(doc -> doc.getUploadDate() != null)
                .sorted(Comparator.comparing(DocumentDto::getUploadDate).reversed())
                .limit(3)
                .toList();
    }


    public List<DocumentDto> listDocuments(NextcloudFileContext context) throws IOException {
        return listDocuments(context, "", 10);
    }

    public List<DocumentDto> listDocuments(NextcloudFileContext context, String path, int depth) throws IOException {
        return listDocuments(context, path, depth, 0, true, false, null);
    }

    public List<DocumentDto> listDocuments(NextcloudFileContext context, String path, int depth,
                                           int limit, boolean keepDirectories, boolean sortByDate, String excludedPath) throws IOException {

        Sardine sardine = getSardine(context);

        String fullPath = buildNextcloudUrlEncoded(context, path);

        List<DavResource> docs = sardine.list(fullPath, depth,
                Set.of(SardineUtil.createQNameWithDefaultNamespace(QNAME_DISPLAYNAME),
                        new QName(NAMESPACE_NC, QNAME_AC_LIST, PREFIX_NC),
                        new QName(NAMESPACE_OC, QNAME_PERMISSIONS, PREFIX_OC),
                        new QName(NAMESPACE_OC, QNAME_FILEID, PREFIX_OC)));

        Stream<DavResource> davStream = docs.stream();
        if (!keepDirectories) {
            davStream = davStream.filter(dav -> !dav.isDirectory());
        }
        List<DocumentDto> documents = davStream.map(dav -> {
            String pathFile = dav.getPath().replace(REMOTE_DAV_FILE, StringUtils.EMPTY).replace(getNextcloudId(context), StringUtils.EMPTY);
            return DocumentDto.builder()
                    .path(pathFile)
                    .folder(getNameParent(pathFile))
                    .folderPath(getParentPath(pathFile).toString())
                    .name(dav.getDisplayName().replace(getNextcloudId(context), StringUtils.EMPTY))
                    .directory(dav.getContentType().contains(TYPE_DIRECTORY)).contentType(dav.getContentType())
                    .modificationDate(dav.getModified().toInstant()).modificationDate(dav.getModified().toInstant())
                    .permissions(NextcloudUtils.getPermissions(dav.getCustomProps().get(QNAME_PERMISSIONS)))
                    .fileId(dav.getCustomProps().get(QNAME_FILEID)).folder(getNameParent(pathFile)).build();
        }).toList();

        addMetadata(documents);

        Stream<DocumentDto> docsStream = documents.stream();
        if (StringUtils.isNotBlank(excludedPath)) {
            docsStream = docsStream.filter(d -> !d.getPath().contains(excludedPath));
        }
        if (sortByDate) {
            docsStream = docsStream
                    .filter(d -> d.getUploadDate() != null)
                    .sorted(Comparator.comparing(DocumentDto::getUploadDate).reversed());
        }
        if (limit > 0) {
            docsStream = docsStream.limit(limit);
        }
        return docsStream.toList();
    }

    private void addMetadata(List<DocumentDto> documents) {
        Map<String, DocumentDto> mapFileIdDocument = documents.stream().collect(Collectors.toMap(DocumentDto::getFileId, d -> d));
        List<NextcloudFile> nextcloudFileList = nextcloudFileRepository.findByFileIdIn(mapFileIdDocument.keySet());
        List<String> userIds = nextcloudFileList.stream().map(nf -> nf.getMetadata().getAuthorKeycloakId()).toList();
        Map<String, User> mapUsers = userRepository.findByKeycloakIdIn(userIds).stream().collect(Collectors.toMap(User::getKeycloakId, u -> u));

        nextcloudFileList.forEach(file -> {
            FileMetadata metadata = file.getMetadata();
            DocumentDto document = mapFileIdDocument.get(file.getFileId());
            if (document != null) {
                document.setUploadDate(DateUtils.stringToInstant(metadata.getUploadDate()));
                document.setSouvenirDate(DateUtils.stringToInstant(metadata.getOriginalDate()));
                document.setSouvenirDescription(metadata.getDescription());
                document.setSouvenirName(metadata.getName());
                document.setSouvenirPlace(metadata.getPlace());
                User author = mapUsers.get(metadata.getAuthorKeycloakId());
                if (author != null) {
                    document.setSouvenirAuthorFirstName(author.getPerson().getFirstName());
                    document.setSouvenirAuthorLastName(author.getPerson().getLastName());
                }
            }
        });
    }

    private Path getParentPath(String path) {
        if (path == null || path.isEmpty()) {
            return null;
        }
        return Path.of(path).getParent();
    }

    private String getNameParent(String path) {
        Path parentPath = getParentPath(path);
        if (parentPath == null || parentPath.getFileName() == null) {
            return StringUtils.EMPTY;
        }
        return parentPath.getFileName().toString();
    }

    private String buildRemoteFilesUrl() {
        return nextcloudUrl + REMOTE_DAV_FILE;
    }

    @Transactional(value = TxType.REQUIRES_NEW)
    public void markFileAsVaultProcessed(String fileId) {
        NextcloudFile file = nextcloudFileRepository.findByFileId(fileId);
        file.setVaultProcessed(true);
    }

    /**
     * List all documents of a user, gathered by category like Administratif,
     * Santé... Each category is a folder which can contains files or folders
     *
     * @param context
     */
    public List<DocumentDto> listDocumentsByCategory(NextcloudFileContext context) {

        // First loop for main categories (Administratif, Santé....)
        Map<String, List<DocumentCategory>> documentCategoryMap =
                documentCategoryRepository.findAll().stream()
                        .filter(category -> BooleanUtils.isTrue(category.getVisible()))
                        .collect(Collectors.groupingBy(DocumentCategory::getCategoryLabel));
        List<String> categoryLabels = documentCategoryRepository.listVisibleCategories();
        UserDto user = SecurityContext.getUser();
        List<DocumentDto> listToReturn = categoryLabels.stream().parallel()
                .filter(category ->  hasUserPermissionOnCategory(category, user, context))
                .map(categoryLabel -> {
                    try {
                        List<DocumentCategory> docCategories = documentCategoryMap.get(categoryLabel);
                        List<DocumentDto> allDocs = listDocuments(context, buildChildPath(context, categoryLabel), 2);

                        DocumentDto categoryFolder = findDocumentOrCreate(allDocs, Paths.get(buildChildPath(context, categoryLabel)));
                        categoryFolder.setFolder(categoryFolder.getPath());
                        categoryFolder.setCategoryCode(docCategories.get(0).getCategoryCode());
                        // Second loop for documents in the category

                        // Set expected documents (Acte de naissance, Passeport ...)
                        Set<DocumentDto> documents = docCategories.stream().map(docCategory -> {
                            DocumentDto subFolder = findDocumentOrCreate(allDocs, createPath(categoryFolder.getPath(), docCategory.getDocumentName()));
                            subFolder.setDirectory(true);
                            subFolder.setExpected(true);
                            subFolder.setFolder(subFolder.getPath());
                            return subFolder;
                        }).collect(Collectors.toSet());

                        // Find other documents that are not expected
                        Set<DocumentDto> docsInFolder = findDocumentsInFolder(allDocs, categoryFolder.getPath()).stream()
                                .filter(doc -> !documents.contains(doc)).collect(Collectors.toSet());
                        docsInFolder.forEach(doc -> doc.setFolder(categoryFolder.getPath()));
                        documents.addAll(docsInFolder);

                        // Set files of documents
                        documents.stream().forEach(docInFolder -> {
                            Set<DocumentDto> files = findDocumentsInFolder(allDocs, docInFolder.getPath());
                            docInFolder.setDocuments(files);
                            docInFolder.setCategory(categoryLabel);
                            if (!files.isEmpty()) {
                                DocumentDto firstFile = files.iterator().next();
                                docInFolder.setUploadDate(firstFile.getUploadDate());
                            }
                        });

                        categoryFolder.setDocuments(documents);
                        return categoryFolder;
                    } catch (IOException e) {
                        log.error("Error while listing documents", e);
                        throw new RuntimeException(e);
                    }
                }).toList();

        return listToReturn;
    }

    private Path createPath(String firstPath, String... morePath) {
        if (morePath != null) {
            Path path = Paths.get(firstPath);
            for (String p : morePath) {
                path = path.resolve(p);
            }
            return path;
        } else {
            return Paths.get(firstPath);
        }
    }

    public void moveFile(NextcloudFileContext context, String sourceFilePath, String destFolderPath) throws IOException {
        log.info("Moving file from {} to {}", sourceFilePath, destFolderPath);

        Sardine sardine = getSardine(context);

        String pathSrcFileString = buildNextcloudUrlEncoded(context, sourceFilePath);

        String fileName = Paths.get(sourceFilePath).getFileName().toString();


        String pathDestinationString = buildNextcloudUrlEncoded(context, destFolderPath, fileName);

        sardine.move(pathSrcFileString, pathDestinationString);
    }


    private String buildChildPath(NextcloudFileContext context, String path) {
        Objects.requireNonNull(context.getChild(), "Child should not be null");
        Objects.requireNonNull(context.getChild().getNextcloudGroup(), "Nextcloud group should not be null");
        return createPath("/", context.getChild().getNextcloudGroup(), path).toString();
    }

    private Set<DocumentDto> findDocumentsInFolder(List<DocumentDto> allDocs, String folderPath) {
        return allDocs.stream().filter(doc -> {
            Path parentFolder = Path.of(doc.getPath()).getParent();
            return parentFolder != null && parentFolder.equals(Path.of(folderPath));
        }).collect(Collectors.toSet());
    }

    private DocumentDto findDocumentByPath(List<DocumentDto> allDocs, String path) {
        return allDocs.stream().filter(doc -> pathEquals(doc.getPath(), path)).findFirst().orElse(null);
    }

    private DocumentDto findDocumentOrCreate(List<DocumentDto> allDocs, Path path) {
        return allDocs
                .stream()
                .filter(doc -> Path.of(doc.getPath()).equals(path))
                .findFirst()
                .orElse(DocumentDto.builder()
                        .path(path.toString())
                        .name(path.getFileName().toString())
                        .build());
    }


    /**
     * Download documents of a given path
     *
     * @param context
     * @param rootPath
     * @return - a map of InputStream if the path is a folder - an InputStream if
     * the file is a single file
     * @throws IOException
     */
    public DocumentContentDto downloadDocuments(NextcloudFileContext context, String rootPath, boolean stream) throws IOException {
        log.info("Downloading documents in path : {}", rootPath);
        List<DocumentDto> allDocsInPath = listDocuments(context, rootPath, 1);
        DocumentDto rootDocument = findDocumentByPath(allDocsInPath, rootPath);
        if (rootDocument.isDirectory()) {
            String documentName = rootDocument.getName();
            // Build a map for all files in the directory
            Set<DocumentDto> docsInFolder = findDocumentsInFolder(allDocsInPath, rootPath);
            List<DocumentDto> docList = new ArrayList<>(docsInFolder);
            if (docList.size() == 1 && !docList.get(0).isDirectory()) {
                DocumentDto document = docList.get(0);
                String docExtension = FilenameUtils.getExtension(document.getName());
                if (docExtension != null) {
                    documentName += "." + docExtension;
                }
                return documentToDocumentContent(context, document, documentName, stream);
            } else if (stream) {
                DocumentContentDto documentContentDto = new DocumentContentDto();
                documentContentDto.setDocumentName(documentName + ".zip");
                documentContentDto.setDocumentsToStream(docList);
                documentContentDto.setContentType(MediaType.OCTET_STREAM.toString());
                return documentContentDto;
            } else {
                throw new IllegalArgumentException("Multiple documents download should be done with content streaming");
            }
        } else {
            return documentToDocumentContent(context, rootDocument, rootDocument.getName(), stream);
        }
    }

    public void addDocumentToStream(DocumentContentDto documentContent, NextcloudFileContext context, OutputStream outputStream)
            throws IOException, URISyntaxException {
        if (documentContent.getSingleDocumentToStream() != null) {
            String uriFile = buildNextcloudUrlEncoded(context, documentContent.getSingleDocumentToStream().getPath());
            addContentToOutputStream(outputStream, uriFile, context);
        } else if (documentContent.getDocumentsToStream() != null) {
            addZipContentToOutputStream(outputStream, documentContent.getDocumentsToStream(), context);
        }
    }

    private void addZipContentToOutputStream(OutputStream outputStream, List<DocumentDto> docsInFolder, NextcloudFileContext context)
            throws IOException, URISyntaxException {
        try (ZipArchiveOutputStream zipOut = new ZipArchiveOutputStream(outputStream)) {
            for (DocumentDto doc : docsInFolder) {
                if (doc.isDirectory()) {
                    // Sub folders are excluded
                    continue;
                }
                String uriFile = buildNextcloudUrlEncoded(context, doc.getPath());
                ZipArchiveEntry zipEntry = new ZipArchiveEntry(doc.getName());
                zipOut.putArchiveEntry(zipEntry);
                addContentToOutputStream(zipOut, uriFile, context);
                zipOut.closeArchiveEntry();
            }
        }
    }

    private void addContentToOutputStream(OutputStream outputStream, String uriFile, NextcloudFileContext context) throws URISyntaxException, IOException {
        CommonUtils.streamContentFromUrl(uriFile, outputStream, proxyEnabled, proxyHost, proxyPort, context.getUser().getNextcloudToken());
    }

    private DocumentContentDto documentToDocumentContent(NextcloudFileContext context, DocumentDto document,
                                                         String documentName, boolean stream) throws IOException {
        DocumentContentDto documentContentDto = new DocumentContentDto();
        if (stream) {
            documentContentDto.setSingleDocumentToStream(document);
        } else {
            Sardine sardine = getSardine(context);
            String uriFile = buildNextcloudUrlEncoded(context, document.getPath());
            log.debug("Downloading file " + uriFile);
            InputStream docContent = sardine.get(uriFile);
            documentContentDto.setSingleFileContent(docContent);
        }
        documentContentDto.setContentType(document.getContentType());
        documentContentDto.setDocumentName(documentName);
        return documentContentDto;
    }

    public String getLastPartOfPath(String path) {
        return Path.of(path).getFileName().toString();
    }

    public void deleteFolderContent(String folderPath, NextcloudFileContext nextcloudContext) throws IOException {
        log.info("Deleting folder content for folder : {}", folderPath);
        boolean isExistDirectory = isExistPath(folderPath, nextcloudContext);
        if (isExistDirectory) {
            List<DocumentDto> filesToDelete = listDocuments(nextcloudContext, folderPath, 1).stream()
                    .filter(doc -> !pathEquals(folderPath, doc.getPath())).toList();
            for (DocumentDto file : filesToDelete) {
                deleteFile(PathFolderDto.builder().path(file.getPath()).build(), nextcloudContext);
            }
        }
    }

    public boolean pathEquals(String p1, String p2) {
        return Paths.get(p1).equals(Paths.get(p2));
    }

    public int getDepth(String documentPath) {
        return Path.of(documentPath).getNameCount();
    }

    public static Path replaceLastPart(Path path, String newLastPart) {
        if (path.getNameCount() == 0) {
            return path;
        }
        Path parent = path.getParent();
        if (parent == null) {
            return Paths.get(newLastPart);
        }
        return parent.resolve(newLastPart);
    }

    public List<DocumentDto> listAlbumsSouvenir(NextcloudFileContext nextcloudContext) throws IOException {
        String souvenirsPath = buildChildPath(nextcloudContext, SOUVENIRS_FOLDER);
        String allSouvenirsPath = createPath(souvenirsPath, ALL_SOUVENIRS_FOLDER).toString();
        List<DocumentDto> documents = listDocuments(nextcloudContext, souvenirsPath, 2)
                .stream().filter(d -> !pathEquals(souvenirsPath, d.getPath()))
                .collect(Collectors.toList());
        //Create folder all souvenirs if it does not exist
        if (findDocumentByPath(documents, allSouvenirsPath) == null) {
            createAlbumSouvenir(nextcloudContext, ALL_SOUVENIRS_FOLDER);
            documents = listDocuments(nextcloudContext, souvenirsPath, 2)
                    .stream().filter(d -> !pathEquals(souvenirsPath, d.getPath()))
                    .collect(Collectors.toList());
            documents.add(findDocumentByPath(documents, allSouvenirsPath));
        }
        List<DocumentDto> albums = documents.stream()
                .filter(DocumentDto::isDirectory)
                .filter(doc -> getDepth(doc.getPath()) == getDepth(souvenirsPath) + 1)
                .toList();
        for (DocumentDto album : albums) {
            //Keep only files
            List<DocumentDto> documentsInAlbum = findDocumentsInFolder(documents, album.getPath()).stream()
                    .filter(doc -> !doc.isDirectory())
                    .toList();
            if (!documentsInAlbum.isEmpty()) {
                album.setDocuments(Set.of(documentsInAlbum.get(0)));
            }
            album.setNbDocuments(documentsInAlbum.size());
        }
        return albums;
    }

    public byte[] filePreview(FilePreviewRequestDto file) {
        Optional<byte[]> filePreviewOptional = nextcloudUserClient.filePreview(file.getFileId(), file.getWidth(), file.getHeight());
        if (filePreviewOptional.isEmpty()) {
            throw new ResourceNotExistException("No preview available for fileId=" + file.getFileId());
        }
        return filePreviewOptional.get();
    }

    public List<SouvenirsByYearDto> listAllSouvenirs(NextcloudFileContext nextcloudContext)
            throws IOException {
        String souvenirsPath = buildChildPath(nextcloudContext, SOUVENIRS_FOLDER);
        List<DocumentDto> documents = listDocuments(nextcloudContext, souvenirsPath, 2).stream()
                .filter(doc -> !doc.isDirectory() && doc.getFirstNotNullDate() != null).toList();
        Map<Instant, Map<Instant, List<DocumentDto>>> documentsGroupedBy = documents.stream()
                .collect(Collectors.groupingBy(doc -> DateUtils.truncateToYear(doc.getFirstNotNullDate()),
                        Collectors.groupingBy(doc -> DateUtils.truncateToMonth(doc.getFirstNotNullDate()))));

        List<SouvenirsByYearDto> souvenirsByYearList = new ArrayList<>();
        documentsGroupedBy.entrySet().forEach(entryByYear -> {
            //Group by Year
            SouvenirsByYearDto souvenirsByYear = SouvenirsByYearDto.builder()
                    .year(DateUtils.toLocalDate(entryByYear.getKey()).getYear())
                    .souvenirsByMonth(new ArrayList<>())
                    .build();
            entryByYear.getValue().entrySet().forEach(entryByMonth -> {
                //Group by Month
                SouvenirsByMonthDto souvenirsByMonth = SouvenirsByMonthDto.builder()
                        .month(DateUtils.toLocalDate(entryByMonth.getKey()).getMonth().getValue())
                        .dateMonth(entryByMonth.getKey())
                        .souvenirs(entryByMonth.getValue())
                        .build();
                souvenirsByYear.getSouvenirsByMonth().add(souvenirsByMonth);
            });
            souvenirsByYear.getSouvenirsByMonth().sort(Comparator.comparing(SouvenirsByMonthDto::getDateMonth).reversed());
            souvenirsByYearList.add(souvenirsByYear);
        });
        souvenirsByYearList.sort(Comparator.comparing(SouvenirsByYearDto::getYear).reversed());
        return souvenirsByYearList;
    }

    public void createAlbumSouvenir(NextcloudFileContext context, String name) throws IOException {
        log.info("Creating album souvenir : {}", name);
        createSubFolders(FolderDto.builder()
                .path(SOUVENIRS_FOLDER)
                .name(name)
                .skipAlreadyExists(false)
                .build(), context);
    }

    public List<DocumentDto> listSouvenirsByAlbum(NextcloudFileContext nextcloudContext, String albumName) throws IOException {
        String souvenirsPath = buildChildPath(nextcloudContext, SOUVENIRS_FOLDER);
        String albumPath = createPath(souvenirsPath, albumName).toString();
        return listDocuments(nextcloudContext, albumPath, 10, 0, false, true, null)
                .stream()
                .filter(doc -> !doc.isDirectory())
                .toList();
    }

    public void moveSouvenirsToAlbum(NextcloudFileContext nextcloudContext, MoveSouvenirsDto moveSouvenirsDto) throws IOException {
        log.info("Moving souvenirs to album : {}", moveSouvenirsDto.getAlbumName());
        String souvenirsPath = buildChildPath(nextcloudContext, SOUVENIRS_FOLDER);
        String albumPath = createPath(souvenirsPath, moveSouvenirsDto.getAlbumName()).toString();
        for (String souvenirPath : moveSouvenirsDto.getSouvenirsPaths()) {
            moveFile(nextcloudContext, souvenirPath, albumPath);
        }
    }

    public InputStream getSouvenirContent(NextcloudFileContext context, String albumName, String souvenirName) throws IOException {
        Sardine sardine = getSardine(context);
        String souvenirsFolderPath = buildChildPath(context, SOUVENIRS_FOLDER);
        String souvenirPath = createPath(souvenirsFolderPath, albumName, souvenirName).toString();
        String fullPath = buildNextcloudUrlEncoded(context, souvenirPath);
        return sardine.get(fullPath);
    }

    public DocumentDto getSouvenirInfo(NextcloudFileContext context, String albumName, String souvenirName) throws IOException {
        String souvenirsFolderPath = buildChildPath(context, SOUVENIRS_FOLDER);
        String souvenirPath = createPath(souvenirsFolderPath, albumName, souvenirName).toString();
        List<DocumentDto> documents = listDocuments(context, souvenirPath, 0);
        if (documents.isEmpty()) {
            throw new ResourceNotExistException("Souvenir " + albumName + "/" + souvenirName);
        } else {
            return documents.get(0);
        }
    }

    @Transactional
    public void updateSouvenirInfo(NextcloudFileContext nextcloudContext, DocumentDto souvenir) {
        log.info("Updating souvenirs info for souvenir : {}", souvenir.getPath());
        NextcloudFile file = this.nextcloudFileRepository.findByFileId(souvenir.getFileId());
        if (file != null) {
            FileMetadata metadata = file.getMetadata();
            metadata.setDescription(souvenir.getSouvenirDescription());
            metadata.setName(souvenir.getSouvenirName());
            metadata.setOriginalDate(souvenir.getSouvenirDate().toString());
            metadata.setPlace(souvenir.getSouvenirPlace());
        }
    }

    public List<DocumentDto> listFavoriteSouvenirs(NextcloudFileContext nextcloudContext) throws IOException {
        String souvenirsPath = buildChildPath(nextcloudContext, SOUVENIRS_FOLDER);
        return listDocuments(nextcloudContext, souvenirsPath, 10, 8, false, true, null)
                .stream()
                .toList();
    }

    public List<String> listAllFiles() throws IOException {
        String url = buildRemoteFilesUrl() + "/" + getAdminUser();
        return getSardineAdmin().list(url, 10).stream()
                .filter(dav -> !dav.getContentType().contains(TYPE_DIRECTORY))
                .map(DavResource::getPath)
                .toList();
    }

    public boolean isFolderAlreadyExists(FolderDto folder, List<DocumentDto> documents) {
        return documents.stream().anyMatch(d -> {
            return Paths.get(d.getPath()).equals(Paths.get("/", folder.getPath(), folder.getName()));
        });
    }

    //METHODS TO GET INFORMATIONS
    private String getCustomFolderInfo(NextcloudFileContext context, NextcloudFolderInfoKeys keyToReturn) throws IOException {
        String currGroup = context.getChild().getNextcloudGroup();
        String folderUrl = nextcloudUrl + "/remote.php/dav/files/ase-admin/" + currGroup + "/";
        DavQuota davQuota;
        if(keyToReturn.equals(NextcloudFolderInfoKeys.QNAME_QUOTA_AVAILABLE)){
            davQuota = getSardineAdmin(context).getQuota(folderUrl);
            if(davQuota == null){
                log.error("No quota available for group {}", currGroup);
                throw new ResourceNotExistException("Le groupe " + currGroup + " n'a pas de quota disponible.");
            }
            return String.valueOf(davQuota.getQuotaAvailableBytes());
        }
        if(keyToReturn.equals(NextcloudFolderInfoKeys.QNAME_SIZE)){
            davQuota = getSardineAdmin(context).getQuota(folderUrl);
            if(davQuota == null){
                log.error("No size available for group {}", currGroup);
                throw new ResourceNotExistException("Le groupe " + currGroup + " n'a pas de taille disponible.");
            }
            return String.valueOf(davQuota.getQuotaUsedBytes());
        }
        throw new IllegalArgumentException("La clé " + keyToReturn.getKey() + " n'est pas supportée.");
    }

    public QuotaDto getQuotaInfos() throws IOException {
        return fetchQuotaInfos(EnumSizeUnits.MB);
    }

    public QuotaDto getQuotaInfos(NextcloudFileContext fileContext) throws IOException {
        return fetchQuotaInfos(EnumSizeUnits.MB, fileContext);
    }

    public QuotaDto getQuotaInfos(EnumSizeUnits unit) throws IOException {
        return fetchQuotaInfos(unit);
    }

    public QuotaDto getQuotaInfos(EnumSizeUnits unit, NextcloudFileContext fileContext) throws IOException {
        return fetchQuotaInfos(unit, fileContext);
    }

    private QuotaDto fetchQuotaInfos(EnumSizeUnits unit) throws IOException {
        ChildDto child = SecurityContext.getChild();
        log.info("Fetching quota information for child: {}", child.getChildId());
        NextcloudFileContext context = new NextcloudFileContext(child);
        QuotaDto quotaDto = new QuotaDto();

        String quotaAvailable = getCustomFolderInfo(context, NextcloudFolderInfoKeys.QNAME_QUOTA_AVAILABLE);
        double quotaAvailableBytes;
        try {
            quotaAvailableBytes = Double.parseDouble(quotaAvailable);
        } catch (NumberFormatException e) {
            log.error("Error while parsing quota available for folder {} : {}", context.getChild().getNextcloudGroup(), e.getMessage());
            throw new UnexpectedException("Error while parsing quota available for folder " + context.getChild().getNextcloudGroup());
        }

        String quotaSize = getCustomFolderInfo(context, NextcloudFolderInfoKeys.QNAME_SIZE);
        double quotaSizeBytes;
        try {
            quotaSizeBytes = Double.parseDouble(quotaSize);
        } catch (NumberFormatException e) {
            log.error("Error while parsing quota size for folder {} : {}", context.getChild().getNextcloudGroup(), e.getMessage());
            throw new UnexpectedException("Error while parsing quota size for folder " + context.getChild().getNextcloudGroup());
        }

        quotaDto.setQuota_used(this.roundSize(unit.convertFromBytes(quotaSizeBytes)));
        quotaDto.setQuota_limit(this.roundSize(unit.convertFromBytes(quotaSizeBytes + quotaAvailableBytes)));

        return quotaDto;
    }

    private QuotaDto fetchQuotaInfos(EnumSizeUnits unit, NextcloudFileContext fileContext) throws IOException {
        ChildDto child = fileContext.getChild();
        log.info("Fetching quota information for child: {}", child.getChildId());
        QuotaDto quotaDto = new QuotaDto();

        String quotaAvailable = getCustomFolderInfo(fileContext, NextcloudFolderInfoKeys.QNAME_QUOTA_AVAILABLE);
        double quotaAvailableBytes;
        try {
            quotaAvailableBytes = Double.parseDouble(quotaAvailable);
        } catch (NumberFormatException e) {
            log.error("Error while parsing quota available for folder {} : {}", fileContext.getChild().getNextcloudGroup(), e.getMessage());
            throw new UnexpectedException("Error while parsing quota available for folder " + fileContext.getChild().getNextcloudGroup());
        }

        String quotaSize = getCustomFolderInfo(fileContext, NextcloudFolderInfoKeys.QNAME_SIZE);
        double quotaSizeBytes;
        try {
            quotaSizeBytes = Double.parseDouble(quotaSize);
        } catch (NumberFormatException e) {
            log.error("Error while parsing quota size for folder {} : {}", fileContext.getChild().getNextcloudGroup(), e.getMessage());
            throw new UnexpectedException("Error while parsing quota size for folder " + fileContext.getChild().getNextcloudGroup());
        }

        quotaDto.setQuota_used(this.roundSize(unit.convertFromBytes(quotaSizeBytes)));
        quotaDto.setQuota_limit(this.roundSize(unit.convertFromBytes(quotaSizeBytes + quotaAvailableBytes)));

        return quotaDto;
    }

    private double roundSize (double bytes) {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.US);
        DecimalFormat df = new DecimalFormat("#.##", symbols);
        String roundedResults = df.format(bytes);
        return Double.parseDouble(roundedResults);
    }

    public NextcloudFileDto getNextcloudFileByFileId(String fileId) {
        NextcloudFile file = this.nextcloudFileRepository.findByFileId(fileId);
        if (file == null) {
            return null;
        }
        return file.dto();
    }
}
