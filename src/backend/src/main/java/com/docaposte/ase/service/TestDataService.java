// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.service;

import java.util.ArrayList;
import java.util.List;

import com.docaposte.ase.entity.*;
import com.docaposte.ase.entity.forms.*;
import com.docaposte.ase.exceptions.groupFolders.BadRequestArgumentsException;
import com.docaposte.ase.repository.*;
import org.json.simple.parser.ParseException;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import com.docaposte.ase.dto.NextcloudUpdateStatus;
import com.docaposte.ase.dto.PathFolderDto;
import com.docaposte.ase.service.nextcloud.NextcloudUserService;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@ConditionalOnProperty(
        name = "app.test-api.enabled",
        havingValue = "true",
        matchIfMissing = false // false = ne pas créer le bean si la propriété est absente
    )
@Slf4j
public class TestDataService {


    private final PersonRepository personRepository;
    private final UserService userService;
    private final ChildRepository childRepository;
    private final ChildProfessionalRepository childProfessionalRepository;
    private final ChildFamilyRepository childFamilyRepository;
    private final PlacementRepository placementRepository;
    private final ChildStructureRepository childStructureRepository;
    private final HealthRepository healthRepository;
    private final HobbiesRepository hobbiesRepository;
    private final EducationRepository educationRepository;
    private final EventRepository eventRepository;
    private final LifeHabitsRepository lifeHabitsRepository;
    private final PortraitRepository portraitRepository;
    private final ProfessionalRepository professionalRepository;
    private final FormRepository formRepository;
    private final PermissionUserOverrideRepository permissionUserOverrideRepository;
    private final ThematicFormRepository thematicFormRepository;
    private final TrackingErrorRepository trackingErrorRepository;
    private final ContactsRepository contactsRepository;
    private final TrackingRequestRepository trackingRequestRepository;
    private final TrackingEventRepository trackingEventRepository;
    private final DepartmentService departmentService;
    private final FamilyRepository familyRepository;
    private final UserRepository userRepository;
    private final ProfessionalStructureRepository professionalStructureRepository;
    private final NextcloudUserService nextcloudUserService;
    private final NotificationRepository notificationRepository;
    private final AnswerFormRepository answerFormRepository;
    private final CommentaryRepository commentaryRepository;
    private final QuestionAnswersRepository questionAnswersRepository;
    private final ThematicSheetRepository thematicSheetRepository;
    private final QuestionRepository questionRepository;
    private final AnswerRepository answerRepository;
    private final QuestionsGroupRepository questionsGroupRepository;
    private final ProcedureRepository procedureRepository;
    private final StructureRepository structureRepository;

    @Transactional
    public void deleteByDepartment(String departmentCode) {
        log.info("Starting process deleting all data for department " + departmentCode);

        deleteProfessionalsByDepartment(departmentCode);

        deleteChildrenByDepartment(departmentCode);

        deleteFamiliesByDepartment(departmentCode);

        deletePersonsByDepartment(departmentCode);

        deleteStructuresByDepartment(departmentCode);

        log.info("Process deleting users by department is over");
    }

    private void deleteStructuresByDepartment(String departmentCode) {
        Department dep =  departmentService.findByCode(departmentCode);
        if (dep != null) {
            List<Structure> structures = structureRepository.findByDepartment(dep);
            structures.stream()
                    .filter(s -> s.getParentStructureId() != null)
                    .forEach(structureRepository::delete);
            structures.stream()
                    .forEach(structureRepository::delete);
        }
    }

    private void deletePersonsByDepartment(String departmentCode) {
        Department dep =  departmentService.findByCode(departmentCode);
        if (dep != null) {
            List<Person> persons = personRepository.findByDepartmentId(dep.getId());
            persons.stream().forEach(person -> {
                log.info("Deleting person " + person.getId() + " dep=" + person.getDepartment().getCode());
                personRepository.delete(person);
            });
        }
    }

    @Transactional
    public void deleteChildrenByDepartment(String departmentCode) {
        log.info("Starting process deleting children for department " + departmentCode);
        Department dep =  departmentService.findByCode(departmentCode);
        if (dep != null) {
            List<Child> children = childRepository.findByDepartmentId(dep.getId());
            children.forEach(this::deleteChild);
        }
    }

