// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.service.csv.autonomy;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.List;
import java.util.stream.Collectors;

import com.docaposte.ase.service.FormLinkService;
import com.docaposte.ase.service.FormService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.docaposte.ase.entity.Department;
import com.docaposte.ase.entity.forms.Answer;
import com.docaposte.ase.entity.forms.FormLink;
import com.docaposte.ase.entity.forms.FormLinkCategory;
import com.docaposte.ase.entity.forms.Question;
import com.docaposte.ase.entity.forms.QuestionType;
import com.docaposte.ase.entity.forms.QuestionsGroup;
import com.docaposte.ase.entity.forms.ThematicSheet;
import com.docaposte.ase.exception.CsvBadUrlException;
import com.docaposte.ase.exceptions.groupFolders.BadRequestArgumentsException;
import com.docaposte.ase.repository.AnswerRepository;
import com.docaposte.ase.repository.DepartmentRepository;
import com.docaposte.ase.repository.FormLinkCategoryRepository;
import com.docaposte.ase.repository.FormLinkRepository;
import com.docaposte.ase.repository.QuestionRepository;
import com.docaposte.ase.repository.QuestionsGroupRepository;
import com.docaposte.ase.repository.ThematicSheetRepository;
import com.docaposte.ase.util.CommonUtils;

