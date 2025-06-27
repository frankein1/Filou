// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.docaposte.ase.dto.forms.AnswerDto;
import com.docaposte.ase.dto.forms.QuestionDto;
import com.docaposte.ase.dto.forms.ThematicSheetDto;
import com.docaposte.ase.entity.Department;
import com.docaposte.ase.entity.forms.Answer;
import com.docaposte.ase.entity.forms.Form;
import com.docaposte.ase.entity.forms.Question;
import com.docaposte.ase.entity.forms.ThematicForm;
import com.docaposte.ase.entity.forms.ThematicSheet;
import com.docaposte.ase.repository.AnswerRepository;
import com.docaposte.ase.repository.QuestionRepository;
import com.docaposte.ase.repository.ThematicFormRepository;
import com.docaposte.ase.repository.ThematicSheetRepository;
import com.docaposte.ase.service.mappers.AnswerMapper;
import com.docaposte.ase.service.mappers.QuestionMapper;
import com.docaposte.ase.service.mappers.ThematicSheetMapper;

import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@AllArgsConstructor
@Slf4j
public class ThematicSheetService {

    private ThematicSheetRepository thematicSheetRepository;
    private ThematicFormRepository thematicFormRepository;
    private QuestionRepository questionRepository;
    private AnswerRepository answerRepository;

    public List<ThematicSheetDto> getThematicSheetsDtoByFormId(Form form) {
        //je recupere toutes les thematiques associées au formulaire
        List<ThematicForm> thematicForms = thematicFormRepository.getThematicFormsByFormId(form.getId());
        List<ThematicSheet> thematicSheetList = new ArrayList<>();
        //je recupere les fiches thematiques associées
        for(ThematicForm thematic_form: thematicForms){thematicSheetList.add(thematic_form.getThematicSheet());}
        //je prepare le dto a envoyé
        List<ThematicSheetDto> thematicSheetDtoList = new ArrayList<>();
        //pour chaquess fiches thématiques associées
        for (ThematicSheet thematicSheet : thematicSheetList) {
            //je cherche toutes les questions associées à la fiche thematique
            List<Question> questions = questionRepository.findAllByThematicSheetId(thematicSheet.getId());
            //je les converties en dto
            List<QuestionDto> questionDtos = questions.stream().map(QuestionMapper::toDTO).toList();

            //pour toutes les questions de la fiche thematique
            for(QuestionDto question : questionDtos){
                //je recupere les reponses de la question
                List<Answer> answers = answerRepository.findAllByQuestionId(question.getId());
                //je preapare la liste finale de answersDto
                List<AnswerDto> answerDtos = new ArrayList<>();
                //Pour chaques réponses de la question
                for(Answer answer : answers){
                    //je regarde si cette reponse a une liste de sous-questions associées
                    if(answer.getQuestionsGroupId() != null){
                        //je chercher le groupe de sous-questions associées à la réponse (questionsGroupId -> filterByGroupId in question respository)
                        List<Question> subQuestions = questionRepository.findByQuestionsGroupId(answer.getQuestionsGroupId());

                        //je convertis les questions en questionDto
                        List<QuestionDto> subQuestionsDto = subQuestions.stream().map(QuestionMapper::toDTO).toList();
                        //je les ajoutes à la liste de questions
                        answerDtos.add(AnswerMapper.toDto(answer, subQuestionsDto));
                    }
                    else{
                        //je les ajoutes à la liste de questions
                        answerDtos.add(AnswerMapper.toDto(answer, null));
                    }
                }

                //j'ajoute la liste de réponses à la question
                question.setAnswers(answerDtos);
                //je retire les questions indépendantes trouvées qui sont présentes au niveau 0 de la liste
                // (si c'est une sous-question, elle ne doit pas apparaitre dans la liste des questions afficher en premier,
                // elle sera présente dans les sous-questions)
                questionDtos = removeQuestionIfIndependents(questionDtos, answerDtos);
            }

            //convert thematic sheet entity to thematic sheet dto
            ThematicSheetDto thematicSheetDto = ThematicSheetMapper.toDto(thematicSheet);
            //set questions to thematic sheet dto
            thematicSheetDto.setQuestions(questionDtos);
            //add thematic sheet dto to list
            thematicSheetDtoList.add(thematicSheetDto);
        }
        return thematicSheetDtoList;
    }

    /**
     * This function will look recursively for dependent questions and remove them from the list of questions
     * (a question can get an answer wich redirect to a new question and so on)
     * @param questionDtos is the questionList to be filtered
     * @param answersDto is the list of answers to be checked wich could contain dependent questions
     * @return the filtered list of questions
     */
    private List<QuestionDto> removeQuestionIfIndependents(List<QuestionDto> questionDtos, List<AnswerDto> answersDto) {
        //pour toutes les réponses
        for(AnswerDto answerDto: answersDto){
            //je regarde si elles ont une question dépendante
            if (answerDto.getDependentQuestions() != null){
                //si oui, je récupère les questions dépandantes
                QuestionDto[] independentQuestions = answerDto.getDependentQuestions();
                //je cherche ces questions dans la liste
                QuestionDto[] independentQuestionWithAnswers = getQuestionDtoWithAnswers(independentQuestions);
                //je remplace les réponses précédentes par les nouvelles (qui contiennent les sous-questions)
                answerDto.setDependentQuestions(independentQuestionWithAnswers);
                //je retire toutes les questions présentes dans la liste des DependentQuestions de la liste de question à afficher au niveau 0
                for(QuestionDto dependentQuestion : answerDto.getDependentQuestions()){
                    questionDtos = questionDtos.stream()
                            .filter(q -> !q.getId().equals(dependentQuestion.getId()))
                            .collect(Collectors.toList());
                }
            }
        }
        return questionDtos;
    }

    private List<Answer> getAnswersByQuestionId(Long questionId){
        return answerRepository.findAllByQuestionId(questionId);
    }

    private QuestionDto[] getQuestionDtoWithAnswers(QuestionDto[] questionDto){
        for(QuestionDto dto: questionDto){
            List<Answer> answersAssociated = getAnswersByQuestionId(dto.getId());
            List<AnswerDto> answerDtos = new ArrayList<>();
            for (Answer answer : answersAssociated) {
                //seulement un niveau de sous-questions est géré
                answerDtos.add(AnswerMapper.toDto(answer, null));
            }
            dto.setAnswers(answerDtos);
        }
        return questionDto;
    }

    @Transactional
    public void saveThematicSheet(ThematicSheetDto thematicSheetdto) {

        ThematicSheet thematicSheet = ThematicSheetMapper.toEntity(thematicSheetdto);
        thematicSheetRepository.save(thematicSheet);

        thematicSheetdto.getQuestions().forEach(questionDto -> {
            Question currQuestion = QuestionMapper.toEntity(questionDto,thematicSheet);
            questionRepository.save(currQuestion);
            List<AnswerDto> answers = questionDto.getAnswers();

            if(answers == null && questionDto.getQuestionType().equals("TEXT")){
                log.info("Question type is TEXT, no answers needed");
            }
            else if(answers != null){
                log.info("Question type is MCQ, answers needed");
                questionDto.getAnswers().forEach(answerDto -> {
                    answerRepository.save(AnswerMapper.toEntity(answerDto,currQuestion));
                });
            }

        });
    }

    public List<ThematicSheet> findAllByDepartment(Department dept){
        return thematicSheetRepository.findAllByDepartmentId(dept.getId());
    }
}
