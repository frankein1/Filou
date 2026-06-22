// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.service.csv;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.apache.commons.lang3.StringUtils;
import org.json.simple.parser.ParseException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.docaposte.ase.csv.CustomCsvConstraintViolationException;
import com.docaposte.ase.csv.dto.ChildCsvDto;
import com.docaposte.ase.csv.dto.ErrorLineCsvDto;
import com.docaposte.ase.csv.dto.FamilyCsvDto;
import com.docaposte.ase.csv.dto.LineNumberDto;
import com.docaposte.ase.csv.dto.MappingCsvDto;
import com.docaposte.ase.csv.dto.ParsingCsvResultDto;
import com.docaposte.ase.csv.dto.PlacementCsvDto;
import com.docaposte.ase.csv.dto.ProfessionalCsvDto;
import com.docaposte.ase.csv.dto.ReportCsvDto;
import com.docaposte.ase.csv.dto.StructureCsvDto;
import com.docaposte.ase.entity.Department;
import com.docaposte.ase.enums.EnumCsvFileType;
import com.docaposte.ase.repository.DepartmentRepository;
import com.docaposte.ase.util.CommonUtils;
import com.docaposte.ase.util.CsvUtils;
import com.docaposte.ase.util.DataProcessingLocker;
import com.opencsv.bean.CsvToBeanBuilder;
import com.opencsv.enums.CSVReaderNullFieldIndicator;
import com.opencsv.exceptions.CsvConstraintViolationException;
import com.opencsv.exceptions.CsvException;

