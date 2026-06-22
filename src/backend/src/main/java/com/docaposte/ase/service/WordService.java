// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.service;

import com.docaposte.ase.dto.ChildDto;
import com.docaposte.ase.dto.DepartmentDto;
import com.docaposte.ase.dto.ProfessionalDto;
import com.docaposte.ase.dto.forms.*;
import com.docaposte.ase.entity.forms.CommentaryType;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.util.Units;
import org.apache.poi.xwpf.model.XWPFHeaderFooterPolicy;
import org.apache.poi.xwpf.usermodel.*;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import static com.docaposte.ase.constant.AutonomyExportConstants.*;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigInteger;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

@Service
@Slf4j
public class WordService {

    private final DateTimeFormatter DATE_FMT;

    private String footerRightLogoName = FOOTER_RIGHT_LOGO_DEFAULT;

    public WordService(@Value("${app.timezone}") String timezone) {
        this.DATE_FMT = DateTimeFormatter.ofPattern(DATE_PATTERN)
                .withZone(ZoneId.of(timezone));
    }

    public byte[] generateAutonomyDocument(AnswerFormDto answerForm, FormDto form, List<CommentaryDto> comments, ChildDto child) throws IOException {
        log.info("Generating Word document for answerForm id={}", answerForm != null ? answerForm.getId() : "null");

        Map<Long, Set<Long>> chosenAnswers = buildChosenAnswersMap(answerForm);
        Map<Long, String> freeTextAnswers = buildFreeTextAnswersMap(answerForm);

        try (XWPFDocument document = new XWPFDocument();
             ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {

            createCoverPage(document, answerForm, form, child);
            createHeader(document, child, form);
            createFooter(document, child);
            writeForm(document, form, chosenAnswers, freeTextAnswers, comments);

            document.write(outputStream);
            log.info("Word document successfully generated");
            return outputStream.toByteArray();
        }
    }

    // -------------------------------------------------------------------------
    // Cover page
    // -------------------------------------------------------------------------

    private void createCoverPage(XWPFDocument document, AnswerFormDto answerForm, FormDto form, ChildDto child) {
        // ---- Main title ----
        XWPFParagraph titlePara = document.createParagraph();
        titlePara.setAlignment(ParagraphAlignment.CENTER);
        titlePara.setSpacingBefore(2000);
        titlePara.setSpacingAfter(400);
        XWPFRun titleRun = titlePara.createRun();
        titleRun.setText(COVER_TITLE);
        titleRun.setBold(true);
        titleRun.setFontSize(22);

        // ---- Sub-title: child name ----
        XWPFParagraph subPara = document.createParagraph();
        subPara.setAlignment(ParagraphAlignment.CENTER);
        subPara.setSpacingAfter(600);
        XWPFRun subRun = subPara.createRun();
        subRun.setText(child != null && child.getPerson() != null ? child.getPerson().getFirstAndLastName() : "");
        subRun.setBold(true);
        subRun.setFontSize(18);

        // ---- Metadata lines ----
        String sentDateStr   = formatInstant(answerForm != null ? answerForm.getSentDate()    : null);
        String startDateStr  = formatInstant(answerForm != null ? answerForm.getStartedDate() : null);
        String endDateStr    = formatInstant(answerForm != null ? answerForm.getEndedDate()   : null);
        String senderName    = answerForm != null && answerForm.getSenderName() != null ? answerForm.getSenderName() : "";

        addMetaLine(document, META_SENT_DATE,    sentDateStr);
        addMetaLine(document, META_STARTED_DATE, startDateStr);
        addMetaLine(document, META_ENDED_DATE,   endDateStr);
        addMetaLine(document, META_SENDER,       senderName);

        // ---- Number of questions ----
        int questionCount = countQuestions(form);
        addMetaLine(document, META_QUESTION_COUNT, String.valueOf(questionCount));

        // ---- Themes ----
        XWPFParagraph themesPara = document.createParagraph();
        themesPara.setAlignment(ParagraphAlignment.LEFT);
        themesPara.setSpacingBefore(600);
        themesPara.setSpacingAfter(200);
        XWPFRun themesLabel = themesPara.createRun();
        themesLabel.setText(META_THEMES);
        themesLabel.setBold(true);
        themesLabel.setFontSize(11);

        if (form != null && form.getThematicSheets() != null) {
            List<String> themes = form.getThematicSheets().stream()
                    .filter(s -> s != null && s.getTitle() != null)
                    .map(ThematicSheetDto::getTitle)
                    .toList();

            // Create a native Word bullet-list numbering definition
            BigInteger bulletNumId = createBulletNumbering(document);

            for (int i = 0; i < themes.size(); i++) {
                XWPFParagraph themePara = document.createParagraph();
                themePara.setAlignment(ParagraphAlignment.LEFT);
                themePara.setSpacingBefore(120);
                themePara.setSpacingAfter(120);
                // Apply the bullet list style
                CTPPr pPr = themePara.getCTP().isSetPPr()
                        ? themePara.getCTP().getPPr()
                        : themePara.getCTP().addNewPPr();
                CTNumPr numPr = pPr.isSetNumPr() ? pPr.getNumPr() : pPr.addNewNumPr();
                numPr.addNewIlvl().setVal(BigInteger.ZERO);
                numPr.addNewNumId().setVal(bulletNumId);
                XWPFRun themeRun = themePara.createRun();
                themeRun.setText(THEME_PREFIX + (i + 1) + THEME_SEPARATOR + themes.get(i));
                themeRun.setFontSize(11);
            }
        }

        // ---- Page break after cover ----
        XWPFParagraph breakPara = document.createParagraph();
        XWPFRun breakRun = breakPara.createRun();
        breakRun.addBreak(BreakType.PAGE);
    }

    private void addMetaLine(XWPFDocument document, String label, String value) {
        XWPFParagraph para = document.createParagraph();
        para.setAlignment(ParagraphAlignment.LEFT);
        para.setSpacingBefore(200);
        para.setSpacingAfter(200);
        XWPFRun labelRun = para.createRun();
        labelRun.setText(label);
        labelRun.setBold(true);
        labelRun.setFontSize(11);
        XWPFRun valueRun = para.createRun();
        valueRun.setText(value != null ? value : "");
        valueRun.setBold(false);
        valueRun.setFontSize(11);
    }

    private String formatInstant(Instant instant) {
        if (instant == null) return "";
        return DATE_FMT.format(instant);
    }

    private int countQuestions(FormDto form) {
        if (form == null || form.getThematicSheets() == null) return 0;
        return form.getThematicSheets().stream()
                .filter(s -> s != null && s.getQuestions() != null)
                .mapToInt(s -> s.getQuestions().size())
                .sum();
    }

    // -------------------------------------------------------------------------
    // Document structure
    // -------------------------------------------------------------------------

    private void writeForm(XWPFDocument document, FormDto form,
                           Map<Long, Set<Long>> chosenAnswers,
                           Map<Long, String> freeTextAnswers,
                           List<CommentaryDto> comments) {
        if (form == null || form.getThematicSheets() == null) {
            return;
        }
        Map<Long, List<CommentaryDto>> commentsBySheet = buildCommentsBySheetMap(comments);
        AtomicInteger questionNumber = new AtomicInteger(1);
        AtomicInteger commentIdSeq = new AtomicInteger(0);
        AtomicInteger sheetNumber = new AtomicInteger(0);
        for (ThematicSheetDto sheet : form.getThematicSheets()) {
            if (sheet != null) {
                writeThematicSheet(document, sheet, chosenAnswers, freeTextAnswers, questionNumber,
                        commentsBySheet.getOrDefault(sheet.getId(), Collections.emptyList()), commentIdSeq,
                        sheetNumber.incrementAndGet());
            }
        }
        addSummaryComment(document, comments);
    }

    private void addSummaryComment(XWPFDocument document, List<CommentaryDto> comments) {
        if (comments == null) {
            return;
        }

        Optional<CommentaryDto> generalComment = comments.stream()
                .filter(c -> c.getCommentary() != null && !c.getCommentary().isBlank())
                .filter(c -> c.getType() == CommentaryType.ANSWER_GENERAL)
                .findFirst();

        Optional<CommentaryDto> generalAction = comments.stream()
                .filter(c -> c.getCommentary() != null && !c.getCommentary().isBlank())
                .filter(c -> c.getType() == CommentaryType.ANSWER_ACTION)
                .findFirst();

        if (generalAction.isEmpty() && generalComment.isEmpty()) {
            return;
        }

        addEmptyLine(document);
        XWPFParagraph titlePara = document.createParagraph();
        titlePara.setAlignment(ParagraphAlignment.CENTER);
        titlePara.setSpacingBefore(400);
        XWPFRun titleRun = titlePara.createRun();
        titleRun.setBold(true);
        titleRun.setText(SUMMARY_TITLE);
        titleRun.setFontSize(14);
        addEmptyLine(document);


        generalComment.ifPresent(c -> addSummarySection(document, SUMMARY_GENERAL_COMMENT, c.getCommentary()));
        generalAction.ifPresent(c -> addSummarySection(document, SUMMARY_GENERAL_ACTION, c.getCommentary()));
    }

    private void addSummarySection(XWPFDocument document, String subtitle, String text) {
        XWPFParagraph subTitlePara = document.createParagraph();
        subTitlePara.setAlignment(ParagraphAlignment.LEFT);
        subTitlePara.setSpacingBefore(200);
        subTitlePara.setSpacingAfter(100);
        XWPFRun subTitleRun = subTitlePara.createRun();
        subTitleRun.setText(subtitle);
        subTitleRun.setBold(true);
        subTitleRun.setFontSize(12);

        XWPFParagraph textPara = document.createParagraph();
        textPara.setAlignment(ParagraphAlignment.LEFT);
        textPara.createRun().setText(text);
        addEmptyLine(document);
        addEmptyLine(document);
    }

    private void writeThematicSheet(XWPFDocument document, ThematicSheetDto sheet,
                                    Map<Long, Set<Long>> chosenAnswers,
                                    Map<Long, String> freeTextAnswers,
                                    AtomicInteger questionNumber,
                                    List<CommentaryDto> comments,
                                    AtomicInteger commentIdSeq,
                                    int sheetNumber) {
        addEmptyLine(document);
        XWPFParagraph titleParagraph = writeSheetTitle(document, sheet.getTitle(), sheetNumber);
        addEmptyLine(document);

        // Attach Word comments to the title paragraph
        if (!comments.isEmpty()) {
            for (CommentaryDto comment : comments) {
                if (comment.getCommentary() != null && !comment.getCommentary().isBlank()) {
                    addWordComment(document, titleParagraph, comment, commentIdSeq);
                }
            }
        }

        if (sheet.getQuestions() == null) {
            return;
        }
        for (QuestionDto question : sheet.getQuestions()) {
            if (question != null) {
                writeQuestion(document, question, questionNumber.getAndIncrement(), chosenAnswers, freeTextAnswers);
            }
        }

        // Page break at the end of each thematic sheet
        XWPFParagraph pageBreak = document.createParagraph();
        pageBreak.createRun().addBreak(BreakType.PAGE);
    }

    private void writeQuestion(XWPFDocument document, QuestionDto question, int number,
                               Map<Long, Set<Long>> chosenAnswers,
                               Map<Long, String> freeTextAnswers) {
        writeQuestionParagraph(document, number, question.getQuestion());

        Set<Long> selectedIds = chosenAnswers.getOrDefault(question.getId(), Collections.emptySet());
        String freeText = freeTextAnswers.get(question.getId());

        if (hasChoiceAnswers(question)) {
            writeSelectedChoiceAnswers(document, question, selectedIds);
        } else if (freeText != null && !freeText.isBlank()) {
            writeFreeTextAnswer(document, freeText);
        }

        addEmptyLine(document);
    }

    // -------------------------------------------------------------------------
    // Paragraph writers
    // -------------------------------------------------------------------------

    private XWPFParagraph writeSheetTitle(XWPFDocument document, String title, int sheetNumber) {
        // "Thème X" centré
        XWPFParagraph themeNumPara = document.createParagraph();
        themeNumPara.setAlignment(ParagraphAlignment.CENTER);
        themeNumPara.setSpacingBefore(400);
        themeNumPara.setSpacingAfter(100);
        XWPFRun themeNumRun = themeNumPara.createRun();
        themeNumRun.setText(THEME_PREFIX + sheetNumber);
        themeNumRun.setBold(true);
        themeNumRun.setFontSize(14);

        // Titre du thème
        XWPFParagraph paragraph = document.createParagraph();
        paragraph.setAlignment(ParagraphAlignment.LEFT);
        paragraph.setSpacingBefore(100);
        paragraph.setSpacingAfter(100);

        XWPFRun run = paragraph.createRun();
        run.setText(title != null ? title : "");
        run.setBold(true);
        run.setFontSize(14);
        return paragraph;
    }

    private void writeQuestionParagraph(XWPFDocument document, int number, String questionText) {
        XWPFParagraph paragraph = document.createParagraph();
        paragraph.setAlignment(ParagraphAlignment.LEFT);
        paragraph.setSpacingBefore(200);
        paragraph.setSpacingAfter(80);

        XWPFRun run = paragraph.createRun();
        run.setText(number + ". " + (questionText != null ? questionText : ""));
        run.setBold(false);
        run.setFontSize(11);
    }

    private void writeSelectedChoiceAnswers(XWPFDocument document, QuestionDto question, Set<Long> selectedIds) {
        List<String> selectedTexts = question.getAnswers().stream()
                .filter(a -> a != null && selectedIds.contains(a.getId()))
                .map(AnswerDto::getAnswerText)
                .toList();

        for (int i = 0; i < selectedTexts.size(); i++) {
            boolean isLast = (i == selectedTexts.size() - 1);
            writeAnswerLine(document, selectedTexts.get(i), isLast);
        }
    }

    private void writeAnswerLine(XWPFDocument document, String text, boolean isLast) {
        XWPFParagraph paragraph = document.createParagraph();
        paragraph.setAlignment(ParagraphAlignment.LEFT);
        paragraph.setIndentationLeft(360);
        paragraph.setSpacingBefore(0);
        paragraph.setSpacingAfter(isLast ? 200 : 0);

        XWPFRun run = paragraph.createRun();
        run.setText(ANSWER_PREFIX + text);
        run.setBold(true);
        run.setFontSize(11);
    }

    private void writeFreeTextAnswer(XWPFDocument document, String text) {
        XWPFParagraph paragraph = document.createParagraph();
        paragraph.setAlignment(ParagraphAlignment.LEFT);
        paragraph.setIndentationLeft(360);
        paragraph.setSpacingAfter(200);

        XWPFRun run = paragraph.createRun();
        run.setText(text);
        run.setBold(true);
        run.setFontSize(11);
    }

    private void addEmptyLine(XWPFDocument document) {
        XWPFParagraph empty = document.createParagraph();
        XWPFRun run = empty.createRun();
        run.setText("");
        run.setFontSize(6);
    }

    // -------------------------------------------------------------------------
    // Header
    // -------------------------------------------------------------------------

    private void createHeader(XWPFDocument document, ChildDto child, FormDto form) {
        DepartmentDto department = child.getDepartment();
        CTSectPr sectPr = document.getDocument().getBody().isSetSectPr()
                ? document.getDocument().getBody().getSectPr()
                : document.getDocument().getBody().addNewSectPr();

        XWPFHeaderFooterPolicy headerFooterPolicy = new XWPFHeaderFooterPolicy(document, sectPr);
        XWPFHeader header = headerFooterPolicy.createHeader(XWPFHeaderFooterPolicy.DEFAULT);

        // Remove the default empty paragraph created by createHeader
        while (!header.getParagraphs().isEmpty()) {
            header.removeParagraph(header.getParagraphs().getFirst());
        }

        // Create a 1-row, 3-column table for left logo / center text / right logo
        XWPFTable table = header.createTable(1, 3);
        table.setWidth(TABLE_WIDTH_FULL);

        // Remove table borders for a clean look
        CTTblPr tblPr = table.getCTTbl().getTblPr();
        CTTblBorders borders = tblPr.isSetTblBorders() ? tblPr.getTblBorders() : tblPr.addNewTblBorders();
        borders.addNewTop().setVal(STBorder.NONE);
        borders.addNewBottom().setVal(STBorder.NONE);
        borders.addNewLeft().setVal(STBorder.NONE);
        borders.addNewRight().setVal(STBorder.NONE);
        borders.addNewInsideH().setVal(STBorder.NONE);
        borders.addNewInsideV().setVal(STBorder.NONE);

        XWPFTableRow row = table.getRow(0);

        // Left cell – left logo
        XWPFTableCell leftCell = row.getCell(0);
        setCellWidth(leftCell, 3000);
        setCellAlignment(leftCell, ParagraphAlignment.LEFT);
        addLogoToCell(leftCell, LOGO_DEPT_PREFIX + department.getCode() + LOGO_DEPT_SUFFIX);

        // Center cell – text
        XWPFTableCell centerCell = row.getCell(1);
        setCellWidth(centerCell, 4000);
        setCellAlignment(centerCell, ParagraphAlignment.CENTER);
        XWPFParagraph centerPara = centerCell.getParagraphs().getFirst();
        centerPara.setAlignment(ParagraphAlignment.CENTER);
        setCellVerticalAlignment(centerCell);
        XWPFRun centerRun = centerPara.createRun();
        centerRun.setText(child.getPerson().getFirstAndLastName());
        centerRun.setFontSize(10);
        centerRun.setBold(true);
        if (form != null && form.getTitle() != null) {
            XWPFRun motifRun = centerPara.createRun();
            motifRun.addBreak();
            motifRun.setText(form.getTitle());
            motifRun.setFontSize(10);
            motifRun.setBold(false);
        }

        // Right cell – right logo
        XWPFTableCell rightCell = row.getCell(2);
        setCellWidth(rightCell, 3000);
        setCellAlignment(rightCell, ParagraphAlignment.RIGHT);
        addLogoToCell(rightCell, footerRightLogoName);
    }

    private void addLogoToCell(XWPFTableCell cell, String logoName) {
        if (logoName == null || logoName.isBlank()) {
            return;
        }
        try {
            XWPFParagraph para = cell.getParagraphs().getFirst();
            XWPFRun run = para.createRun();
            int imageType = getImageType(logoName);

            try (InputStream is = new ClassPathResource(LOGO_FOLDER + logoName).getInputStream()) {
                run.addPicture(is, imageType, logoName,
                        Units.toEMU(60), Units.toEMU(40));
            }
        } catch (Exception e) {
            log.warn("Could not load header logo from path '{}': {}", logoName, e.getMessage());
        }
    }

    private void setCellWidth(XWPFTableCell cell, int width) {
        CTTcPr tcPr = cell.getCTTc().isSetTcPr() ? cell.getCTTc().getTcPr() : cell.getCTTc().addNewTcPr();
        CTTblWidth tcWidth = tcPr.isSetTcW() ? tcPr.getTcW() : tcPr.addNewTcW();
        tcWidth.setW(BigInteger.valueOf(width));
        tcWidth.setType(STTblWidth.DXA);
    }

    private void setCellAlignment(XWPFTableCell cell, ParagraphAlignment alignment) {
        XWPFParagraph para = cell.getParagraphs().getFirst();
        para.setAlignment(alignment);
    }

    private void setCellVerticalAlignment(XWPFTableCell cell) {
        CTTcPr tcPr = cell.getCTTc().isSetTcPr() ? cell.getCTTc().getTcPr() : cell.getCTTc().addNewTcPr();
        CTVerticalJc vAlign = tcPr.isSetVAlign() ? tcPr.getVAlign() : tcPr.addNewVAlign();
        vAlign.setVal(STVerticalJc.CENTER);
    }

    private int getImageType(String path) {
        String lower = path.toLowerCase();
        if (lower.endsWith(EXT_PNG)) return Document.PICTURE_TYPE_PNG;
        if (lower.endsWith(EXT_JPG) || lower.endsWith(EXT_JPEG)) return Document.PICTURE_TYPE_JPEG;
        if (lower.endsWith(EXT_GIF)) return Document.PICTURE_TYPE_GIF;
        if (lower.endsWith(EXT_BMP)) return Document.PICTURE_TYPE_BMP;
        return Document.PICTURE_TYPE_PNG;
    }

    // -------------------------------------------------------------------------
    // Footer
    // -------------------------------------------------------------------------

    private void createFooter(XWPFDocument document, ChildDto child) {
        CTSectPr sectPr = document.getDocument().getBody().isSetSectPr()
                ? document.getDocument().getBody().getSectPr()
                : document.getDocument().getBody().addNewSectPr();

        XWPFHeaderFooterPolicy headerFooterPolicy = new XWPFHeaderFooterPolicy(document, sectPr);
        XWPFFooter footer = headerFooterPolicy.createFooter(XWPFHeaderFooterPolicy.DEFAULT);

        // Remove the default empty paragraph created by createFooter
        while (!footer.getParagraphs().isEmpty()) {
            footer.removeParagraph(footer.getParagraphs().getFirst());
        }

        // Create a 1-row, 3-column table for left text / center text / right logo
        XWPFTable table = footer.createTable(1, 3);
        table.setWidth(TABLE_WIDTH_FULL);

        // Remove table borders for a clean look
        CTTblPr tblPr = table.getCTTbl().getTblPr();
        CTTblBorders borders = tblPr.isSetTblBorders() ? tblPr.getTblBorders() : tblPr.addNewTblBorders();
        borders.addNewTop().setVal(STBorder.NONE);
        borders.addNewBottom().setVal(STBorder.NONE);
        borders.addNewLeft().setVal(STBorder.NONE);
        borders.addNewRight().setVal(STBorder.NONE);
        borders.addNewInsideH().setVal(STBorder.NONE);
        borders.addNewInsideV().setVal(STBorder.NONE);

        XWPFTableRow row = table.getRow(0);

        // Left cell – left text
        XWPFTableCell leftCell = row.getCell(0);
        setCellWidth(leftCell, 3000);
        setCellVerticalAlignment(leftCell);
        XWPFParagraph leftPara = leftCell.getParagraphs().getFirst();
        leftPara.setAlignment(ParagraphAlignment.LEFT);
        XWPFRun leftRun = leftPara.createRun();
        leftRun.setText(child.getPerson().getFirstAndLastName());
        leftRun.setFontSize(9);
        leftRun.setItalic(true);

        // Center cell – center text
        XWPFTableCell centerCell = row.getCell(1);
        setCellWidth(centerCell, 4000);
        setCellVerticalAlignment(centerCell);
        XWPFParagraph centerPara = centerCell.getParagraphs().getFirst();
        centerPara.setAlignment(ParagraphAlignment.CENTER);
        XWPFRun centerRun = centerPara.createRun();
        centerRun.setText(FOOTER_DEPARTMENT_PREFIX + child.getDepartment().getName());
        centerRun.setFontSize(9);
        centerRun.setItalic(true);

        // Right cell – right logo
        XWPFTableCell rightCell = row.getCell(2);
        setCellWidth(rightCell, 3000);
        setCellAlignment(rightCell, ParagraphAlignment.RIGHT);
        addLogoToCell(rightCell, footerRightLogoName);
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    /**
     * Registers a native Word bullet-list numbering definition and returns its numId.
     */
    private BigInteger createBulletNumbering(XWPFDocument document) {
        XWPFNumbering numbering = document.createNumbering();

        // Abstract numbering definition
        CTAbstractNum ctAbstractNum = CTAbstractNum.Factory.newInstance();
        ctAbstractNum.setAbstractNumId(BigInteger.ZERO);
        CTLvl lvl = ctAbstractNum.addNewLvl();
        lvl.setIlvl(BigInteger.ZERO);
        lvl.addNewNumFmt().setVal(STNumberFormat.BULLET);
        lvl.addNewLvlText().setVal(BULLET_CHAR);
        lvl.addNewStart().setVal(BigInteger.ONE);
        CTInd ind = lvl.addNewPPr().addNewInd();
        ind.setLeft(BigInteger.valueOf(360));
        ind.setHanging(BigInteger.valueOf(360));

        XWPFAbstractNum abstractNum = new XWPFAbstractNum(ctAbstractNum);
        BigInteger abstractNumId = numbering.addAbstractNum(abstractNum);
        return numbering.addNum(abstractNumId);
    }

    private Map<Long, List<CommentaryDto>> buildCommentsBySheetMap(List<CommentaryDto> comments) {
        if (comments == null) return Collections.emptyMap();
        return comments.stream()
                .filter(c -> c != null && c.getThematicSheetId() != null)
                .collect(Collectors.groupingBy(CommentaryDto::getThematicSheetId));
    }

    /**
     * Attaches a native Word comment (annotation) to the given paragraph.
     */
    private void addWordComment(XWPFDocument document, XWPFParagraph paragraph, CommentaryDto comment,
                                AtomicInteger commentIdSeq) {
        try {
            XWPFComments comments = document.createComments();
            CTComments ctComments = comments.getCtComments();

            // Create comment entry
            CTComment ctComment = ctComments.addNewComment();
            int commentId = commentIdSeq.getAndIncrement();
            ctComment.setId(BigInteger.valueOf(commentId));

            ProfessionalDto author = comment.getAuthor();
            if (author != null && author.getPerson() != null) {
                ctComment.setAuthor(author.getPerson().getFirstAndLastName());
            }
            if (comment.getCreatedDate() != null) {
                Calendar cal = Calendar.getInstance();
                cal.setTimeInMillis(comment.getCreatedDate().toEpochMilli());
                ctComment.setDate(cal);
            }

            // Add comment text content
            CTP commentPara = ctComment.addNewP();
            CTR commentRun = commentPara.addNewR();
            commentRun.addNewT().setStringValue(comment.getCommentary());

            // Wrap the title paragraph run with comment range marks
            CTP ctp = paragraph.getCTP();

            // commentRangeStart – inserted before the first run
            CTMarkupRange rangeStart = CTMarkupRange.Factory.newInstance();
            rangeStart.setId(BigInteger.valueOf(commentId));

            // commentRangeEnd – appended after the last run
            CTMarkupRange rangeEnd = CTMarkupRange.Factory.newInstance();
            rangeEnd.setId(BigInteger.valueOf(commentId));

            // commentReference run – appended at the end
            CTR refRun = CTR.Factory.newInstance();
            CTMarkup ref = refRun.addNewCommentReference();
            ref.setId(BigInteger.valueOf(commentId));

            // Insert into the paragraph XML
            ctp.addNewCommentRangeStart().setId(BigInteger.valueOf(commentId));
            ctp.addNewCommentRangeEnd().setId(BigInteger.valueOf(commentId));
            XWPFRun refRunWrapped = paragraph.createRun();
            refRunWrapped.getCTR().addNewCommentReference().setId(BigInteger.valueOf(commentId));

        } catch (Exception e) {
            log.warn("Could not attach Word comment to paragraph: {}", e.getMessage());
        }
    }

    private boolean hasChoiceAnswers(QuestionDto question) {
        return question.getAnswers() != null && !question.getAnswers().isEmpty();
    }

    private Map<Long, Set<Long>> buildChosenAnswersMap(AnswerFormDto answerForm) {
        if (answerForm == null || answerForm.getAnswers() == null) {
            return Collections.emptyMap();
        }
        return answerForm.getAnswers().stream()
                .filter(qa -> qa != null && qa.getQuestionId() != null && qa.getAnswersId() != null)
                .collect(Collectors.toMap(
                        QuestionAnswersDto::getQuestionId,
                        qa -> Arrays.stream(qa.getAnswersId()).collect(Collectors.toSet()),
                        (a, b) -> { a.addAll(b); return a; }
                ));
    }

    private Map<Long, String> buildFreeTextAnswersMap(AnswerFormDto answerForm) {
        if (answerForm == null || answerForm.getAnswers() == null) {
            return Collections.emptyMap();
        }
        return answerForm.getAnswers().stream()
                .filter(qa -> qa != null && qa.getQuestionId() != null && qa.getAnswerText() != null)
                .collect(Collectors.toMap(
                        QuestionAnswersDto::getQuestionId,
                        QuestionAnswersDto::getAnswerText,
                        (existing, duplicate) -> existing
                ));
    }
}