    private void deleteChild(Child child) {
        try {
            nextcloudUserService.deleteGroupFolder(PathFolderDto.builder().path(child.getNextcloudGroup()).build());
            nextcloudUserService.deleteGroupUser(child.getNextcloudGroup());
        } catch (Exception e) {
            log.error("Error deleting group folder for child {}", child.getChildId(), e);
        }
        log.info("Deleting child " + child.getExternalId() + " dep=" + child.getDepartment().getCode());
        procedureRepository.deleteByChild(child);
        trackingErrorRepository.deleteAllByIdChild(child.getChildId());
        trackingEventRepository.deleteAllByIdChild(child.getChildId());
        childFamilyRepository.deleteAllByChildId(child.getChildId());
        childProfessionalRepository.deleteAllByChildId(child.getChildId());
        childStructureRepository.deleteAllByChildId(child.getChildId());
        placementRepository.deleteAllByChildChildId(child.getChildId());
        healthRepository.deleteAllByChildChildId(child.getChildId());
        hobbiesRepository.deleteAllByChildChildId(child.getChildId());
        educationRepository.deleteAllByChildChildId(child.getChildId());
        eventRepository.deleteAllByChildChildId(child.getChildId());
        lifeHabitsRepository.deleteAllByChildId(child.getChildId());
        portraitRepository.deleteAllByChildChildId(child.getChildId());
        permissionUserOverrideRepository.deleteAllByChildChildId(child.getChildId());
        notificationRepository.deleteByChild(child);

        childRepository.delete(child);
        if (child.getUser() != null) {
            trackingEventRepository.deleteAllByIdUser(child.getUser().getIdUser());
            trackingErrorRepository.deleteAllByIdUser(child.getUser().getIdUser());
            trackingRequestRepository.deleteAllByUserId(child.getUser().getIdUser());
            notificationRepository.deleteByUserAuthor(child.getUser());
            userService.deleteUser(child.getUser());
        }
        contactsRepository.deleteAllByPersonId(child.getPerson().getId());
        personRepository.delete(child.getPerson());
    }

    @Transactional
    public void deleteFamiliesByDepartment(String departmentCode) {
        log.info("Starting process deleting families for department " + departmentCode);
        Department dep =  departmentService.findByCode(departmentCode);
        if (dep != null) {
            List<Family> families = familyRepository.findByDepartmentId(dep.getId());
            families.forEach(this::deleteFamily);
        }
    }

    private void deleteFamily(Family family) {
        String email = null;
        try {
            log.info("Deleting family " + family.getExternalId() + " dep=" + family.getDepartment().getCode());
            childFamilyRepository.deleteAllByFamilyId(family.getFamilyId());
            familyRepository.delete(family);
            if (family.getUser() != null) {
                email = family.getUser().getEmail();
                deleteUser(family.getUser());
            } else {
                User user = userRepository.getByPersonId(family.getPerson().getId());
                if (user != null) {
                    deleteUser(user);
                }
            }
            personRepository.delete(family.getPerson());
        } catch (Exception e) {
            log.error("Error deleting family with email " + email, e);
        }
    }

    @Transactional
    public void deleteProfessionalsByDepartment(String departmentCode) {
        log.info("Starting process deleting pro for department " + departmentCode);
        Department dep =  departmentService.findByCode(departmentCode);
        if (dep != null) {
            List<Professional> professionals = professionalRepository.findAllByDepartmentId(dep.getId());
            professionals.forEach(this::deleteProfessional);
        }
        log.info("End process deleting pro for department " + departmentCode);
    }

    private void deleteProfessional(Professional pro) {
        log.info("Deleting pro " + pro.getExternalId() + " dep=" + pro.getDepartment().getCode());
        List<Form> forms = formRepository.getByUser(pro.getUser());
        forms.forEach(form -> {
            deleteForm(form);
        });
        professionalStructureRepository.deleteAllByprofessionalId(pro.getId());
        childProfessionalRepository.deleteAllByProfessionalId(pro.getId());
        placementRepository.deleteAllByProfessional(pro);
        professionalRepository.delete(pro);
        permissionUserOverrideRepository.deleteAllByUser(pro.getUser());
        trackingEventRepository.deleteAllByIdUser(pro.getUser().getIdUser());
        trackingErrorRepository.deleteAllByIdUser(pro.getUser().getIdUser());
        trackingRequestRepository.deleteAllByUserId(pro.getUser().getIdUser());
        notificationRepository.deleteByUserAuthor(pro.getUser());
        userService.deleteUser(pro.getUser());
        personRepository.delete(pro.getPerson());
    }

    private void deleteForm(Form form) {
        List<AnswerForm> answerForms = answerFormRepository.getByFormId(form.getId());
        answerForms.forEach(answerForm -> {
            notificationRepository.deleteByAnswerFormId(answerForm.getId());
            commentaryRepository.deleteByAnswerForm(answerForm);
            questionAnswersRepository.deleteByAnswerForm(answerForm);
            answerFormRepository.delete(answerForm);
        });
        thematicFormRepository.deleteAllByFormId(form.getId());
        formRepository.delete(form);
    }

