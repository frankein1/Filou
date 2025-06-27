// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.service.csv;


import java.io.IOException;
import java.time.Instant;
import java.util.List;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.docaposte.ase.csv.dto.ReportCsvDto;
import com.docaposte.ase.entity.TrackingCsvContent;
import com.docaposte.ase.entity.Department;
import com.docaposte.ase.repository.TrackingCsvContentRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class CsvFileContentService {

    private final TrackingCsvContentRepository csvFileContentRepository;

    @Transactional
    @Async
    public void saveFile(MultipartFile file, List<ReportCsvDto> listReport, Department department, long processTime) throws IOException {
        TrackingCsvContent csvFileContent = TrackingCsvContent.builder()
                .createdDate(Instant.now())
                .content(file.getBytes())
                .fileSize(file.getSize())
                .fileName(file.getOriginalFilename())
                .processingTimeMs(processTime)
                .department(department)
                .report(listReport == null || listReport.isEmpty() ? null : listReport)
                .build();
        csvFileContentRepository.save(csvFileContent);
    }

}
