// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Random;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.docaposte.ase.config.security.SecurityContext;
import com.docaposte.ase.dto.UserDto;
import com.docaposte.ase.dto.forms.AnswerFormDto;
import com.docaposte.ase.dto.forms.FormLinkDto;
import com.docaposte.ase.dto.forms.QuestionAnswersDto;
import com.docaposte.ase.dto.forms.UtilsCardDto;
import com.docaposte.ase.entity.Department;
import com.docaposte.ase.entity.FormLinkActivity;
import com.docaposte.ase.entity.forms.Answer;
import com.docaposte.ase.entity.forms.AnswerForm;
import com.docaposte.ase.entity.forms.FormLink;
import com.docaposte.ase.entity.forms.FormLinkCategory;
import com.docaposte.ase.repository.AnswerFormRepository;
import com.docaposte.ase.repository.AnswerRepository;
import com.docaposte.ase.repository.DepartmentRepository;
import com.docaposte.ase.repository.FormLinkActivityRepository;
import com.docaposte.ase.repository.FormLinkCategoryRepository;
import com.docaposte.ase.repository.FormLinkRepository;
import com.docaposte.ase.util.CommonUtils;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class FormLinkService {
    private final FormService formService;
    private final AnswerFormRepository answerFormRepository;
    private final AnswerRepository answerRepository;
    private final FormLinkRepository formLinkRepository;
    private final FormLinkActivityRepository formLinkActivityRepository;
    private final FormLinkCategoryRepository formLinkCategoryRepository;
    private final DepartmentRepository departmentRepository;

    private static final int MAX_PER_CATEGORY = 4;
    private static final int MAX_CATEGORY = 4;

    @Value("${app.default-department-code}")
    private String defaultDepartmentCode;

    public List<UtilsCardDto> getBASEUrls() {
        UserDto currentUser = SecurityContext.getUser();
        if (currentUser.getChildId() == null) {
            return null;
        }
        //Getting the latest answerForm completed
        Optional<AnswerForm> lastestCompletedAF = this.answerFormRepository.
                findFirstByChildIdAndEndedDateIsNotNullOrderByEndedDateDesc(currentUser.getChildId());
        //if no answerForm -> generate 12 random URL with age
        if (lastestCompletedAF.isEmpty()) {
            return generateUrl(null);
        } else {
            //pas besoin du code departmeent -> Les formulaires et leurs contenu le sont déjà
            Map<String, ArrayList<FormLinkDto>> answersWithUrl = getUrlsFromLastAnswers(lastestCompletedAF.get());
            return generateUrl(answersWithUrl);
        }
    }

    private HashMap<String, ArrayList<FormLinkDto>> getUrlsFromLastAnswers(AnswerForm answerForm) {
        AnswerFormDto associatedAnswerFormDto = this.formService.getAnswerFormFromId(answerForm.getId(), false);
        HashMap<String, ArrayList<FormLinkDto>> urls = new HashMap<>();
        //foreach answers in the answerForm
        for (QuestionAnswersDto qa : associatedAnswerFormDto.getAnswers()) {
            //for each answers in the questionAnswersDto
            for (Long answerId : qa.getAnswersId()) {
                //find the answer in DB
                Answer associatedAnswer = answerRepository.getReferenceById(answerId);
                //if there is an id
                if (associatedAnswer.getFormLinkId() != null) {
                    //find the FormLink associated to the answer
                    FormLink associatedFormLink = formLinkRepository.getFormLinkById(associatedAnswer.getFormLinkId());
                    //check age less or equal
                    UserDto currentUser = SecurityContext.getUser();
                    if (currentUser.getChildId() == null) {
                        return urls;
                    }
                    int age = CommonUtils.getAgeInt(currentUser.getChild().getPerson().getDateOfBirth());
                    //check if the category exist in the map
                    if (associatedFormLink.getAge() <= age) {
                        if (!urls.containsKey(associatedFormLink.getCategory().getCategoryCode())) {
                            //if the max of categories is reached, we do not add the url
                            if (urls.size() >= MAX_CATEGORY) {
                                continue;
                            }
                            else{
                                ArrayList<FormLinkDto> urlList = new ArrayList<>();
                                urlList.add(new FormLinkDto(
                                        associatedFormLink.getUrl(),
                                        associatedFormLink.getCategory().getCategoryCode(),
                                        associatedFormLink.getTitle(),
                                        associatedFormLink.getId()));
                                urls.put(associatedFormLink.getCategory().getCategoryCode(), urlList);
                            }
                        }
                        else {
                            //if the category already exist, we add the url to the list
                            ArrayList<FormLinkDto> existingUrls = urls.get(associatedFormLink.getCategory().getCategoryCode());
                            if (existingUrls == null) {
                                existingUrls = new ArrayList<>();
                            }
                            //we check if the url is not already in the list
                            boolean alreadyExists = existingUrls.stream()
                                    .anyMatch(url -> url.getId().equals(associatedFormLink.getId()));
                            //if the url is not already in the list && the list is not full
                            if (!alreadyExists && existingUrls.size() < MAX_PER_CATEGORY) {
                                existingUrls.add(new FormLinkDto(
                                        associatedFormLink.getUrl(),
                                        associatedFormLink.getCategory().getCategoryCode(),
                                        associatedFormLink.getTitle(),
                                        associatedFormLink.getId()));
                            }
                        }
                    }
                }
            }
        }
        return urls;
    }

    /**
     * Generate a map of url, with the category as key and the list of url as value
     *
     * @param urls are urls generated by lasts answers
     * @return a map of MAX_CATEGORY categories, each category has a list of MAX_PER_CATEGORY urls
     */
    private List<UtilsCardDto> generateUrl(Map<String, ArrayList<FormLinkDto>> urls) {
        UserDto currUser = SecurityContext.getUser();
        Department departmentConcerned = this.departmentRepository.findByCode(currUser.getDepartmentCode());
        if (departmentConcerned == null) {
            log.error("Department not found for code : {}", currUser.getDepartmentCode());
            throw new RuntimeException();
        }
        String departmentCode = departmentConcerned.getCode();
        if (departmentCode == null) {
            log.error("Department not found with code : {}", currUser.getDepartmentCode());
            throw new RuntimeException();
        }
        Map<String, ArrayList<FormLinkDto>> urlsMap;

        //if no url, we create a new list
        //convert urls into map, mapped by category
        urlsMap = Objects.requireNonNullElseGet(urls, HashMap::new);

        //we have to fill the map with random urls
        //check if there is enough categories or not
        fillAlreadyPresentCategoriesIfExist(urlsMap, departmentCode);
        fillFinalListWithNewCategoriesIfNeeded(urlsMap, departmentCode);

        List<UtilsCardDto> listToReturn = new ArrayList<>();
        for (Map.Entry<String, ArrayList<FormLinkDto>> entry : urlsMap.entrySet()) {
            String category_code = entry.getKey();
            String labelToDisplay = translateLabelToDisplay("fr", category_code);
            List<FormLinkDto> urlsInCategory = entry.getValue();
            //create a new UtilsCardDto
            UtilsCardDto utilsCardDto = UtilsCardDto.builder()
                    .cardLabel(labelToDisplay)
                    .formLinks(urlsInCategory.toArray(new FormLinkDto[urlsInCategory.size()]))
                    .build();
            listToReturn.add(utilsCardDto);
        }
        return listToReturn;
    }

    private String translateLabelToDisplay(String language, String category_code) {
        //looking for the category
        FormLinkCategory category = this.formLinkCategoryRepository.findByCategoryCode(category_code);
        if (category == null) {
            log.error("Category not found for code : {}", category_code);
            throw new RuntimeException();
        }

        if (language.equals("fr")) {
            //if the language is not supported, we return the french label
            return category.getFrLabel();
        }
        return null;
    }

    private void fillFinalListWithNewCategoriesIfNeeded(Map<String, ArrayList<FormLinkDto>> urlsMap, String departmentCode) {
        //get the categories that are in the map
        List<String> categoriesInMap = new ArrayList<>(urlsMap.keySet());
        //compute the number of categories to add
        int nbCategoryToAdd = MAX_CATEGORY - urlsMap.size();
        Random rand = new Random();
        if (nbCategoryToAdd > 0) {
            //get the categories that are not in the map
            Long departmentId = this.departmentRepository.findByCode(departmentCode).getId();
            List<FormLinkCategory> categoriesFromSpecificDepartmentFiltered = formLinkRepository.getCategoriesForSpecificDepartment(departmentId, true);
            //convert formlinkcategory into string
            List<String> categoriesFromSpecificDepartmentFilteredString = categoriesFromSpecificDepartmentFiltered.stream()
                    .map(FormLinkCategory::getCategoryCode)
                    .collect(Collectors.toList());
            categoriesFromSpecificDepartmentFilteredString.removeAll(categoriesInMap);

            List<FormLinkCategory> categoriesFromGenericDepartmentFiltered = null;
            List<String> categoriesFromGenericDepartmentFilteredString = null;

            for (int i = 0; i < nbCategoryToAdd; i++) {
                if (!categoriesFromSpecificDepartmentFilteredString.isEmpty()) {
                    //we add the category to the map
                    int randomIndex = rand.nextInt(categoriesFromSpecificDepartmentFilteredString.size());
                    String categoryToAdd = categoriesFromSpecificDepartmentFilteredString.get(randomIndex);
                    ArrayList<FormLinkDto> urlsInCategory =
                            generateRandomUrlForCategoryAndDepartement(MAX_PER_CATEGORY, categoryToAdd, true, departmentCode);
                    urlsMap.put(categoryToAdd, urlsInCategory);
                    //remove the category from the list of categories
                    categoriesFromSpecificDepartmentFilteredString.remove(randomIndex);
                }
                //there is no more categories for the specific departement, we add categories from generic department
                else {
                    if (categoriesFromGenericDepartmentFiltered == null) {
                        Long genericDepartmentId = this.departmentRepository.findByCode(defaultDepartmentCode).getId();
                        categoriesFromGenericDepartmentFiltered = formLinkRepository.getCategoriesForSpecificDepartment(genericDepartmentId, true);
                        //convert formlinkcategory into string
                        categoriesFromGenericDepartmentFilteredString = categoriesFromGenericDepartmentFiltered.stream()
                                .map(FormLinkCategory::getCategoryCode)
                                .collect(Collectors.toList());
                        //update the categories that are in the map (we previously add new from specific department)
                        categoriesInMap = new ArrayList<>(urlsMap.keySet());
                        //remove the categories that are already in the map
                        categoriesFromGenericDepartmentFilteredString.removeAll(categoriesInMap);
                    }
                    if (!categoriesFromGenericDepartmentFilteredString.isEmpty()) {
                        int randomIndex = rand.nextInt(categoriesFromGenericDepartmentFilteredString.size());
                        String categoryToAdd = categoriesFromGenericDepartmentFilteredString.get(randomIndex);
                        ArrayList<FormLinkDto> urlsInCategory =
                                generateRandomUrlForCategoryAndDepartement(MAX_PER_CATEGORY, categoryToAdd, true, defaultDepartmentCode);
                        urlsMap.put(categoryToAdd, urlsInCategory);
                        //remove the category from the list of categories
                        categoriesFromGenericDepartmentFilteredString.remove(randomIndex);
                    }
                }
            }
        }
    }

    private void fillAlreadyPresentCategoriesIfExist(Map<String, ArrayList<FormLinkDto>> urlsMap, String departmentCode) {
        //loop on the map
        for (Map.Entry<String, ArrayList<FormLinkDto>> entry : urlsMap.entrySet()) {
            //get the category that we want to fill
            String category = entry.getKey();
            //get the urls that are already in the category
            ArrayList<FormLinkDto> urlsInCategory = entry.getValue();

            //compute the number of urls to add
            int nbUrlToAdd = MAX_PER_CATEGORY - urlsInCategory.size();
            if (nbUrlToAdd > 0) {
                urlsInCategory.addAll(generateRandomUrlForCategoryAndDepartement(nbUrlToAdd, category, true, departmentCode));
                urlsMap.put(category, urlsInCategory);
            }
        }
    }

    private ArrayList<FormLinkDto> generateRandomUrlForCategoryAndDepartement(int nbUrlToAdd, String category,
                                                                         boolean isGeneric, String departmentCode) {
        Random rand = new Random();
        //get age from user
        UserDto currentUser = SecurityContext.getUser();
        if (currentUser.getChild() == null) {
            log.error("Child selected from user not found !");
            return null;
        }
        int age = CommonUtils.getAgeInt(currentUser.getChild().getPerson().getDateOfBirth());
        ArrayList<FormLinkDto> helpersToReturn = new ArrayList<>();

        //find the department concerned
        Department optionalDepartmentConcerned = this.departmentRepository.findByCode(departmentCode);
        if (optionalDepartmentConcerned == null) {
            log.error("Department not found for category : {}", category);
            throw new RuntimeException();
        }
        Department departmentConcerned = optionalDepartmentConcerned;

        //Get Tutos by age and from the same category
        List<FormLink> existingFormLinkByDepartment =
                formLinkRepository.getFormLinkByAgeLessThanEqualAndDepartmentAndGeneric(age, departmentConcerned, isGeneric);
        existingFormLinkByDepartment = filterTutoByCategory(existingFormLinkByDepartment, category);

        Department optionalGenericDepartment = this.departmentRepository.findByCode(defaultDepartmentCode);
        if (optionalGenericDepartment == null) {
            log.error("Generic Department not found");
            throw new RuntimeException();
        }
        Department genericDepartment = optionalGenericDepartment;
        List<FormLink> existingFormLinkByGenericDepartment =
                formLinkRepository.getFormLinkByAgeLessThanEqualAndDepartmentAndGeneric(age, genericDepartment, true);
        existingFormLinkByGenericDepartment = filterTutoByCategory(existingFormLinkByGenericDepartment, category);

        for (int i = 0; i < nbUrlToAdd; i++) {
            //we check in the specific department with generic tuto for the category
            if (existingFormLinkByDepartment.isEmpty()) {
                //the department concerned is the generic department, no need to search in the generic department (it is the same)
                if (departmentCode.equals(defaultDepartmentCode) || existingFormLinkByGenericDepartment.isEmpty()) {
                    //if there is no more tuto, we do nothing
                    break;
                }
                //it left generic tuto in generic department for the category
                else {
                    int randomIndex = rand.nextInt(existingFormLinkByGenericDepartment.size());
                    FormLink randomFormLink = existingFormLinkByGenericDepartment.get(randomIndex);
                    FormLinkDto urlToAdd = new FormLinkDto(
                            randomFormLink.getUrl(),
                            randomFormLink.getCategory().getCategoryCode(),
                            randomFormLink.getTitle(),
                            randomFormLink.getId());
                    helpersToReturn.add(urlToAdd);
                    existingFormLinkByGenericDepartment.remove(randomIndex);
                }
            }
            //it left tuto in the specific department for the category
            else {
                //else, we add a random tuto to the list
                int randomIndex = rand.nextInt(existingFormLinkByDepartment.size());
                FormLink randomFormLink = existingFormLinkByDepartment.get(randomIndex);
                FormLinkDto urlToAdd = new FormLinkDto(
                        randomFormLink.getUrl(),
                        randomFormLink.getCategory().getCategoryCode(),
                        randomFormLink.getTitle(),
                        randomFormLink.getId());
                helpersToReturn.add(urlToAdd);
                existingFormLinkByDepartment.remove(randomIndex);
            }
        }

        return helpersToReturn;
    }

    private List<FormLink> filterTutoByCategory(List<FormLink> formLinks, String category) {
        return formLinks.stream().filter(formLink -> formLink.getCategory().getCategoryCode().equals(category)).collect(Collectors.toList());
    }

    public Void clickedUrl(FormLinkDto url) {
        log.info("Url clicked on FormLink : {}", url.getId());
        UserDto currentUser = SecurityContext.getUser();
        if (currentUser.getChildId() == null) {
            return null;
        } else {
            FormLink formLinkAssociated = formLinkRepository.getFormLinkById(url.getId());
            FormLinkActivity formLinkActivity = FormLinkActivity.builder()
                    .clickDate(Instant.now())
                    .formLink(formLinkAssociated)
                    .childId(currentUser.getChildId())
                    .build();
            formLinkActivityRepository.save(formLinkActivity);
        }
        return null;
    }

    public FormLink createFormLink(String answerURL, FormLinkCategory categoryToAdd, String urlAge, String title,
                                   Department departmentToAddFormLink, boolean isGeneric) {

        return FormLink.builder()
                .url(answerURL)
                .category(categoryToAdd)
                .age(Integer.parseInt(urlAge))
                .title(title)
                .generic(isGeneric)
                .department(departmentToAddFormLink)
                .build();
    }
}