    private void deleteUser(User user) {
        permissionUserOverrideRepository.deleteAllByUser(user);
        trackingEventRepository.deleteAllByIdUser(user.getIdUser());
        trackingErrorRepository.deleteAllByIdUser(user.getIdUser());
        trackingRequestRepository.deleteAllByUserId(user.getIdUser());
        notificationRepository.deleteByUserAuthor(user);
        userService.deleteUser(user);
    }

    @Transactional
    public void deleteByEmail(String email) {
        Person person = personRepository.findByEmail(email);
        if (person == null) {
            throw new IllegalArgumentException("Unknown user : " + email);
        }
        Child child = childRepository.findByPerson(person);
        if (child != null) {
            deleteChild(child);
        }
        Professional pro = professionalRepository.findByPerson(person);
        if (pro != null) {
            deleteProfessional(pro);
        }
        Family family = familyRepository.findByPerson(person);
        if (family != null) {
            deleteFamily(family);
        }
        User user = userRepository.findByPersonEmail(email);
        if (user != null) {
            deleteUser(user);
        }
        personRepository.delete(person);
    }

    public void deleteNextcloudStaleUsers() throws ParseException {
        List<String> allDbUsersId = userService.findAll().stream().map(User::getNextcloudId).toList();
        nextcloudUserService.getAllUsers().forEach(nextcloudId -> {
            if (!allDbUsersId.contains(nextcloudId) && !nextcloudId.contains("ase-admin")) {
                nextcloudUserService.deleteUser(nextcloudId);
            }
        });
    }

    @Transactional
    public void deleteAutonomyForDepartment(String departmentCode) {
        Department department = departmentService.findByCode(departmentCode);
        if (department == null) {
            throw new BadRequestArgumentsException("Department with id " + departmentCode + " does not exist");
        }
        //delete all form related to this department
        //get all person from this department
        List<Person> persons = personRepository.findByDepartmentId(department.getId());
        persons.forEach(person -> {
            //get the user from the person
            User user = userRepository.findByPerson(person);
            if(user != null){
                //DELETE FIRST ALL RELATED DATA TO FORMS
                List<Form> forms = formRepository.getByUser(user);
                forms.forEach(form -> {
                    List<AnswerForm> answerForms = answerFormRepository.getByFormId(form.getId());
                    answerForms.forEach(answerForm -> {
                        notificationRepository.deleteAllByAnswerFormId(answerForm.getId());
                        commentaryRepository.deleteAllByAnswerForm(answerForm);
                        questionAnswersRepository.deleteAllByAnswerForm(answerForm);
                    });
                    answerFormRepository.deleteAllByFormId(form.getId());
                    thematicFormRepository.deleteAllByFormId(form.getId());
                });
                formRepository.deleteAllByUser(user);
            }
        });
        //DELETE REAL AUTONOMY DATAS
        List<ThematicSheet> thematicSheets = thematicSheetRepository.getByDepartmentId(department.getId());
        thematicSheets.forEach(thematicSheet -> {
            List<Question> questions = questionRepository.findAllByThematicSheetId(thematicSheet.getId());
            List<Long> qgIds = new ArrayList<>();
            questions.forEach(question -> {
                if(question.getQuestionsGroupId() != null){
                    qgIds.add(question.getQuestionsGroupId().getGroupId());
                    question.setQuestionsGroupId(null);
                    questionRepository.save(question);
                }
            });
            questions.forEach(answerRepository::deleteAllByQuestion);
            questionsGroupRepository.deleteAllById(qgIds);
            questionRepository.deleteAllByThematicSheet(thematicSheet);
        });
        thematicSheetRepository.deleteAllByDepartmentId(department.getId());
    }

    public NextcloudUpdateStatus getNextcloudUpdateStatus(String departmentCode) {
        long nbChildrenToUpdate = childRepository.findByNeedNextcloudUpdate(true)
                .stream()
                .filter(c -> c.getDepartment().getCode().equals(departmentCode))
                .count();
        long nbProToUpdate = professionalRepository.findByNeedNextcloudUpdate(true)
                .stream()
                .filter(c -> c.getDepartment().getCode().equals(departmentCode))
                .count();
        long nbFamilyToUpdate = familyRepository.findByNeedNextcloudUpdate(true)
                .stream()
                .filter(c -> c.getDepartment().getCode().equals(departmentCode))
                .count();
        return NextcloudUpdateStatus.builder()
                .nbUsersToUpdate(nbChildrenToUpdate + nbProToUpdate + nbFamilyToUpdate)
                .build();
    }
}
