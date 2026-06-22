// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.service.csv.autonomy;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.docaposte.ase.csv.dto.ErrorLineCsvDto;
import com.docaposte.ase.csv.dto.ReportCsvDto;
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
import com.docaposte.ase.service.FormLinkService;
import com.docaposte.ase.service.FormService;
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
    }

    public ResponseEntity<ReportCsvDto> readAutonomyCsv(MultipartFile file, String codeDepartement) throws IOException, InterruptedException {
        long startTime = System.currentTimeMillis();

        ReportCsvDto reportCsvDtos = new ReportCsvDto();
        reportCsvDtos.setErrors(new ArrayList<>());

        Long lineNumber = 1L;

        log.info("Starting Autonomy CSV Import for department: {}", codeDepartement);

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(file.getInputStream()))) {
            String line;
            boolean isFirstLine = true;

            //VARIABLES DURING PROCESSING
            Department currentDepartment = null;
            HashMap<Integer, Answer> answersPreviouslySave = new HashMap<>();
            ArrayList<SubQuestionGeneration> subQuestionsToGenerate = new ArrayList<>();
            Long previousCurrentThematicId = null;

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

                try{
                    checkIfMandatoryFieldsArePresent(mandatoryValues);
                }
                catch (IllegalArgumentException e) {
                    log.error("Erreur à la ligne {} : {}", lineNumber, e.getMessage());
                    return ResponseEntity.badRequest()
                            .body(new ReportCsvDto(e.getMessage(), 0, 0, new ArrayList<>(), null));
                }

                //si le département n'est pas encore trouvé, on le cherche
                if (currentDepartment == null) {
                    currentDepartment = departmentRepository.findByCode(codeDepartement);
                    //normalement, la recherche ne devrait pas renvoyer null car les user sont déjà créé (import CSV déjà effectué)
                    if (currentDepartment == null) {
                        log.error("Le département avec l'ID {} n'existe pas", codeDepartement);
                        return ResponseEntity.badRequest()
                                .body(new ReportCsvDto("Le département avec le code " + codeDepartement + " n'existe pas", 0, 0, new ArrayList<>(), null));
                    }
                }

                if(previousCurrentThematicId == null) {previousCurrentThematicId = Long.parseLong(localThematicId);}

                //on traite les sous-questions avant de passer à la question suivante
                if (Long.parseLong(localThematicId) != previousCurrentThematicId) {
                    //on traite les sous-questions
                    // (traitement en dernier pour tout traiter dans tous les cas (si des fois la sous-questions n'existaient pas encore))
                    for(SubQuestionGeneration subQuestionInfos : subQuestionsToGenerate) {
                        try{
                            generateSubQuestion(subQuestionInfos, answersPreviouslySave);
                        }
                        catch (Exception e) {
                            reportCsvDtos.getErrors().add(
                                    new ErrorLineCsvDto(
                                            lineNumber,
                                            List.of("Erreur à la génération d'une sous-question : " + e.getMessage())
                                    )
                            );
                        }
                    }
                    answersPreviouslySave.clear();
                    subQuestionsToGenerate.clear();
                    previousCurrentThematicId = Long.parseLong(localThematicId);
                }

                ThematicSheet currThematicSheet = null;
                try{
                    currThematicSheet = saveOrEditThematicSheet(localThematicId, thematicTitle, currentDepartment);
                }catch (Exception e){
                    log.error("Erreur à la génération d'une fiche thématique : {}", e.getMessage());
                    reportCsvDtos.getErrors().add(new ErrorLineCsvDto(
                            lineNumber,
                            List.of(e.getMessage())
                    ));
                    //skip to next line
                    continue;
                }
                //on enregistre la question
                Question currentQuestion = null;

                try{
                    currentQuestion = saveOrEditQuestion(
                            currThematicSheet,
                            localIdQuestion,
                            questionText,
                            questionType,
                            subQuestionReference,
                            currentDepartment,
                            subQuestionsToGenerate);
                }
                catch (Exception e){
                    log.error("Erreur à la génération d'une question : {}", e.getMessage());
                    reportCsvDtos.getErrors().add(new ErrorLineCsvDto(
                            lineNumber,
                            List.of(e.getMessage())
                    ));
                    //skip to next line
                    continue;
                }

                if(!questionType.equals(QuestionType.TEXT.name())) {
                    Answer associatedAnswer = null;
                    try{
                        associatedAnswer = saveOrEditAnswer(currentQuestion, answerText, localIdAnswer, answerScore,
                                answerURL, answerURLCategory, answerUrlTitle, answerURLAge,
                                currentDepartment
                        );
                    }
                    catch (Exception e){
                        String errorMessage = "Erreur à la génération d'une réponse : " + e.getMessage();
                        log.error(errorMessage);
                        reportCsvDtos.getErrors().add(new ErrorLineCsvDto(
                                lineNumber,
                                List.of(errorMessage)
                        ));
                    }
                    if(associatedAnswer != null) {
                        answersPreviouslySave.put(Integer.valueOf(localIdAnswer), associatedAnswer);
                    }
                }
                lineNumber++;
            }
        } catch (IOException e) {
            String errorMessage = "Erreur lors de la lecture du fichier CSV : " + e.getMessage();
            log.error(errorMessage);
            reportCsvDtos.getErrors().add(
                    new ErrorLineCsvDto(
                            lineNumber,
                            List.of(errorMessage)
                    )
            );
            cleanCounts();
            return ResponseEntity.badRequest()
                    .body(new ReportCsvDto(
                            errorMessage,
                            Math.toIntExact(insertedCount),
                            Math.toIntExact(updatedCount),
                            reportCsvDtos.getErrors(),
                            null
                            )
                    );
        }

        long endTime = System.currentTimeMillis();
        long duration = endTime - startTime;
        log.info("Traitement du fichier CSV pour l'autonomie terminé en {} ms", duration);
        log.info("Nombre d'insertions en base : {}", insertedCount);
        log.info("Nombre de mises à jour en base : {}", updatedCount);

        reportCsvDtos.setNbElementsCreated(insertedCount);
        reportCsvDtos.setNbElementsUpdated(updatedCount);
        if(reportCsvDtos.getErrors().isEmpty()){
            reportCsvDtos.setMessage("Import CSV pour l'autonomie terminé avec succès");
        } else {
            reportCsvDtos.setMessage("Import CSV pour l'autonomie terminé avec des erreurs");
        }

        cleanCounts();
        return ResponseEntity.ok(reportCsvDtos);
    }

    @Transactional
    protected FormLink generateFormLink(Answer answerOBJ, String answerURL, String answerURLCategory, String title, String age,
                                        Department currentDepartment) {
        //on regarde si la réponse a déjà un lien vers un formulaire
        if (answerOBJ.getFormLinkId() != null && isEmptyURLParameters(answerURL, answerURLCategory, title)) {
            //Si oui -> on supprime le lien (on en veut plus)
            Long formLinkIdToDelete = answerOBJ.getFormLinkId();
            //on supprimes d'abord les relations avant de supprimer le lien
            answerOBJ.setFormLinkId(null);
            answerRepository.save(answerOBJ);
            //on supprime le lien
            formLinkRepository.deleteById(formLinkIdToDelete);
            return null;
        }

        boolean isCorrectURLParameters;
        try{
            isCorrectURLParameters = isCorrectURLParameters(answerURL, answerURLCategory, title);
        } catch (BadRequestException e) {
            throw new BadRequestArgumentsException(e.getMessage());
        }

        //on regarde si tous les champs sont complétés
        if (isCorrectURLParameters) {
            String urlAge = age;

            boolean isAgeCorrect = StringUtils.isNumeric(urlAge);

            if (!StringUtils.isEmpty(urlAge) && !isAgeCorrect) {
                String errorMessage = "Age " + urlAge + " is not a valid number ";
                throw new BadRequestException(errorMessage);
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
                    String errorMessage = "La catégorie renseignée pour le formulaire `" + answerURLCategory + " n'existe pas";
                    throw new BadRequestException(errorMessage);
                }

                if (formLink != null) {
                    FormLink formLinkUpdated = formLinkRepository.save(formLinkService.createFormLink(
                            answerURL, categoryToAdd, urlAge, title, currentDepartment, false));

                    incrementUpdateCount();
                    //on retourne le lien mis à jour
                    return formLinkUpdated;
                }
            }
            //on créé le form_link s'il n'existe pas
            else {
                FormLinkCategory categoryToAdd = this.formLinkCategoryRepository.findByFrCategory(answerURLCategory);
                if (categoryToAdd == null) {
                    String errorMessage = "La catégorie renseignée pour le formulaire `" + answerURLCategory + "` n'existe pas";
                    throw new BadRequestException(errorMessage);
                }

                FormLink formLinkUpdated = formLinkRepository.save(formLinkService.createFormLink(
                        answerURL, categoryToAdd, urlAge, title, currentDepartment, false));

                incrementInsertedCount();
                return formLinkUpdated;
            }
        }
        else if (isEmptyURLParameters(answerURL, answerURLCategory, title)) {
            //il n'y a aucune information dans aucune colonne, on ne fait rien
            return null;
        }
        return null;
    }


    private Answer saveOrEditAnswer(Question currentQuestion, String answerText, String localIdAnswer, String answerScore,
                                    String answerURL, String answerURLCategory, String answerUrlTitle, String answerURLAge,
                                    Department currentDepartment
    ) {
        boolean isNewAnswer = false;

        //si la question est de type TEXT, on ne génère pas de réponse
        if (currentQuestion.getQuestionType() == QuestionType.TEXT) {return null;}
        else {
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
                isNewAnswer = true;
            }
            //une réponse existe deja, on la modifie
            else if (matchedAnswers.size() == 1) {
                answer = matchedAnswers.getFirst();
            } else {
                String errorMessage = "Plusieurs réponses trouvées avec le même id local : " + localIdAnswer;
                throw new BadRequestArgumentsException(errorMessage);
            }
            //on regarde si la réponse a un lien vers un formulaire
            FormLink formLink = null;
            try {
                formLink = generateFormLink(answer, answerURL, answerURLCategory, answerUrlTitle, answerURLAge, currentDepartment);
            } catch (Exception e) {
                String errorMessage = "Erreur lors de la génération du lien pour la réponse " + localIdAnswer + " : " + e.getMessage();
                throw new BadRequestArgumentsException(errorMessage);
            }

            boolean isScoreCorrect = !StringUtils.isEmpty(answerScore) && StringUtils.isNumeric(answerScore);

            //on créé / mets à jour la question
            answer.setQuestion(currentQuestion);
            answer.setText(answerText);
            answer.setScore(isScoreCorrect ? Integer.parseInt(answerScore) : null);
            answer.setFormLinkId(formLink != null ? formLink.getId() : null);
            answer.setExternalId(Long.parseLong(localIdAnswer));
            //on ne mets pas à jour le questionGroupId ici, car il est mis à jour dans la méthode generateSubQuestion lors de l'appel à la question
            Answer answerUpdated = answerRepository.save(answer);
            if (isNewAnswer) {this.incrementInsertedCount();}
            else {this.incrementUpdateCount();}
            return answerUpdated;
        }
    }

    private Question saveOrEditQuestion(
            ThematicSheet currThematicSheet,
            String localIdQuestion, String questionText, String questionType, String subQuestionReference,
            Department currentDepartment, ArrayList<SubQuestionGeneration> subQuestionsToGenerate) {

        boolean isNewQuestion = false;

        //on regarde si la question existe déjà
        List<Question> questions = questionRepository.findAllByThematicSheetId(currThematicSheet.getId());
        List<Question> matchedQuestions = questions.stream()
                .filter(question -> question.getExternalId().equals(Long.parseLong(localIdQuestion)))
                .collect(Collectors.toList());

        Question question = null;

        //s'il n'y en a pas, on en créé une nouvelle
        if (matchedQuestions.isEmpty()) {
            question = new Question();
            isNewQuestion = true;
        }
        //une question existe deja, on la modifie
        else if (matchedQuestions.size() == 1) {
            question = matchedQuestions.getFirst();
        } else {
            String errorMessage = "Plusieurs questions trouvées avec le même id local : " + localIdQuestion;
            throw new RuntimeException(errorMessage);
        }

        //on ajoute / remplace par les valeurs reçues
        question.setQuestionName(questionText);
        question.setQuestionType(QuestionType.valueOf(questionType));
        question.setThematicSheet(currThematicSheet);
        question.setExternalId(Long.valueOf(localIdQuestion));
        //si la question que l'on doit enregistrer possède une sous-question
        if (!subQuestionReference.isEmpty()) {
            subQuestionsToGenerate.add(new SubQuestionGeneration(question, subQuestionReference, currentDepartment));
        }
        //on mets à jour en base la question
        Question questionUpdated = questionRepository.save(question);
        if (isNewQuestion) {
            incrementInsertedCount();
        } else {
            incrementUpdateCount();
        }
        return questionUpdated;
    }

    /**
     * Generate sub-question and link it to the answer that invokes it
     *
     * @param subQuestionInfos contains the information about the sub-question to generate
     * @param answersInThematic    is the list of answers already saved in the thematic sheet
     *                             (allow us to find the answer that invokes the sub-question in the same theamaticSheet)
     */
    private void generateSubQuestion(SubQuestionGeneration subQuestionInfos, HashMap<Integer, Answer> answersInThematic) {
        boolean isNewSubQuestion = false;

        Question question = subQuestionInfos.getQuestion();
        String subQuestionReference = subQuestionInfos.getSubQuestionReference();
        Department currentDepartment = subQuestionInfos.getCurrentDepartment();

        //on cherche la reponse qui invoque cette sous-question
        //on part du principe qu'elle a été créée avant dans le fichier CSV
        Answer answer = answersInThematic.get(Integer.valueOf(subQuestionReference));

        if (answer == null) {
            //c'est peut-être un nouvel ajout qui ne suit pas l'ordre, on doit chercher en base toutes les réponses en base qui ont cet externalId de question
            answer = getAnswerByExternalIdForSpecificDepartment(Long.parseLong(subQuestionReference), currentDepartment);
            if(answer == null){
                String error = "La question " + subQuestionReference + " n'existe pas / la question mere est de type TEXT, pas de sous-question possible";
                throw new RuntimeException(error);
            }
        }

        //on regarde en base si le groupe de sous-question existe déjà
        //on cherche la reponse qui invoque la sous-question (chercher par id externe ET par departement [il existe plusieurs fois le même id externe])
        Answer answerInBase = getAnswerByExternalIdForSpecificDepartment(Long.parseLong(subQuestionReference), currentDepartment);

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
            isNewSubQuestion = true;
            question.setQuestionsGroupId(questionGroup);
        }
        //on met à jour le groupe de sous-question pour la reponse qui invoque la question
        answer.setQuestionsGroupId(questionGroup);
        answerRepository.save(answer);
        questionRepository.save(question);
        if(!isNewSubQuestion){incrementUpdateCount();}
        else{incrementInsertedCount();}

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
                log.error("Tous les champs obligatoires doivent être remplis");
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
            ThematicSheet thematicSheet = matchedSheets.getFirst();
            thematicSheet.setTitle(thematicTitle);
            ThematicSheet thematicSheetUpdated = thematicSheetRepository.save(thematicSheet);
            incrementUpdateCount();
            return thematicSheetUpdated;
        } else {
            String errorMessage = "Plusieurs fiches thématiques trouvées avec le même id local : " + localThematicId;
            log.error(errorMessage);
            throw new RuntimeException(errorMessage);
        }
    }

    private Answer getAnswerByExternalIdForSpecificDepartment(Long externalId, Department currentDepartment) {
        //on fait la correlation entre le code de departement et l'id
        Long departmentId = currentDepartment.getId();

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
            String errorMessage =
                    "Plusieurs réponses trouvées avec le même ID externe " + externalId
                    + " et pour le même codeDepartement " + currentDepartment.getId();
            throw new RuntimeException(errorMessage);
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
            String errorMessage = "La catégorie de lien de formulaire `" + answerURLCategory + "` n'existe pas";
            throw new BadRequestException(errorMessage);
        }
        return toLook != null;
    }
}

