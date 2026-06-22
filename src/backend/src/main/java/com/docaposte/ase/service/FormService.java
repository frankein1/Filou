// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.service;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

import com.docaposte.ase.dto.PersonDto;
import com.docaposte.ase.dto.forms.*;
import com.docaposte.ase.entity.Child;
import com.docaposte.ase.entity.Professional;
import com.docaposte.ase.entity.forms.*;
import com.docaposte.ase.repository.*;
import org.springframework.stereotype.Service;

import com.docaposte.ase.config.security.SecurityContext;
import com.docaposte.ase.dto.UserDto;
import com.docaposte.ase.enums.AnswerFormStatus;
import com.docaposte.ase.exceptions.forms.NoFormFound;
import com.docaposte.ase.service.mappers.AnswerFormMapper;
import com.docaposte.ase.service.mappers.FormMapper;

import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@AllArgsConstructor
@Slf4j
public class FormService {

    private final ThematicSheetService thematicSheetService;
    private final AnswerRepository answerRepository;
    private final QuestionRepository questionRepository;
    private final ThematicFormRepository thematicFormRepository;
    private final ChildRepository childRepository;
    private final ProfessionalService professionalService;
    private FormRepository formRepository;
    private final AnswerFormRepository answerFormRepository;
    private final QuestionAnswersRepository questionAnswersRepository;
    private final PermissionService permissionService;

    public List<AnswerFormDto> getAllFormToAnswer(){
        UserDto user = SecurityContext.getUser();
        if(user.getChildId() != null){
            log.info("ID user = {}", user.getIdUser());
            List<AnswerForm> formsToAnswer = answerFormRepository.getAnswerFormByChildId(user.getChildId());
            List<AnswerFormDto> formsDtoToAnswer = new ArrayList<>();
            for(AnswerForm af : formsToAnswer){
                Form associatedForm = formRepository.getReferenceById(af.getFormId());
                Professional pro = professionalService.findById(af.getProId());

                formsDtoToAnswer.add(AnswerFormMapper.toDtoWithoutQA(af, associatedForm.getTitle(), pro.getEmail()));
            }
            return formsDtoToAnswer;
        }
        return null;
    }

    public FormDto getFormById(Long formId) {
        Form formToFind = formRepository.findById(formId).orElse(null);
        if (formToFind == null) {return null;}
        List<ThematicSheetDto> thematicSheetDtoList = thematicSheetService.getThematicSheetsDtoByFormId(formToFind);
        return FormMapper.toDto(formToFind, thematicSheetDtoList);
    }

    @Transactional
    public Form saveForm(FormDto formDto) {
        log.info("Saving new form: {}", formDto.getTitle());
        Form form = FormMapper.toEntity(formDto);
        formRepository.save(form);
        // Save thematic sheets before saving form to get their ids
        formDto.getThematicSheets().forEach(thematicSheetService::saveThematicSheet);
        return form;
    }

    @Transactional
    public boolean updateAnswerForm(AnswerFormDto answerFormReiceved, UserDto userDto) throws Exception {
        log.info("Updating answerform with id: {}", answerFormReiceved.getId());
        AnswerForm answerFormInBase = answerFormRepository.findById(answerFormReiceved.getId()).orElse(null);
        //no AnswerForm found (impossible, it is created when the invitation is sent)
        if (answerFormInBase == null) {
            throw new NoFormFound("No form founded with id: " + answerFormReiceved.getId());
        }
        else{
            //we clean all previous answers
            permissionService.checkUserHasRightsOnChild(userDto.getIdUser(), answerFormInBase.getChildId());
            cleanAnswerFormAnswers(answerFormInBase, answerFormReiceved);
            //we save the new answers
            return saveAnswer(answerFormReiceved);
        }
    }

    public Boolean cleanAnswerFormAnswers(AnswerForm answerForm, AnswerFormDto answerFormDtoReceive) throws Exception {
        //delete all answers
        List<QuestionAnswers> questionAnswers = questionAnswersRepository.findByAnswerFormId(answerForm.getId());
        List<Answer> answersToDelete = new ArrayList<>();

        //get get the answers to delete
        for (QuestionAnswers qa : questionAnswers){
            if(qa.getQuestion().getQuestionType().equals(QuestionType.TEXT)){
                QuestionAnswersDto qaDto = getQADtoFromQA(answerFormDtoReceive, qa);
                if(qaDto != null){
                    qaDto.setAnswersId(null);
                    answersToDelete.add(qa.getAnswer());
                }
                else {
                    throw new Exception("QuestionAnswersDto not found in the received DTO");
                }
            }
        }

        //First of all, we delete all the QA (to remove answer reference)
        questionAnswersRepository.deleteAll(questionAnswers);
        //after it, we remove all answers (there is no more references on it)
        answerRepository.deleteAll(answersToDelete);
        return true;
    }

