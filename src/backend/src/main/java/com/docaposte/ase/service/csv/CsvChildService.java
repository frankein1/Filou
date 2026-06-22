// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.service.csv;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicInteger;

import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import com.docaposte.ase.csv.dto.ChildCsvDto;
import com.docaposte.ase.csv.dto.ErrorLineCsvDto;
import com.docaposte.ase.csv.dto.LineNumberDto;
import com.docaposte.ase.csv.dto.ParsingCsvResultDto;
import com.docaposte.ase.csv.dto.ReportCsvDto;
import com.docaposte.ase.entity.Child;
import com.docaposte.ase.entity.Department;
import com.docaposte.ase.repository.PersonRepository;
import com.docaposte.ase.service.ChildService;
import com.docaposte.ase.service.PersonService;
import com.docaposte.ase.service.UserService;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class CsvChildService extends AbstractCsvService {

    private ChildService childService;

    public CsvChildService(
            PersonService personService,
            PersonRepository personRepository,
            TransactionTemplate transactionTemplate,
            UserService userService,
            ChildService childService) {
        super(personService, personRepository, transactionTemplate, userService);
        this.childService = childService;
    }

    public void createOrUpdateChildren(
            ParsingCsvResultDto<LineNumberDto<ChildCsvDto>> childrenData, Department department,
            Executor threadPool) {
        AtomicInteger nbCreated = new AtomicInteger(0);
        AtomicInteger nbUpdated = new AtomicInteger(0);
        ReportCsvDto report = childrenData.getReport();

        if (childrenData.getData() != null) {
            ClassLoader contextClassLoader = Thread.currentThread().getContextClassLoader();
            List<String> occurrencesExternalId = getDuplicatesExternalId(childrenData.getData());

            childrenData.getData().parallelStream().map(lineNumberCsv -> CompletableFuture.runAsync(() -> {
                try {
                    // Workaround to solve problem with classloader with parallelStream and Keycloak
                    // client
                    Thread.currentThread().setContextClassLoader(contextClassLoader);
                    ChildCsvDto childCsv = lineNumberCsv.getData();

                    if (isDuplicate("id_enfant", occurrencesExternalId, lineNumberCsv, report,
                            ChildCsvDto::getExternalId)) {
                        return;
                    }

                    transactionTemplate.execute(status -> {
                        // transactional code
                        try {
                            Child existingChild = childService
                                    .findByExternalIdAndPersonDepartment(childCsv.getExternalId(), department);
                            log.info("Processing child " + childCsv.getExternalId());
                            if (existingChild == null) {
                                processNewChild(childCsv, department);
                                nbCreated.incrementAndGet();
                            } else {
                                updateChildInfo(existingChild, childCsv);
                                nbUpdated.incrementAndGet();
                            }
                        } catch (Exception e) {
                            log.error("Error while processing child {}", childCsv.getExternalId(), e);
                            handleError(report, lineNumberCsv.getLineNumber(), e.getMessage());
                            status.setRollbackOnly();
                        }
                        return null;
                    });
                } catch (Exception e) {
                    log.error("Error while processing child {}", lineNumberCsv.getData().getExternalId(), e);
                    handleError(report, lineNumberCsv.getLineNumber(), "Unexpected error processing child");
                }
            }, threadPool)).forEach(CompletableFuture::join);
        }
        if (StringUtils.isEmpty(report.getMessage())) {
            report.setMessage(
                    report.getErrors().isEmpty() ? "File processed without error" : "Error while processing file");
        }
        report.setNbElementsCreated(nbCreated.get());
        report.setNbElementsUpdated(nbUpdated.get());
    }

    private List<String> getDuplicatesExternalId(List<LineNumberDto<ChildCsvDto>> proCsvList) {
        List<ChildCsvDto> list = proCsvList.stream().map(LineNumberDto::getData).toList();
        return getDuplicatesList(list, ChildCsvDto::getExternalId);
    }

    private void handleError(ReportCsvDto report, Long lineNumber, String errorMessage) {
        report.getErrors().add(ErrorLineCsvDto.builder().details(List.of(errorMessage)).line(lineNumber).build());
    }

    private void updateChildInfo(Child child, ChildCsvDto childCsv) {
        log.info("Upading child  {}", child.getChildId());
        child.updateFromCsv(childCsv);
        child.getPerson().updateFromCsv(childCsv);
        childService.save(child);
    }

    private void processNewChild(ChildCsvDto childCsv, Department department) {
        childService.createChild(childCsv, department);
    }
}
