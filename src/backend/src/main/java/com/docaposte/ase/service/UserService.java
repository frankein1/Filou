// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.service;

import java.time.Instant;
import java.util.List;
import java.util.Set;

import com.docaposte.ase.dto.*;
import com.docaposte.ase.entity.Profile;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.docaposte.ase.aop.Track;
import com.docaposte.ase.config.security.SecurityContext;
import com.docaposte.ase.config.security.SecurityUserDto;
import com.docaposte.ase.dto.nextcloud.NextcloudTokenDto;
import com.docaposte.ase.entity.Child;
import com.docaposte.ase.entity.Professional;
import com.docaposte.ase.entity.User;
import com.docaposte.ase.enums.ApiTypeError;
import com.docaposte.ase.enums.EnumProfile;
import com.docaposte.ase.enums.UserStatus;
import com.docaposte.ase.exception.ForbiddenException;
import com.docaposte.ase.exception.KeycloakException;
import com.docaposte.ase.exceptions.GenericException;
import com.docaposte.ase.nextcloud.NextcloudUserContext;
import com.docaposte.ase.repository.ChildRepository;
import com.docaposte.ase.repository.ProfessionalRepository;
import com.docaposte.ase.repository.UserRepository;
import com.docaposte.ase.service.nextcloud.NextcloudUserService;
import com.docaposte.ase.util.CommonUtils;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private static final String NEXTCLOUD_USER_ID_PATTERN = "keycloak-%s";

    private final UserRepository userRepository;
    private final KeycloakClientService keycloakClientService;
    private final NextcloudUserService nextcloudUserService;
    private final ChildRepository childRepository;
    private final ProfileService profileService;
    private final ProfessionalRepository professionalRepository;
    private final NotificationService notificationService;

    public User findByEmail(String mail) {
        return userRepository.findByPersonEmail(mail);
    }

    @Transactional
    public User createUser(CreateUserDto createUser, boolean createInNextcloud) throws KeycloakException {
        PersonDto personDto = createUser.getPerson().toDto();
        boolean skipUserAlreadyExists = createUser.isSkipAlreadyExists();

        UserCreationDto userAccount = UserCreationDto.builder()
                .email(personDto.getEmail())
                .firstName(personDto.getFirstName())
                .lastName(personDto.getLastName())
                .build();

        keycloakClientService.createUser(personDto, userAccount, skipUserAlreadyExists);
        User user = createUserInDatabase(userAccount.getKeycloakId(), createUser);
        if (createInNextcloud) {
            nextcloudUserService.createUser(user.getNextcloudId(), personDto, skipUserAlreadyExists);
        }
        notificationService.createNotificationUserCreation(user);
        return user;
    }

    /**
     * Creates the user in the database only, without creating an account in Keycloak or Nextcloud.
     * The Keycloak and Nextcloud accounts will be created later by the NextcloudUpdateScheduler.
     */
    @Transactional
    public User createUserDbOnly(CreateUserDto createUser) {
        return userRepository.save(User.builder()
                .creationDate(Instant.now())
                .keycloakId(null)
                .person(createUser.getPerson())
                .nextcloudId(null)
                .status(createUser.getStatus())
                .profile(createUser.getProfile())
                .cguValidationDate(null)
                .build());
    }

    /**
     * Creates the user in Keycloak (if not already created) and updates the keycloakId and nextcloudId in the database.
     */
    @Transactional
    public void createUserInKeycloak(Long idUser, PersonDto personDto) throws KeycloakException {
        User user = userRepository.findByIdUser(idUser);
        if (user == null) {
            throw new GenericException("User not found in database with id " + idUser);
        }
        if (user.getKeycloakId() != null) {
            log.info("User {} already has a Keycloak ID, skipping Keycloak creation", idUser);
            return;
        }
        boolean skipUserAlreadyExists = true;
        UserCreationDto userAccount = UserCreationDto.builder()
                .email(personDto.getEmail())
                .firstName(personDto.getFirstName())
                .lastName(personDto.getLastName())
                .build();
        keycloakClientService.createUser(personDto, userAccount, skipUserAlreadyExists);
        user.setKeycloakId(userAccount.getKeycloakId());
        user.setNextcloudId(buildNextcloudUserId(userAccount.getKeycloakId()));
        userRepository.save(user);
        notificationService.createNotificationUserCreation(user);
        log.info("User {} created in Keycloak with id {}", idUser, userAccount.getKeycloakId());
    }

    private User createUserInDatabase(String keycloakId, CreateUserDto createUser) {
        User user = userRepository.findByKeycloakId(keycloakId);
        if (user != null) {
            throw new GenericException("User already exists in database with Keycloak id " + keycloakId);
        }
        return userRepository.save(User.builder()
                .creationDate(Instant.now())
                .keycloakId(keycloakId)
                .person(createUser.getPerson())
                .nextcloudId(buildNextcloudUserId(keycloakId))
                .status(createUser.getStatus())
                .profile(createUser.getProfile())
                .cguValidationDate(null)
                .build());
    }

    @Transactional
    public void deleteUser(User user) {
        User userDB = userRepository.getReferenceById(user.getIdUser());
        if (userDB == null) {
            log.warn("User does not exist in Database, it can not be deleted");
        } else {
            log.info("Deleting user with id {}", userDB.getIdUser());
            userRepository.delete(userDB);
            log.warn("User deleted from Database {}", userDB.getKeycloakId());
            try {
                nextcloudUserService.deleteUser(userDB.getNextcloudId());
            } catch (Exception e) {
                log.error("Can not delete user {} from Nextcloud", userDB.getNextcloudId(), e);
            }
        }
        if (userDB.getKeycloakId() != null) {
            keycloakClientService.deleteUserFromUsername(userDB.getPerson().getEmail());
            log.warn("User does not exist in Keycloak, it can not be deleted");
            return;
        }
    }

    public static String buildNextcloudUserId(String keycloakId) {
        return String.format(NEXTCLOUD_USER_ID_PATTERN, keycloakId);
    }

    @Transactional
    public UserDto getUser(String keycloakId) {
        User user = userRepository.findByKeycloakId(keycloakId);
        if (user == null) {
            String message = "Unknown user with keycloakId : " + keycloakId;
            log.error(message);
            throw new UsernameNotFoundException(message);
        }
        UserDto userDto = user.toDto();

        //Department for permissions
        userDto.setPermissionDepartementId(user.getPerson().getDepartment().getPermissionDepartementId());

        // If professional
        Professional professional = professionalRepository.findByUser(user);
        if (professional != null) {
            userDto.setActorType(professional.getActorType());
        }

        //If child
        Child child = childRepository.findByUser(user);
        if (child != null) {
            changeRoleIfBecomeAdult(child, user);
            userDto.setChild(child.toChildDto());
            userDto.setChildId(child.getChildId());
        }

        return userDto;
    }

    private void changeRoleIfBecomeAdult(Child child, User user) {
        Profile profileItShouldBe = calculateChildProfile(child);
        if (EnumProfile.valueOf(profileItShouldBe.getProfileCode()) != EnumProfile.valueOf(user.getProfile().getProfileCode())) {
            log.info("Need to change role of child from {} to {}", user.getProfile().getProfileCode(), profileItShouldBe.getProfileCode());
            user.setProfile(profileItShouldBe);
            userRepository.save(user);
        }
    }

    public Profile calculateChildProfile(Child child) {
        EnumProfile profileType = null;
        if (CommonUtils.isAdult(child.getPerson().getDateOfBirth())) {
            profileType = EnumProfile.YOUNG_ADULT;
        } else if (CommonUtils.isTeenager(child.getPerson().getDateOfBirth())) {
            profileType = EnumProfile.YOUNG_TEENAGER;
        } else {
            profileType = EnumProfile.YOUNG;
        }
        return profileService.findByProfileCode(profileType.name());
    }

    @Track(code = "GET_NEXTCLOUD_TOKEN")
    public void fillNextcloudToken(UserDto userDto) {
        try {
            SecurityUserDto securityUser = SecurityContext.getSecurityUser();
            NextcloudTokenDto nextcloudToken = nextcloudUserService.getTokenFromKeycloakToken(
                    securityUser.getToken().getTokenValue(),
                    securityUser.getUserDto().getNextcloudId());
            if (nextcloudToken == null) {
                throw new GenericException("The nextcloud token could not be retrieved");
            }
            userDto.setNextcloudToken(nextcloudToken.getToken());
            userDto.setNextcloudTokenExpiresAt(nextcloudToken.getExpiresAt());
        } catch (Exception e) {
            log.error("Error getting Nextcloud Token", e);
            throw new ForbiddenException("Error getting Nextcloud Token", ApiTypeError.NEXTCLOUD);
        }
    }

    public User findByKeycloakId(String id) {
        return userRepository.findByKeycloakId(id);
    }

    public User findByIdUser(Long userId) {
        return userRepository.findByIdUser(userId);
    }

    public void initNextcloudUserEnvironnement(UserDto userDto) {
        if (BooleanUtils.isNotTrue(userDto.getInitNextcloudDone())) {
            NextcloudUserContext context = new NextcloudUserContext(userDto);
            nextcloudUserService.initUserEnvironnement(context);
            User user = userRepository.findByIdUser(userDto.getIdUser());
            user.setInitNextcloudDone(true);
            userRepository.save(user);
        }
    }

    @Transactional
    public void setUserToLock(Long idUser) {
        User user = userRepository.findByIdUser(idUser);
        user.setStatus(UserStatus.TO_LOCK);
        userRepository.save(user);
        log.info("User to lock  {}", user.getKeycloakId());
    }

    public List<ChildUserProjection> getUsersRelatedToChild(Long childId) {
        return userRepository.getUsersRelatedToChildrenList(Set.of(childId));
    }

    @Transactional
    public void updateLoginDate(UserDto userDto) {
        User user = findByIdUser(userDto.getIdUser());
        if (user.getDateFirstConnection() == null) {
            user.setDateFirstConnection(Instant.now());
        }
        user.setLastLoginDate(Instant.now());
        userRepository.save(user);
    }

    public void changeEmailAddress(User user, String newEmail) throws KeycloakException {
        if (user.getKeycloakId() == null) {
            log.info("User {} has no Keycloak ID yet, skipping Keycloak email update (will be synced at Keycloak creation)", user.getIdUser());
            return;
        }
        log.info("Changing email address in Keycloak for user " + user.getIdUser());
        keycloakClientService.changeEmailAddress(user.getKeycloakId(), newEmail);
    }

    /**
     * Compares the user's email stored in the database with the one registered in Keycloak.
     * If they differ, updates Keycloak to match the database value.
     * Does nothing if the user has no Keycloak account yet.
     */
    public void syncEmailWithKeycloakIfNeeded(Long idUser) throws KeycloakException {
        User user = userRepository.findByIdUser(idUser);
        if (user == null || user.getKeycloakId() == null) {
            return;
        }
        String dbEmail = user.getPerson() != null ? user.getPerson().getEmail() : null;
        if (StringUtils.isBlank(dbEmail)) {
            return;
        }
        String keycloakEmail = keycloakClientService.getUserEmail(user.getKeycloakId());
        if (!StringUtils.equalsIgnoreCase(dbEmail, keycloakEmail)) {
            log.info("Email mismatch for user {}: DB='{}', Keycloak='{}'. Updating Keycloak.", idUser, dbEmail, keycloakEmail);
            keycloakClientService.changeEmailAddress(user.getKeycloakId(), dbEmail);
        }
    }

    public void save(User user) {
        userRepository.save(user);
    }

    public void acceptCgu(){
        log.info("Accepting CGU for user {}", SecurityContext.getUser().getIdUser());

        UserDto currentUser = SecurityContext.getUser();
        User user = findByIdUser(currentUser.getIdUser());

        user.setCguValidationDate(Instant.now());
        userRepository.save(user);

    }

    public List<User> findAll() {
        return userRepository.findAll();
    }
}