    private QuestionAnswersDto getQADtoFromQA(AnswerFormDto answerFormDtoReceive, QuestionAnswers qa) {
        for(QuestionAnswersDto currQADto : answerFormDtoReceive.getAnswers()){
            if(currQADto.getQuestionId().equals(qa.getQuestion().getId())){
                return currQADto;
            }
        }
        return null;
    }


    public Boolean saveAnswer(AnswerFormDto answerFormDtoReceive) {
        Long answerformId = answerFormDtoReceive.getId();

        for(QuestionAnswersDto currQADto : answerFormDtoReceive.getAnswers()){
            log.info("Saving answer for question: {}", currQADto.getQuestionId());

            // If free text (the answer does not exist in the database (if it as been created before, the cleaningMethod set the answerid to null))
            if(currQADto.getAnswersId() == null){
                //if the answer is empty, we do not save it
                if(currQADto.getAnswerText() == null || currQADto.getAnswerText().isEmpty()){
                    continue;
                }
                else{
                    Answer answer = new Answer();
                    answer.setText(currQADto.getAnswerText());
                    answer.setQuestion(questionRepository.getReferenceById(currQADto.getQuestionId()));
                    answer.setScore(null); // a free text asn't any score
                    answer.setExternalId(null);//a free text has no external id

                    // save the answer and set the id in the dto
                    Long answerIdAfterSave = answerRepository.save(answer).getId();
                    currQADto.setAnswersId(new Long[]{answerIdAfterSave});
                    currQADto.setAnswerText(null);
                }
            }
            // Add the answers to the QA entity
            for(Long answerId : currQADto.getAnswersId()){
                // Create the QA entity without response
                QuestionAnswers qaToSaveInBase = new QuestionAnswers();
                AnswerForm afAssociated = answerFormRepository.getReferenceById(answerformId);
                qaToSaveInBase.setAnswerForm(afAssociated);
                Question questionAssociated = questionRepository.getReferenceById(currQADto.getQuestionId());
                qaToSaveInBase.setQuestion(questionAssociated);

                //Associate the answer to the QA entity
                Answer answerAssociated = answerRepository.getReferenceById(answerId);
                qaToSaveInBase.setAnswer(answerAssociated);
                questionAnswersRepository.save(qaToSaveInBase); // Mise à jour avec les réponses
            }
        }
        return true;
    }

    public Boolean updateFormStatus(Long answerFormId) throws Exception {
        log.info("Updating status for answerForm: {}",answerFormId);
        AnswerForm afAssociated = answerFormRepository.findById(answerFormId).orElse(null);
        if (afAssociated == null) {
            throw new NoFormFound("No form founded with id: " + answerFormId);
        }
        Form formAssociated = formRepository.getReferenceById(afAssociated.getFormId());


        //update the answerForm status
        if(answerFormIsTotallyAnswer(afAssociated, formAssociated)){
            afAssociated.setStatus(AnswerFormStatus.FINISHED);
            afAssociated.setEndedDate(Instant.now());
            answerFormRepository.save(afAssociated);
            return true;
        } else {
            throw new Exception("The form is not totally answered");
        }
    }

    /**
     * It compute the max possible score for the answerForm
     * @param afAssociated is the answerForm to check
     * @return answerForm updated with maxScore
     */
    private int computeMaxScoreForAnswerForm(AnswerForm afAssociated) {
        AtomicInteger maxScoreForForm = new AtomicInteger();

        List<QuestionAnswers> qaAssociated = questionAnswersRepository.findByAnswerFormId(afAssociated.getId());
        List<Long> questionComputed = new ArrayList<>();

        qaAssociated.forEach(questionAssociated -> {
            if(!questionComputed.contains(questionAssociated.getQuestion().getId())){
                //if it's uniq question -> find the max score possible
                if(questionAssociated.getQuestion().getQuestionType().equals(QuestionType.SINGLE_CHOICE)){
                    List<Answer> answers = answerRepository.findAllByQuestionId(questionAssociated.getQuestion().getId());

                    // Trouver le score max pour cette question
                    answers.stream()
                            .map(Answer::getScore)
                            .filter(Objects::nonNull)
                            .max(Integer::compareTo)
                            .ifPresent(maxScoreForForm::addAndGet);
                }
                //if it's multiple question -> sum all scores
                else if(questionAssociated.getQuestion().getQuestionType().equals(QuestionType.MULTIPLE_CHOICE)){
                    List<Answer> answers = answerRepository.findAllByQuestionId(questionAssociated.getQuestion().getId());

                    answers.stream()
                            .map(Answer::getScore)
                            .filter(Objects::nonNull)
                            .forEach(maxScoreForForm::addAndGet);
                }
                questionComputed.add(questionAssociated.getQuestion().getId());
            }
        });
        return maxScoreForForm.get();
    }


