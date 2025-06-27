// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.service;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.docaposte.ase.aop.Track;
import com.docaposte.ase.config.security.SecurityContext;
import com.docaposte.ase.config.security.SecurityUserDto;
import com.docaposte.ase.dto.UserCreationDto;
import com.docaposte.ase.dto.ChildUserProjection;
import com.docaposte.ase.dto.CreateUserDto;
import com.docaposte.ase.dto.PersonDto;
import com.docaposte.ase.dto.UserDto;
import com.docaposte.ase.dto.nextcloud.NextcloudTokenDto;
import com.docaposte.ase.entity.Child;
import com.docaposte.ase.entity.Professional;
import com.docaposte.ase.entity.ProfessionalStructure;
import com.docaposte.ase.entity.Structure;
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
import com.docaposte.ase.repository.ProfessionalStructureRepository;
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
    private final StructureService structureService;
    private final NotificationService notificationService;
    private final ProfessionalStructureRepository professionalStructureRepository;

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
    public void deleteUser(String keycloakId) {
        User userDB = userRepository.findByKeycloakId(keycloakId);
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
        keycloakClientService.deleteUserFromKeycloakId(keycloakId);
    }

    public static String buildNextcloudUserId(String keycloakId) {
        return String.format(NEXTCLOUD_USER_ID_PATTERN, keycloakId);
    }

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
            Optional<Structure> structureOpt = Optional.ofNullable(professionalStructureRepository.findByProfessionalId(professional.getId()))
                    .map(ProfessionalStructure::getStructureId)
                    .flatMap(structureService::findById);

            String structureType = structureOpt.map(Structure::getTypeStructure)
                    .map(Enum::toString)
                    .orElse(null);
            String structureName = structureOpt.map(Structure::getStructureName)
                    .orElse(null);
            Long structureId = structureOpt.map(Structure::getId)
                    .map(Long::valueOf)
                    .orElse(null);

            userDto.setActorType(professional.getActorType());
            userDto.setStructureType(structureType);
            userDto.setStructureName(structureName);
            userDto.setStructureId(structureId);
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
        if (CommonUtils.isMajor(child.getPerson().getDateOfBirth())
                && EnumProfile.valueOf(user.getProfile().getProfileCode()) == EnumProfile.YOUNG) {
            log.info("Need to change role of child because he is of legal age");
            keycloakClientService.leaveGroup(EnumProfile.YOUNG.name(), child);
            keycloakClientService.joinGroup(EnumProfile.YOUNG_ADULT.name(), child);
            user.setProfile(profileService.findByProfileCode(EnumProfile.YOUNG_ADULT.name()));
            userRepository.save(user);
        }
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
        log.info("Changing email address in Keycloak for user " + user.getIdUser());
        keycloakClientService.changeEmailAddress(user.getKeycloakId(), newEmail);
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
