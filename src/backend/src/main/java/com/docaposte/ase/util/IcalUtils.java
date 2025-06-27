// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.util;

import com.docaposte.ase.dto.agenda.AttendeeDto;
import com.docaposte.ase.dto.agenda.DateDto;
import com.docaposte.ase.enums.AgendaCategory;
import com.docaposte.ase.enums.IcalProperties;
import com.docaposte.ase.service.RecurrenceRuleParser;
import net.fortuna.ical4j.model.Property;
import net.fortuna.ical4j.model.component.CalendarComponent;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;
import java.io.StringWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class IcalUtils {

    private IcalUtils() {
        // Private constructor to prevent instantiation
    }
    public static String removeProperty(IcalProperties properties,String key) {
        //Special case : Date property
        if(properties.equals(IcalProperties.DTSTART) || properties.equals(IcalProperties.DTEND)) {
            if(key.contains(properties.getValue() + ";TZID=")) {
                return key.substring(key.indexOf(":") + 1);
            }
            return key.replace(properties.getValue() + ";VALUE=DATE:", "");
        }
        //Ordinary case
        return key.replace(properties.getValue() + ":", "");
    }

    public static List<AttendeeDto> extractParticipants(CalendarComponent vevent) {
        List<AttendeeDto> attendeePart = new ArrayList<>();

        List<Property> attendeeProperties = vevent.getProperties("ATTENDEE");
        for(Property property : attendeeProperties){
            String mail = property.getValue().substring("mailto:".length());
            String name = property.getParameterList().get("CN").getLast().getValue();
            attendeePart.add(new AttendeeDto(mail, name));
        }
        return attendeePart;
    }

    private static String cleanICalContent(String content) {
        // Normaliser les lignes en supprimant les retours à la ligne précédés d'un espace ou d'un tiret
        return content.replaceAll("[\\s\\r\\n\\t]+", "");
    }

    public static String getISODateFromMillis(String str) {
        return new Date(Long.parseLong(str)).toInstant().toString();
    }

    /**
     *
     *
     * @param isoDate is the isoDate in this format : YYYY-MM-DDTHH:MM:SSZ
     * @return DateDto
     */
    public static DateDto getDateDtoFromISO(String isoDate) {
        DateDto dateDto = new DateDto();
        dateDto.setYear(Integer.parseInt(isoDate.substring(0, 4)));
        dateDto.setMonth(Integer.parseInt(isoDate.substring(5, 7)));
        dateDto.setDay(Integer.parseInt(isoDate.substring(8, 10)));
        dateDto.setHour(Integer.parseInt(isoDate.substring(11, 13)));
        dateDto.setMinute(Integer.parseInt(isoDate.substring(14, 16)));
        return dateDto;
    }

    /**
     * Nextcloud send date in a specific format, this method convert it to ISO format
     * Nextcloud format (after parser) :
     *  - AllDay event : YYYYMMDD
     *  - Not AllDay event : YYYYMMDDTHHMMSS
     * @param date
     * @return ISO format date : YYYY-MM-DDTHH:MM:SSZ
     */
    public static String convertNextCloudFormatToISO(String date) {
        //remove /r/n
        date = date.replace("\r\n", "");

        //allDay event
        if(date.length() == 8) {
            date = date.substring(0, 4) + "-" + date.substring(4, 6) + "-" + date.substring(6, 8);
            return date.concat("T00:00:00Z");
        }
        //20241022T110000
        else {
            date = date.substring(0, 4) +
                    "-" + date.substring(4, 6) + "-" + date.substring(6, 8) + "T" +
                    date.substring(9, 11) + ":" + date.substring(11, 13) + ":" + date.substring(13, 15);
            return date.concat("Z");
        }
    }

    public static String formatToCorrectISOFormat(String input) {
        // Nettoyage de l'entrée pour conserver uniquement les chiffres, 'T' et 'Z'
        String cleanedInput = input.replaceAll("[^\\dTZ]", "");

        // Regex pour extraire les composants de la date/heure
        Pattern pattern = Pattern.compile(
                "(\\d{4})(\\d{2})?(\\d{2})?T?(\\d{2})?(\\d{2})?(\\d{2})(\\d{3})?(\\.\\d+)?Z?");
        Matcher matcher = pattern.matcher(cleanedInput);

        if (!matcher.matches()) {
            return null;
        }

        // Extraction des différents composants, avec valeurs par défaut si non présents
        int year = Integer.parseInt(matcher.group(1));
        int month = matcher.group(2) != null ? Integer.parseInt(matcher.group(2)) : 1;
        int day = matcher.group(3) != null ? Integer.parseInt(matcher.group(3)) : 1;
        int hour = matcher.group(4) != null ? Integer.parseInt(matcher.group(4)) : 0;
        int minute = matcher.group(5) != null ? Integer.parseInt(matcher.group(5)) : 0;
        int second = matcher.group(6) != null ? Integer.parseInt(matcher.group(6)) : 0;

        try {
            // Création d'un objet LocalDateTime pour vérifier la validité de la date
            LocalDateTime dateTime = LocalDateTime.of(year, month, day, hour, minute, second);

            // Formatage au format ISO
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss'Z'");
            return dateTime.format(formatter);
        } catch (DateTimeParseException | IllegalArgumentException e) {
            // Si la date est invalide, on retourne null
            return null;
        }
    }
    public static String removeISOSeparator(String date) {
        return date.replace("-", "").replace(":", "");
    }

    public static boolean isAllDayEvent(String dtstart, String dtend) {
        return dtstart.substring(dtstart.indexOf('T')).equals("T00:00:00Z") && dtend.substring(dtend.indexOf('T')).equals("T00:00:00Z");
    }

    public static List<String> getAllCategoriesStr(String categories) {
        if(categories.isEmpty()){return new ArrayList<>();}
        categories = cleanICalContent(categories);
        ArrayList<String> categoriesList = new ArrayList<>();
        //REMOVE 'CATEGORIES:' at the beginning
        categories = categories.substring(categories.indexOf(":") + 1);
        String[] categoriesArray = categories.split(",");
        Collections.addAll(categoriesList, categoriesArray);
        return categoriesList;
    }

    public static AgendaCategory strToAgendaCategory(String category) {
        return AgendaCategory.valueOf(category);
    }

    public static String getShowableRecurrenceRule(String repeatRule) {
        return repeatRule != null ? RecurrenceRuleParser.parseRRule(repeatRule) : null;
    }

    public static String removeStrSepartor(String date) {
        return date != null ? date.replace("\r\n", "") : null;
    }

    //To format correctly ical -> Respect the RFC 5545 format

    private static final int MAX_LINE_LENGTH = 75;

    /**
     * Reformats an iCalendar string to conform to RFC 5545 folding rules.
     *
     * @param icalContent The raw iCalendar string.
     * @return A formatted iCalendar string with proper line folding.
     * @throws IOException If an error occurs during reading or writing.
     */
    public static String formatICal(String icalContent) throws IOException {
        StringReader stringReader = new StringReader(icalContent);
        BufferedReader bufferedReader = new BufferedReader(stringReader);
        StringWriter stringWriter = new StringWriter();

        String line;
        while ((line = bufferedReader.readLine()) != null) {
            // Fold lines longer than MAX_LINE_LENGTH
            if (line.length() > MAX_LINE_LENGTH) {
                foldLine(line, stringWriter);
            } else {
                stringWriter.write(line);
                stringWriter.write("\r\n");
            }
        }

        return stringWriter.toString();
    }

    /**
     * Folds a long line into multiple lines according to RFC 5545.
     *
     * @param line The line to fold.
     * @param writer The writer to output folded lines.
     * @throws IOException If an error occurs during writing.
     */
    private static void foldLine(String line, StringWriter writer) {
        int start = 0;
        while (start < line.length()) {
            int end = Math.min(start + MAX_LINE_LENGTH, line.length());
            String part = line.substring(start, end);

            if (start > 0) {
                writer.write(" "); // Indent continuation lines
            }
            writer.write(part);
            writer.write("\r\n");

            start = end;
        }
    }
    public static String cleanLocation(String location) {
        return location != null ? location.replace("\\", "") : null;
    }

}