    private boolean answerFormIsTotallyAnswer(AnswerForm af, Form form) {
        //on recupere le nombre de question minimum a repondre pour que le formulaire soit valider
        int nbQuestionsWithoutSubQuestions = getAllQuestionWithoutSubQuestionFromFormId(form.getId()).size();
        int nbSubQuestionsToBeAnswered = 0;

        //on cherche les reponses répondues par le participant
        List<QuestionAnswers> questionAnswers = questionAnswersRepository.findByAnswerFormId(af.getId());
        //on fait un distinct, les QA peuvent comporter plusieurs réponses pour une même question
        List<Question> questionsAnswered = new ArrayList<>();
        questionAnswers.stream()
                .map(QuestionAnswers::getQuestion)
                .distinct()
                .forEach(questionsAnswered::add);

        //on regarde pour chaques reponse données, si elle redirige vers une sous-question
        List<Answer> answeredQuestionsWithSubQuestion = new ArrayList<>();
        for(QuestionAnswers qa : questionAnswers){
            if(
                    qa.getQuestion().getQuestionType().equals(QuestionType.SINGLE_CHOICE) ||
                    qa.getQuestion().getQuestionType().equals(QuestionType.MULTIPLE_CHOICE)){
                List<Answer> answers = answerRepository.findAllByIdIn((Arrays.asList(qa.getAnswer().getId())));
                for(Answer answer : answers){
                    if(answer.getQuestionsGroupId() != null){
                        //on ajoute la question a la liste
                        answeredQuestionsWithSubQuestion.add(answer);
                    }
                }
            }
        }

        //on cherche le nombre de sous-questions à répondre (un sous-groupe de reponse peut avoir plusieurs sous-questions)
        for(Answer answer : answeredQuestionsWithSubQuestion){
            nbSubQuestionsToBeAnswered += questionRepository.findAllByQuestionsGroupId(answer.getQuestionsGroupId()).size();
        }

        return questionsAnswered.size() == nbQuestionsWithoutSubQuestions + nbSubQuestionsToBeAnswered;
    }

    private List<Question> getAllQuestionWithoutSubQuestionFromFormId(Long formId) {
        List<ThematicForm> thematicWithForm = thematicFormRepository.findByFormId(formId);
        List<Question> questions = new ArrayList<>();
        for (ThematicForm tf : thematicWithForm){
            List<Question> questionToCheck = questionRepository.findAllByThematicSheetId(tf.getThematicSheet().getId());
            for(Question question : questionToCheck){
                if(question.getQuestionsGroupId() == null){questions.add(question);}
            }
        }
        return questions;
    }

    public AnswerFormDto getAnswerFormFromId(Long answerformId, boolean needScore) {
        AnswerForm answerForm = answerFormRepository.getReferenceById(answerformId);
        List<QuestionAnswersDto> qaToAssociate = buildQuestionAnswers(answerForm);
        if(answerForm.getStatus().equals(AnswerFormStatus.NOT_STARTED)){
            answerForm.setStatus(AnswerFormStatus.STARTED);
            answerForm.setStartedDate(Instant.now());
            answerFormRepository.save(answerForm);
        }
        Professional pro = professionalService.findById(answerForm.getProId());

        return AnswerFormMapper.toDtoWithQA(answerForm, qaToAssociate,
                pro.getPerson().getEmail(),
                needScore ? getAutonomyPercentage(answerForm) : null,
                pro.getFirstAndLastName());
    }