import jakarta.annotation.PostConstruct;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class CsvDataService{

    private static final String FILE_NAME_SEPARATOR = "_";
    private static final char CSV_SEPARATOR = ';';

    private final CsvFamilyService csvFamilyService;
    private final CsvProfessionalService csvProfessionalService;
    private final CsvChildService csvChildService;
    private final CsvMappingService csvMappingService;
    private final CsvPlacementService csvPlacementService;
    private final CsvStructureService csvStructureService;
    private final DepartmentRepository departmentRepository;
    private final CsvFileContentService csvFileContentService;

    private ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
    private Validator validator = factory.getValidator();

    ExecutorService threadPool;
    @Value("${app.import-csv.thread-pool-size}")
    Integer threadPoolSize;

    @Getter
    DataProcessingLocker dataProcessingLocker = new DataProcessingLocker();

    @PostConstruct
    public void init() {
        threadPool = Executors.newFixedThreadPool(threadPoolSize);
    }

    public synchronized List<ReportCsvDto> readCsv(MultipartFile file, String keycloakClientId)
            throws IOException, ParseException {
        dataProcessingLocker.lock();
        log.info("Starting User CSV Import");
        List<ReportCsvDto> listReport = new ArrayList<>();
        Department department = null;
        long startTime = System.currentTimeMillis();
        try {
            Map<String, byte[]> listFiles = CsvUtils.extractZipFile(file.getBytes());
            log.info("Start processing ZIP content with following files : {}", listFiles.keySet());

            // First need to check all files exists
            Stream.of(EnumCsvFileType.values())
                    .forEach(fileType -> getFileByCategory(fileType.getFilePrefix(), listFiles));

            // Second need to check all files department
            department = getAndCheckDepartment(listFiles, keycloakClientId);

            // Parsing step
            // Professional file
            Entry<String, byte[]> fileProfessionals = getFileByCategory(EnumCsvFileType.PROFESSIONAL.getFilePrefix(),
                    listFiles);
            ParsingCsvResultDto<LineNumberDto<ProfessionalCsvDto>> parseResultProfessionals = processFile(
                    fileProfessionals.getKey(), fileProfessionals.getValue(), ProfessionalCsvDto.class, listReport);

            // Family file
            Entry<String, byte[]> fileFamilies = getFileByCategory(EnumCsvFileType.FAMILY.getFilePrefix(), listFiles);
            ParsingCsvResultDto<LineNumberDto<FamilyCsvDto>> parseResultFamilies = processFile(fileFamilies.getKey(),
                    fileFamilies.getValue(), FamilyCsvDto.class, listReport);

            // Children file
            Entry<String, byte[]> fileChildren = getFileByCategory(EnumCsvFileType.CHILDREN.getFilePrefix(), listFiles);
            ParsingCsvResultDto<LineNumberDto<ChildCsvDto>> parseResultChildren = processFile(fileChildren.getKey(),
                    fileChildren.getValue(), ChildCsvDto.class, listReport);

            // Structure file
            Entry<String, byte[]> fileStructure = getFileByCategory(EnumCsvFileType.STRUCTURE.getFilePrefix(),
                    listFiles);
            ParsingCsvResultDto<LineNumberDto<StructureCsvDto>> parseResultStructure = processFile(
                    fileStructure.getKey(), fileStructure.getValue(), StructureCsvDto.class, listReport);

            // Mapping file
            Entry<String, byte[]> fileMapping = getFileByCategory(EnumCsvFileType.MAPPING.getFilePrefix(), listFiles);
            ParsingCsvResultDto<LineNumberDto<MappingCsvDto>> parseResultMapping = processFile(fileMapping.getKey(),
                    fileMapping.getValue(), MappingCsvDto.class, listReport);

            // Placement file
            Entry<String, byte[]> fileEvent = getFileByCategory(EnumCsvFileType.EVENT.getFilePrefix(), listFiles);
            ParsingCsvResultDto<LineNumberDto<PlacementCsvDto>> parseResultEvent = processFile(fileEvent.getKey(),
                    fileEvent.getValue(), PlacementCsvDto.class, listReport);

            // Validation step
            emailAllowListValidation(parseResultFamilies, parseResultProfessionals, parseResultStructure, department);

            // Process step
            // Children file
            csvChildService.createOrUpdateChildren(parseResultChildren, department, threadPool);

            // Family file
            csvFamilyService.createOrUpdateFamilies(parseResultFamilies, parseResultMapping.getData(), department,
                    threadPool);

            // Professional file
            csvProfessionalService.createOrUpdateProfessionals(parseResultProfessionals, department, threadPool);

            // Structure file
            csvStructureService.createOrUpdateStructure(parseResultStructure, department);

            // Mapping file
            csvMappingService.createOrUpdateMapping(fileMapping.getKey(), parseResultMapping, department);

            // Placement file
            csvPlacementService.createOrUpdatePlacement(parseResultEvent, department);

            return listReport;
        } finally {
            dataProcessingLocker.release();
            try {
                long processTime = (System.currentTimeMillis() - startTime);
                csvFileContentService.saveFile(file, listReport, department, processTime);
                log.info("Finished processing ZIP content, time {} ms", processTime);
            } catch (Exception e) {
                log.error("Error while storing CSV file in database", e);
            }
        }
    }

    private void emailAllowListValidation(ParsingCsvResultDto<LineNumberDto<FamilyCsvDto>> parseResultFamilies,
            ParsingCsvResultDto<LineNumberDto<ProfessionalCsvDto>> parseResultProfessionals,
            ParsingCsvResultDto<LineNumberDto<StructureCsvDto>> parseResultStructure, Department department) {
        List<String> allEmailsList = parseResultFamilies.getData().stream().map(e -> e.getData().getEmail()).collect(Collectors.toList());
        allEmailsList.addAll(parseResultProfessionals.getData().stream().map(e -> e.getData().getEmail()).toList());
        allEmailsList.addAll(parseResultStructure.getData().stream().map(e -> e.getData().getEmail()).toList());
        allEmailsList.forEach(email -> {
            CommonUtils.checkEmailAllowList(email, department.toDto());
        });
    }

    private Entry<String, byte[]> getFileByCategory(String fileCategoy, Map<String, byte[]> listFiles) {
        List<Entry<String, byte[]>> filesForType = listFiles.entrySet()
                .stream()
                .filter(f -> getFileCategory(f.getKey()).equalsIgnoreCase(fileCategoy))
                .toList();
        if (filesForType.isEmpty()) {
            throw new IllegalArgumentException("File missing for category " + fileCategoy);
        } else if (filesForType.size() == 1) {
            if (filesForType.getFirst().getKey().endsWith(".csv")) {
                return filesForType.getFirst();
            } else {
                throw new IllegalArgumentException("File " + filesForType.getFirst().getKey() + " is not a CSV file");
            }
        } else {
            throw new IllegalArgumentException("Too many files for category '" + fileCategoy + "', there should be only one");
        }
    }

    private Department getAndCheckDepartment(Map<String, byte[]> listFiles, String keycloakClientId) {
        List<String> departmentCodes = listFiles.keySet().stream().map(name -> name.split(FILE_NAME_SEPARATOR, 3)[1])
                .distinct().toList();
        if (departmentCodes.size() > 1) {
            throw new IllegalArgumentException("All files doesn't contains same department");
        }
        String departmentCode = departmentCodes.get(0);
        Department department = departmentRepository.findByCode(departmentCode);
        if (department == null) {
            throw new IllegalArgumentException("Department code is not valid : " + departmentCode);
        }
        if (StringUtils.isBlank(department.getKeycloakClientId())) {
            throw new IllegalArgumentException("Department with code " + departmentCode + " is not configured with a client_id");
        }
        if (!StringUtils.equals(keycloakClientId, department.getKeycloakClientId())) {
            throw new IllegalArgumentException("Department with code " + departmentCode + " does not match client_id : "
                    + keycloakClientId + " != " + department.getKeycloakClientId());
        }
        return department;
    }

    private String getFileCategory(String fileName) {
        return fileName.split("_")[0];
    }

    private <T> ParsingCsvResultDto<LineNumberDto<T>> processFile(String fileName, byte[] content, Class<T> type, List<ReportCsvDto> listReport)
            throws IOException {
        log.info("Processing file " + fileName);
        ReportCsvDto reportCSV = ReportCsvDto.builder()
                .errors(new CopyOnWriteArrayList<>())
                .file(fileName)
                .build();
        ParsingCsvResultDto<LineNumberDto<T>> result = new ParsingCsvResultDto<>();
        result.setReport(reportCSV);
        listReport.add(reportCSV);
        try {
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(content), StandardCharsets.UTF_8))) {
                List<LineNumberDto<T>> data = new ArrayList<>();
                AtomicInteger lineNumber = new AtomicInteger(1); // Start line number from 1
                new CsvToBeanBuilder<T>(reader)
                        .withType(type)
                        .withVerifier(this::validateLine)
                        .withFilter(this::skipEmptyLine)
                        .withSeparator(CSV_SEPARATOR)
                        .withFieldAsNull(CSVReaderNullFieldIndicator.BOTH)
                        .withExceptionHandler(e -> processError(e, fileName, reportCSV.getErrors()))
                        .build()
                        .parse()
                        .forEach(item -> data.add(new LineNumberDto<>(item, lineNumber.getAndIncrement())));
                result.setData(data);
            }
        } catch (Exception e) {
            log.error("Error with file {}", fileName, e);
            reportCSV.setMessage("File " + fileName + " could not be processed because an error occured");
            reportCSV.getErrors().add(ErrorLineCsvDto.builder().line(0L).details(List.of(e.getMessage())).build());
        }

        // Gather errors of report with same line number
        gatherReportErrors(reportCSV);

        return result;
    }

    public boolean skipEmptyLine(String[] line) {
        return Arrays.stream(line)
                .anyMatch(cell -> cell != null && !cell.trim().isEmpty());
    }

    private void gatherReportErrors(ReportCsvDto reportCSV) {
        if (!reportCSV.getErrors().isEmpty()) {
            //Build map whose key is the line number and value is a list of ErrorLineCsvDto
            Map<Long, List<ErrorLineCsvDto>> mapLineNumberErrors = reportCSV.getErrors()
                    .stream().collect(Collectors.groupingBy(ErrorLineCsvDto::getLine));
            //Build new errors list with only one list per line number
            List<ErrorLineCsvDto> errors = mapLineNumberErrors.entrySet().stream()
                    .map(entrySet -> ErrorLineCsvDto
                            .builder()
                            .line(entrySet.getKey())
                            .details(entrySet.getValue()
                                    .stream()
                                    .map(ErrorLineCsvDto::getDetails)
                                    .flatMap(List::stream)
                                    .toList()).build())
                    .collect(Collectors.toList());
            reportCSV.setErrors(errors);
        }
    }

    private <T> boolean validateLine(T element) throws CsvConstraintViolationException {
        Set<ConstraintViolation<T>> violations = validator.validate(element);
        if (!violations.isEmpty()) {
            List<String> errors = violations.stream()
                    .map(violation -> String.format("Invalid field '%s' : %s", CsvUtils.getBindingName(violation), violation.getMessage()))
                    .toList();
            throw new CustomCsvConstraintViolationException(errors);
        } else {
            return true;
        }
    }

    private CsvException processError(CsvException e, String fileName, List<ErrorLineCsvDto> errors) {
        List<String> errorMessages = new ArrayList<>();
        if (e instanceof CustomCsvConstraintViolationException csvConstraintViolationException) {
            errorMessages.addAll(csvConstraintViolationException.getErrors());
        } else if (e.getMessage() != null) {
            errorMessages.add(e.getMessage());
        } else if (e.getCause() != null && e.getCause().getMessage() != null) {
            errorMessages.add(e.getCause().getMessage());
        }
        errors.add(ErrorLineCsvDto.builder()
                .details(errorMessages)
                .line(e.getLineNumber())
                .build());
        log.error("Parsing error for file {} at line {} : {}", fileName, e.getLineNumber(), errorMessages);
        return null;
    }
}