import jakarta.transaction.Transactional;
import jakarta.ws.rs.BadRequestException;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class CsvAutonomyService {

    private final DepartmentRepository departmentRepository;
    private final ThematicSheetRepository thematicSheetRepository;
    private final QuestionRepository questionRepository;
    private final AnswerRepository answerRepository;
    private final FormLinkRepository formLinkRepository;
    private final FormLinkCategoryRepository formLinkCategoryRepository;
    private final QuestionsGroupRepository questionsGroupRepository;
    private final FormLinkService formLinkService;
    private final FormService formService;

    int insertedCount = 0;
    int updatedCount = 0;

    public CsvAutonomyService(
            DepartmentRepository departmentRepository,
            ThematicSheetRepository thematicSheetRepository,
            QuestionRepository questionRepository,
            AnswerRepository answerRepository,
            FormLinkRepository formLinkRepository,
            QuestionsGroupRepository questionsGroupRepository,
            FormLinkCategoryRepository formLinkCategoryRepository,
            FormLinkService formLinkService, FormService formService) {
        this.departmentRepository = departmentRepository;
        this.thematicSheetRepository = thematicSheetRepository;
        this.questionRepository = questionRepository;
        this.answerRepository = answerRepository;
        this.formLinkRepository = formLinkRepository;
        this.questionsGroupRepository = questionsGroupRepository;
        this.formLinkCategoryRepository = formLinkCategoryRepository;
        this.formLinkService = formLinkService;
        this.formService = formService;
    }

    public void readAutonomyCsv(MultipartFile file, String codeDepartement) throws IOException, InterruptedException {
        long startTime = System.currentTimeMillis();
        log.info("Starting Autonomy CSV Import for department: {}", codeDepartement);

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(file.getInputStream()))) {
            String line;
            boolean isFirstLine = true;

            //VARIABLES DURING PROCESSING
            Department currentDepartment = null;
            HashMap<Integer, Answer> answersPreviouslySave = new HashMap<>();

            int lineNumber = 1;

            //TRAITEMENT DU FICHIER CSV
            while ((line = reader.readLine()) != null) {
                // Ignorer l'entête
                if (isFirstLine) {
                    isFirstLine = false;
                    continue;
                }

                String[] values = line.split(";", -1);
                String localThematicId = values[0];
                String thematicTitle = values[1];
                String localIdQuestion = values[2];
                String questionText = values[3];
                String questionType = values[4];
                String localIdAnswer = values[5];
                String answerText = values[6];
                String subQuestionReference = values[7];
                String answerURL = values[8];
                String answerURLAge = values[9];
                String answerURLCategory = values[10];
                String answerUrlTitle = values[11];
                String answerScore = values[12];

                String[] mandatoryValues = {localThematicId, thematicTitle, localIdQuestion, questionText, questionType, localIdAnswer, answerText};

                checkIfMandatoryFieldsArePresent(mandatoryValues);

                //si le département n'est pas encore trouvé, on le cherche
                if (currentDepartment == null) {
                    currentDepartment = departmentRepository.findByCode(codeDepartement);
                    //normalement, la recherche ne devrait pas renvoyer null car les user sont déjà créé (import CSV déjà effectué)
                    if (currentDepartment == null) {
                        log.error("Le département avec l'ID {} n'existe pas", codeDepartement);
                        return;
                    }
                }

                ThematicSheet currThematicSheet = saveOrEditThematicSheet(localThematicId, thematicTitle, currentDepartment);
                //on enregistre la question
                Question currentQuestion = saveOrEditQuestion(
                        currThematicSheet,
                        localIdQuestion,
                        questionText,
                        questionType,
                        subQuestionReference,
                        answersPreviouslySave,
                        codeDepartement);

                //on enregistre la reponse associée à la question
                Answer associatedAnswer = saveOrEditAnswer(currentQuestion, answerText, localIdAnswer, answerScore,
                        answerURL, answerURLCategory, answerUrlTitle, answerURLAge,
                        lineNumber, codeDepartement
                );
                //on passe sur une nouvelle fiche, on vide la map (pour vider la memoire)
                if (Integer.parseInt(localIdQuestion) == 1) {
                    answersPreviouslySave.clear();
                }
                answersPreviouslySave.put(Integer.valueOf(localIdAnswer), associatedAnswer);
                lineNumber++;
            }
        } catch (IOException e) {
            log.error("Erreur lors de la lecture du fichier CSV", e);
            cleanCounts();
        }

        long endTime = System.currentTimeMillis();
        long duration = endTime - startTime;
        log.info("Traitement du fichier CSV pour l'autonomie terminé en {} ms", duration);
        log.info("Nombre d'insertions en base : {}", insertedCount);
        log.info("Nombre de mises à jour en base : {}", updatedCount);
        this.cleanCounts();
    }

    @Transactional
    protected FormLink generateFormLink(Answer answerOBJ, String answerURL, String answerURLCategory, String title, String age,
                                        String codeDepartement) {
        //on regarde si la réponse a déjà un lien vers un formulaire
        if (answerOBJ.getFormLinkId() != null && isEmptyURLParameters(answerURL, answerURLCategory, title)) {
            Long formLinkIdToDelete = answerOBJ.getFormLinkId();
            //on supprimes d'abord les relations avant de supprimer le lien
            answerOBJ.setFormLinkId(null);
            answerRepository.save(answerOBJ);
            //on supprime le lien
            formLinkRepository.deleteById(formLinkIdToDelete);
            return null;
        }

        //on regarde si tous les champs sont complétés
        if (isCorrectURLParameters(answerURL, answerURLCategory, title)) {

            String urlAge = age;

            boolean isAgeCorrect = StringUtils.isNumeric(urlAge);

            if (!StringUtils.isEmpty(urlAge) && !isAgeCorrect) {
                log.error("Age {} is not a valid number ", urlAge);
                throw new BadRequestException(String.format("Age %s is not a valid number ", urlAge));
            } else if (StringUtils.isEmpty(urlAge)) {
                urlAge = "0"; // Default age if not provided
            }

            //on regarde si l'URL est valide
            if (!CommonUtils.isValidURL(answerURL)) {
                throw new CsvBadUrlException("URL invalide : " + answerURL);
            }
            //on regarde si la réponse a un lien vers un formulaire
            if (answerOBJ.getFormLinkId() != null) {
                //on cherche le lien
                FormLink formLink = formLinkRepository.findById(answerOBJ.getFormLinkId()).orElse(null);
                //on edit le lien
                //si on est ici, c'est que tous les champs sont remplis correctement
                //on recupere la categorie en base
                //on traduit la categorie
                FormLinkCategory categoryToAdd = this.formLinkCategoryRepository.findByFrCategory(answerURLCategory);
                if (categoryToAdd == null) {
                    log.error("La catégorie renseignée pour le formulaire `{}` n'existe pas", answerURLCategory);
                    throw new BadRequestException("La catégorie renseignée pour le formulaire " + answerURLCategory + " n'existe pas");
                }
                Department departmentToAddFormLink = this.departmentRepository.findByCode(codeDepartement);
                if (departmentToAddFormLink == null) {
                    log.error("Le département avec le code {} n'existe pas", codeDepartement);
                    throw new BadRequestException("Le département avec le code " + codeDepartement + " n'existe pas");
                }
                if (formLink != null) {
                    FormLink formLinkUpdated = formLinkRepository.save(formLinkService.createFormLink(
                            answerURL, categoryToAdd, urlAge, title, departmentToAddFormLink, false));

                    incrementUpdateCount();
                    //on retourne le lien mis à jour
                    return formLinkUpdated;
                }
            }
            //on créé le form_link s'il n'existe pas
            else {
                FormLinkCategory categoryToAdd = this.formLinkCategoryRepository.findByFrCategory(answerURLCategory);
                if (categoryToAdd == null) {
                    log.error("La catégorie renseignée pour le formulaire `{}` n'existe pas", answerURLCategory);
                    throw new BadRequestException("La catégorie renseignée pour le formulaire " + answerURLCategory + " n'existe pas");
                }
                Department departmentToAddFormLink = this.departmentRepository.findByCode(codeDepartement);
                if (departmentToAddFormLink == null) {
                    log.error("Le département avec le code {} n'existe pas", codeDepartement);
                    throw new BadRequestException("Le département avec le code " + codeDepartement + " n'existe pas");
                }
                FormLink formLinkUpdated = formLinkRepository.save(formLinkService.createFormLink(
                        answerURL, categoryToAdd, urlAge, title, departmentToAddFormLink, false));

                incrementInsertedCount();
                return formLinkUpdated;
            }
        } else if (isEmptyURLParameters(answerURL, answerURLCategory, title)) {
            //il n'y a aucune information dans aucune colonne, on ne fait rien
            return null;
        }
        return null;
    }


    private Answer saveOrEditAnswer(Question currentQuestion, String answerText, String localIdAnswer, String answerScore,
                                    String answerURL, String answerURLCategory, String answerUrlTitle, String answerURLAge,
                                    int lineNumber, String codeDepartement
    ) {
        boolean isNewValue = false;

        //si la question est de type TEXT, on ne génère pas de réponse
        if (currentQuestion.getQuestionType() == QuestionType.TEXT) {
            return null;
        } else {
            //on regarde si la réponse existe déjà
            //on cherche par questionId
            List<Answer> answers = answerRepository.findAllByQuestionId(currentQuestion.getId());
            //On garde uniquement celle qui a le même ID externe
            List<Answer> matchedAnswers = answers.stream()
                    .filter(answer -> answer.getExternalId().equals(Long.parseLong(localIdAnswer)))
                    .collect(Collectors.toList());
            Answer answer = null;
            //s'il n'y en a pas, on en créé une nouvelle
            if (matchedAnswers.isEmpty()) {
                answer = new Answer();
                isNewValue = true;
            }
            //une réponse existe deja, on la modifie
            else if (matchedAnswers.size() == 1) {
                answer = matchedAnswers.getFirst();
            } else {
                log.error("Plusieurs réponses trouvées avec le même id local : {}", localIdAnswer);
                return null;
            }
            //on regarde si la réponse a un lien vers un formulaire
            FormLink formLink = null;
            try {
                formLink = generateFormLink(answer, answerURL, answerURLCategory, answerUrlTitle, answerURLAge, codeDepartement);
            } catch (Exception e) {
                log.error("Erreur lors du traitement de la ligne " + lineNumber + " : {}", e.getMessage());
                throw new BadRequestArgumentsException("Erreur lors du traitement de la ligne " + lineNumber + " : " + e.getMessage());
            }

            String score = answerScore;

            boolean isAgeCorrect = StringUtils.isNumeric(score);

            if (!StringUtils.isEmpty(score) && !isAgeCorrect) {
                log.error("Age {} is not a valid number ", score);
                throw new BadRequestException(String.format("Score %s is not a valid number ", score));
            }

            //on créé / mets à jour la question
            answer.setQuestion(currentQuestion);
            answer.setText(answerText);
            answer.setScore(answerScore.isEmpty() ? null : Integer.parseInt(answerScore));
            answer.setFormLinkId(formLink != null ? formLink.getId() : null);
            answer.setExternalId(Long.parseLong(localIdAnswer));
            //on ne mets pas à jour le questionGroupId ici, car il est mis à jour dans la méthode generateSubQuestion lors de l'appel à la question
            Answer answerUpdated = answerRepository.save(answer);
            if (isNewValue) {
                this.incrementInsertedCount();
            } else {
                this.incrementUpdateCount();
            }
            return answerUpdated;
        }
    }

    private Question saveOrEditQuestion(
            ThematicSheet currThematicSheet,
            String localIdQuestion, String questionText, String questionType, String subQuestionReference,
            HashMap<Integer, Answer> answersInThematic,
            String codeDepartement) {

        boolean isNewValue = false;

        //on regarde si la question existe déjà
        List<Question> questions = questionRepository.findAllByThematicSheetId(currThematicSheet.getId());
        List<Question> matchedQuestions = questions.stream()
                .filter(question -> question.getExternalId().equals(Long.parseLong(localIdQuestion)))
                .collect(Collectors.toList());

        Question question = null;

        //s'il n'y en a pas, on en créé une nouvelle
        if (matchedQuestions.isEmpty()) {
            question = new Question();
            isNewValue = true;
        }
        //une question existe deja, on la modifie
        else if (matchedQuestions.size() == 1) {
            question = matchedQuestions.getFirst();
        } else {
            log.error("Plusieurs questions trouvées avec le même id local : {}", localIdQuestion);
            return null;
        }

        //on ajoute / remplace par les valeurs reçues
        question.setQuestionName(questionText);
        question.setQuestionType(QuestionType.valueOf(questionType));
        question.setThematicSheet(currThematicSheet);
        question.setExternalId(Long.valueOf(localIdQuestion));
        //si la question que l'on doit enregistrer possède une sous-question
        if (!subQuestionReference.isEmpty()) {
            generateSubQuestion(question, subQuestionReference, answersInThematic, codeDepartement);
        }
        //on mets à jour en base la question
        Question questionUpdated = questionRepository.save(question);
        if (isNewValue) {
            incrementInsertedCount();
        } else {
            incrementUpdateCount();
        }
        return questionUpdated;
    }

    /**
     * Generate sub-question and link it to the answer that invokes it
     *
     * @param question             is the sub-question to save / update
     * @param subQuestionReference is the reference of the answer that invokes it
     * @param answersInThematic    is the list of answers already saved in the thematic sheet
     *                             (allow us to find the answer that invokes the sub-question in the same theamaticSheet)
     */
    private void generateSubQuestion(Question question, String subQuestionReference, HashMap<Integer, Answer> answersInThematic, String codeDepartement) {

        //on cherche la reponse qui invoque cette sous-question
        Answer answer = answersInThematic.get(Integer.valueOf(subQuestionReference));

        if (answer == null) {
            log.error("La question {} n'existe pas dans la feuille thématique {}", subQuestionReference, question.getThematicSheet().getTitle());
            return;
        }

        //on regarde en base si le groupe de sous-question existe déjà
        //on cherche la reponse qui invoque la sous-question (chercher par id externe ET par departement [il existe plusieurs fois le même id externe])
        Answer answerInBase = getAnswerByExternalIdForSpecificDepartment(Long.parseLong(subQuestionReference), codeDepartement);
        QuestionsGroup questionGroup = null;
        if (answerInBase != null && answerInBase.getQuestionsGroupId() != null) {
            questionGroup = questionsGroupRepository.findById(answerInBase.getQuestionsGroupId().getGroupId()).orElse(null);
        }

        //le groupe existe, on l'attribue a la question
        if (questionGroup != null) {
            //on met à jour le groupe de sous-question
            question.setQuestionsGroupId(questionGroup);
        }
        //le groupe n'existe pas, on en créé un nouveau
        else {
            questionGroup = questionsGroupRepository.save(new QuestionsGroup());
            incrementInsertedCount();
        }
        //on met à jour le groupe de sous-question pour la reponse qui invoque la question
        answer.setQuestionsGroupId(questionGroup);
        answerRepository.save(answer);
        incrementUpdateCount();
        //on mets a jour la question avec le groupe de sous-question
        question.setQuestionsGroupId(questionGroup);
    }

    private void checkIfMandatoryFieldsArePresent(String[] values) {

        String localThematicId = values[0];
        String thematicTitle = values[1];
        String localIdQuestion = values[2];
        String questionText = values[3];
        String questionType = values[4];
        String localIdAnswer = values[5];
        String answerText = values[6];

        //Question de type TEXT -> pas de reponse a générer
        if (QuestionType.valueOf(questionType) == QuestionType.TEXT) {
            if (localThematicId.isEmpty() || thematicTitle.isEmpty() ||
                    localIdQuestion.isEmpty() || questionText.isEmpty() || questionType.isEmpty()) {
                log.error("Tous les champs obligatoires doivent être remplis");
                throw new IllegalArgumentException("Tous les champs obligatoires doivent être remplis");
            }
        }
        //Question d'autres types -> réponses a générer obligatoirement
        else {
            if (thematicTitle.isEmpty() || localThematicId.isEmpty() ||
                    localIdQuestion.isEmpty() || questionText.isEmpty() || questionType.isEmpty() ||
                    answerText.isEmpty() || localIdAnswer.isEmpty()) {
                log.error("❌ Tous les champs obligatoires doivent être remplis");
                throw new IllegalArgumentException("Tous les champs obligatoires doivent être remplis");
            }
        }


    }

    /**
     * Create Thematic Sheet if not exist, otherwise return the existing one
     *
     * @param thematicTitle the title of the thematic sheet
     * @param department    the department to which the thematic sheet belongs
     * @return ThematicSheet object
     */
    private ThematicSheet saveOrEditThematicSheet(String localThematicId, String thematicTitle, Department department) {
        //on regarde parmis les fiches thematiques de ce département
        List<ThematicSheet> thematicSheets = thematicSheetRepository.findAllByDepartmentId(department.getId());
        //on garde uniquement celles qui ont le même titre
        List<ThematicSheet> matchedSheets = thematicSheets.stream()
                .filter(thematicSheet -> thematicSheet.getExternalId().equals(Long.parseLong(localThematicId)))
                .collect(Collectors.toList());


        //s'il n'y en a pas, on l'ajoute
        if (matchedSheets.isEmpty()) {
            ThematicSheet thematicSheet = new ThematicSheet();
            thematicSheet.setTitle(thematicTitle);
            thematicSheet.setDepartmentId(department.getId());
            thematicSheet.setExternalId(Long.valueOf(localThematicId));
            ThematicSheet thematicSheetCreated = thematicSheetRepository.save(thematicSheet);
            incrementInsertedCount();
            return thematicSheetCreated;
        } else if (matchedSheets.size() == 1) {
            //une fiche existe deja, on la modifie
            ThematicSheet thematicSheet = matchedSheets.get(0);
            thematicSheet.setTitle(thematicTitle);
            ThematicSheet thematicSheetUpdated = thematicSheetRepository.save(thematicSheet);
            incrementUpdateCount();
            return thematicSheetUpdated;
        } else {
            log.error("Plusieurs fiches thématiques trouvées avec le même id local : {}", localThematicId);
            return null;
        }
    }

    private Answer getAnswerByExternalIdForSpecificDepartment(Long externalId, String codeDepartement) {
        //on fait la correlation entre le code de departement et l'id
        Long departmentId = departmentRepository.findByCode(codeDepartement).getId();

        //on cherche toutes les réponses qui ont le même id externe
        List<Answer> answers = answerRepository.findAllByExternalId(externalId);

        //pour chaques, on vérifie si le departement est celui que l'on cherche
        answers = answers.stream().filter(answer -> answer.getQuestion().getThematicSheet().getDepartmentId().equals(departmentId)).toList();
        if (answers.isEmpty()) {
            return null;
        }
        //il en reste obligatoirement une
        else if (answers.size() == 1) {
            return answers.getFirst();
        } else {
            log.error("Plusieurs réponses trouvées avec le même ID externe {} et pour le même codeDepartement {}", externalId, codeDepartement);
            return null;
        }
    }

    private void incrementInsertedCount() {
        insertedCount++;
    }

    private void incrementUpdateCount() {
        updatedCount++;
    }

    private void cleanCounts() {
        insertedCount = 0;
        updatedCount = 0;
    }

    private boolean isEmptyURLParameters(String answerURL, String answerURLCategory, String answerUrlTitle) {

        return StringUtils.isAllEmpty(answerURL, answerURLCategory, answerUrlTitle);
    }

    private boolean isCorrectURLParameters(String answerURL, String answerURLCategory, String answerUrlTitle) {
        return StringUtils.isNoneBlank(answerURL, answerURLCategory, answerUrlTitle) &&
                isGoodFormLinkCategory(answerURLCategory);
    }

    private boolean isGoodFormLinkCategory(String answerURLCategory) {
        FormLinkCategory toLook = this.formLinkCategoryRepository.findByFrCategory(answerURLCategory);
        if (toLook == null) {
            log.error("La catégorie de lien de formulaire `{}` n'existe pas", answerURLCategory);
            throw new BadRequestException("La catégorie de lien de formulaire " + answerURLCategory + " n'existe pas");
        }
        return toLook != null;
    }
}