    private AutonomyScoreDto getAutonomyPercentage(AnswerForm answerForm) {
        //on calcul les scores
        Form formAssociated = formRepository.getFormById(answerForm.getFormId());
        List<QuestionAnswers> questionAnswers = questionAnswersRepository.findByAnswerFormId(answerForm.getId());
        int maxScoreForAnswerForm = computeMaxScoreForAnswerForm(answerForm);
        int totalUserScore = 0;
        List<ThematicForm> thematicForms = thematicFormRepository.findByFormId(formAssociated.getId());
        HashMap<Long, ThematicForm> thematicFormMap = new HashMap<>();
        HashMap<ThematicForm, Integer> thematicFormScoreMap = new HashMap<>();
        thematicForms.forEach(thematicForm -> {
            thematicFormMap.put(thematicForm.getThematicSheet().getId(), thematicForm);
        });
        for(QuestionAnswers qa : questionAnswers){
            //searching for the thematic form associated to the question
            ThematicForm thematicFormAssociated = thematicFormMap.get(qa.getQuestion().getThematicSheet().getId());
            if(thematicFormAssociated != null){
                if(qa.getAnswer().getScore() != null){
                    int answerScore = qa.getAnswer().getScore();
                    totalUserScore += answerScore;
                    if(thematicFormScoreMap.get(thematicFormAssociated) != null){
                        //if the thematic form is a score, we add the score to the thematic form
                        thematicFormScoreMap.put(thematicFormAssociated, thematicFormScoreMap.get(thematicFormAssociated) + answerScore);
                    }
                    else{
                        thematicFormScoreMap.put(thematicFormAssociated, answerScore);
                    }
                }
            }
        }

        //calcul dynamique du pourcentage d'autonomie
        List<AutonomyPercentageDto> autonomyPercentage = new ArrayList<>();
        //pour chaques thematiques, on cherche les questions associées
        thematicForms.forEach(currThematicForm -> {
            //on recupere uniquement les questions/reponses associées a la fiche thematique
            List<QuestionAnswers> qaForThematic = questionAnswersRepository.findByAnswerFormId(answerForm.getId()).stream().filter(qa ->
                    qa.getQuestion().getThematicSheet().getId().equals(currThematicForm.getThematicSheet().getId())).collect(Collectors.toList());

            AtomicInteger maxTheoricalScore = new AtomicInteger();

            //on calcule le score maximal theorique pour la fiche thematique
            List<Long> questionComputed = new ArrayList<>();

            qaForThematic.forEach(questionAssociated -> {
                //si la question n'a pas encore été traitée
                if(!questionComputed.contains(questionAssociated.getQuestion().getId())){
                    //si c'est une question a choix unique -> on cherche le score max possible
                    if(questionAssociated.getQuestion().getQuestionType().equals(QuestionType.SINGLE_CHOICE)){
                        List<Answer> answers = answerRepository.findAllByQuestionId(questionAssociated.getQuestion().getId());

                        answers.stream()
                                .map(Answer::getScore)
                                .filter(Objects::nonNull)
                                .max(Integer::compareTo)
                                .ifPresent(maxTheoricalScore::addAndGet);
                    }
                    //si c'est une question a choix multiples -> on sommes tous les scores possibles
                    else if(questionAssociated.getQuestion().getQuestionType().equals(QuestionType.MULTIPLE_CHOICE)){
                        List<Answer> answers = answerRepository.findAllByQuestionId(questionAssociated.getQuestion().getId());

                        answers.stream()
                                .map(Answer::getScore)
                                .filter(Objects::nonNull)
                                .forEach(maxTheoricalScore::addAndGet);
                    }
                    questionComputed.add(questionAssociated.getQuestion().getId());
                }
            });
            autonomyPercentage.add(
                    new AutonomyPercentageDto(
                        currThematicForm.getThematicSheet().getId(),
                        thematicFormScoreMap.get(currThematicForm),
                        maxTheoricalScore.get()
                    )
            );
        });

        return new AutonomyScoreDto(totalUserScore,maxScoreForAnswerForm,autonomyPercentage);
    }


    private List<QuestionAnswersDto> buildQuestionAnswers(AnswerForm answerForm) {
        List<QuestionAnswers> questionAnswers = questionAnswersRepository.findByAnswerFormId(answerForm.getId());
        List<QuestionAnswersDto> questionAnswersDtoList = new ArrayList<>();
        //for each qa found in db
        for(QuestionAnswers qaFromDB : questionAnswers){
            boolean questionAlreadyInList = false;
            for (QuestionAnswersDto qaDto : questionAnswersDtoList){
                //if the question is already in the list, we add the answer to the answer list
                if(qaDto.getQuestionId().equals(qaFromDB.getQuestion().getId())){
                    List<Long> currentAnswerIdInDto = new ArrayList<>(Arrays.asList(qaDto.getAnswersId()));
                    currentAnswerIdInDto.add(qaFromDB.getAnswer().getId()); //Add the new answerId
                    qaDto.setAnswersId(currentAnswerIdInDto.toArray(new Long[0]));// Update the list
                    questionAlreadyInList = true;
                }
            }
            if(!questionAlreadyInList){
                QuestionAnswersDto qaDto = new QuestionAnswersDto();
                qaDto.setQuestionId(qaFromDB.getQuestion().getId());
                qaDto.setAnswersId(new Long[]{qaFromDB.getAnswer().getId()});
                if(qaFromDB.getQuestion().getQuestionType().equals(QuestionType.TEXT)){
                    qaDto.setAnswerText(qaFromDB.getAnswer().getText());
                }
                questionAnswersDtoList.add(qaDto);
            }
        }
        return questionAnswersDtoList;
    }

    public PersonDto getChildInfoFromAnswerId(Long answerId, UserDto userDto) {
        AnswerForm answerForm = answerFormRepository.getReferenceById(answerId);
        Child child = childRepository.getReferenceById(answerForm.getChildId());
        permissionService.checkUserHasRightsOnChild(userDto.getIdUser(), child.getChildId());
        return PersonDto.builder()
                .firstAndLastName(
                        child.getPerson().getFirstAndLastName()
                )
                .build();
    }
}
