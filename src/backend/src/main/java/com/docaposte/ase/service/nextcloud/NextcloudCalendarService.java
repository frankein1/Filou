// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.service.nextcloud;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.StringReader;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.text.ParseException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import javax.xml.namespace.QName;

import com.docaposte.ase.dto.agenda.*;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.stereotype.Service;

import com.docaposte.ase.config.security.SecurityContext;
import com.docaposte.ase.dto.ChildUserProjection;
import com.docaposte.ase.dto.EventHomeDto;
import com.docaposte.ase.enums.AgendaCategory;
import com.docaposte.ase.http.NextcloudAdminClient;
import com.docaposte.ase.http.NextcloudUserClient;
import com.docaposte.ase.nextcloud.NextcloudChildContext;
import com.docaposte.ase.repository.UserRepository;
import com.docaposte.ase.service.CalendarQueryReport;
import com.docaposte.ase.service.UserService;
import com.docaposte.ase.util.IcalUtils;
import com.docaposte.ase.util.NextcloudUtils;
import com.github.sardine.DavResource;
import com.github.sardine.Sardine;
import com.github.sardine.model.Multistatus;
import com.github.sardine.model.Propstat;
import com.github.sardine.model.Response;

import lombok.extern.slf4j.Slf4j;
import net.fortuna.ical4j.data.CalendarBuilder;
import net.fortuna.ical4j.data.ParserException;
import net.fortuna.ical4j.model.Calendar;
import net.fortuna.ical4j.model.Property;
import net.fortuna.ical4j.model.PropertyList;
import net.fortuna.ical4j.model.component.CalendarComponent;
import net.fortuna.ical4j.model.component.VEvent;
import net.fortuna.ical4j.model.parameter.Cn;
import net.fortuna.ical4j.model.parameter.CuType;
import net.fortuna.ical4j.model.parameter.Language;
import net.fortuna.ical4j.model.parameter.PartStat;
import net.fortuna.ical4j.model.parameter.Role;
import net.fortuna.ical4j.model.parameter.Rsvp;
import net.fortuna.ical4j.model.property.Attendee;
import net.fortuna.ical4j.model.property.Categories;
import net.fortuna.ical4j.model.property.Description;
import net.fortuna.ical4j.model.property.Location;
import net.fortuna.ical4j.model.property.Organizer;
import net.fortuna.ical4j.model.property.ProdId;
import net.fortuna.ical4j.model.property.Url;
import net.fortuna.ical4j.model.property.immutable.ImmutableCalScale;
import net.fortuna.ical4j.model.property.immutable.ImmutableVersion;
import net.fortuna.ical4j.util.RandomUidGenerator;
import net.fortuna.ical4j.util.UidGenerator;

@Service
@Slf4j
public class NextcloudCalendarService extends NextcloudAbstractService {

    private static final String AGENDA_URL = "/remote.php/dav/calendars/";
    private final NextcloudUserClient nextcloudUserClient;
    private final UserService userService;

    public NextcloudCalendarService(
            NextcloudAdminClient nextcloudClient,
            UserRepository userRepository,
            UserService userService,
            NextcloudUserClient nextcloudUserClient) {
        super(nextcloudClient, userRepository);
        this.nextcloudUserClient = nextcloudUserClient;
        this.userService = userService;
    }

    /**
     * Get all events from an agenda between two dates
     *
     * @param agendaName is the name of the agenda
     * @param startdate  in millis to avoid timezone issues
     * @param enddate    in millis to avoid timezone issues
     * @return a list of SimpleAgendaDto
     * @throws IOException
     * @throws ParserException
     */
    public List<AgendaEventDto> getAllEventFromAgendaName(
            String agendaName, String startdate, String enddate,
            NextcloudChildContext context) throws IOException {
        Sardine sardine = getSardine(context);

        //convert millis to ISO date
        String startIso = IcalUtils.getISODateFromMillis(startdate);
        String endIso = enddate != null ? IcalUtils.getISODateFromMillis(enddate) : null;

        //get all events from the agendanextcloud agenda
        List<String> icals = fetchIcalEvents(sardine, agendaName, startIso, endIso, context);

        //convert icals to SimpleAgendaDto and return them
        return icals.stream()
                .map(ical -> parseIcalToDto(ical, context.getChild().getNextcloudGroup()))
                .filter(Objects::nonNull) // Exclut les événements annulés ou non pertinents
                .collect(Collectors.toList());
    }

    /**
     * Fetch iCal events from a Nextcloud agenda
     *
     * @param sardine
     * @param agendaName
     * @param startIso
     * @param endIso
     * @param context
     * @return a list of iCal events
     * @throws IOException
     */
    private List<String> fetchIcalEvents(Sardine sardine, String agendaName,
                                         String startIso, String endIso, NextcloudChildContext context) throws IOException {
        CalendarQueryReport report = new CalendarQueryReport(startIso, endIso);
        Multistatus multipleStatus = sardine.report(
                nextcloudUrl + AGENDA_URL + context.getUser().getNextcloudId() + "/" + agendaName,
                1, report
        );

        List<String> icals = new ArrayList<>();
        for (Response response : multipleStatus.getResponse()) {
            for (Propstat propstat : response.getPropstat()) {
                String ical = extractIcal(propstat);
                if (ical != null) {
                    icals.add(IcalUtils.formatICal(NextcloudUtils.cleanIcal(ical)));
                }
            }
        }
        return icals;
    }

    // Méthode pour extraire un iCalendar brut depuis un Propstat
    private String extractIcal(Propstat propstat) {
        return propstat.getProp().getAny().getFirst().getFirstChild().toString();
    }

    /**
     * Parse an iCal event to a SimpleAgendaDto
     *
     * @param ical
     * @param nextcloudGroup
     * @return
     */
    private AgendaEventDto parseIcalToDto(String ical, String nextcloudGroup) {
        try (StringReader sin = new StringReader(ical)) {
            Calendar calendar = new CalendarBuilder().build(sin);
            // Build a CalendarComponent to simplify the reading of the iCal
            CalendarComponent vevent = calendar.getComponents().stream()
                    .filter(c -> c.getName().equals("VEVENT"))
                    .findFirst()
                    .orElse(null);
            if (vevent == null) return null;

            // Check if the event is related to the child (category should contain the child identifier)
            if (vevent.getProperty("CATEGORIES").isEmpty()) return null;
            List<String> categoriesStr = IcalUtils.getAllCategoriesStr(vevent.getProperty("CATEGORIES").get().toString());

            if (!categoriesStr.contains(nextcloudGroup)) return null;
            //if the event is related to the child, remove the child identifier from the categories to get only real categories
            categoriesStr.remove(nextcloudGroup);

            List<AgendaCategory> categoriesENUM = categoriesStr.stream()
                    .map(IcalUtils::strToAgendaCategory)
                    .collect(Collectors.toList());

            // get all event propreties
            String summary = getPropertyValue(vevent, "SUMMARY");
            String description = getPropertyValue(vevent, "DESCRIPTION");
            String dtstart = IcalUtils.convertNextCloudFormatToISO(getPropertyValue(vevent, "DTSTART"));
            String dtend = IcalUtils.convertNextCloudFormatToISO(getPropertyValue(vevent, "DTEND"));
            String location = IcalUtils.cleanLocation(getPropertyValue(vevent, "LOCATION"));
            String repeatRule = IcalUtils.removeStrSepartor(getPropertyValue(vevent, "RRule"));
            String status = IcalUtils.removeStrSepartor(getPropertyValue(vevent, "STATUS"));
            String uuid = IcalUtils.removeStrSepartor(getPropertyValue(vevent, "UID"));
            String url = IcalUtils.removeStrSepartor(getPropertyValue(vevent, "URL"));

            // Ignorer les événements annulés
            if ("CANCELLED".equals(status)) return null;

            return new AgendaEventDto(
                    summary,
                    description,
                    IcalUtils.getDateDtoFromISO(dtstart),
                    IcalUtils.getDateDtoFromISO(dtend),
                    location,
                    IcalUtils.extractParticipants(vevent),
                    IcalUtils.isAllDayEvent(dtstart, dtend),
                    categoriesENUM,
                    repeatRule,
                    IcalUtils.getShowableRecurrenceRule(repeatRule),
                    uuid,
                    url
            );
        } catch (Exception e) {
            log.error("Error parsing iCal event", e);
            return null;
        }
    }

    /**
     * Get the value of a property from a CalendarComponent
     *
     * @param component    is the CalendarComponent
     * @param propertyName is the name of the property (SUMMARY, DESCRIPTION, DTSTART, DTEND, LOCATION, RRule, STATUS)
     * @return the value of the property
     */
    private String getPropertyValue(CalendarComponent component, String propertyName) {
        String value = component.getProperty(propertyName).map(Property::toString).orElse(null);
        //Remove the property name from the beginning of the value
        if (value != null) {
            value = value.substring(value.indexOf(':') + 1);
        }
        return value;
    }

    public List<AgendaInfoDto> getAllAgenda(NextcloudChildContext nextcloudContext) throws IOException {
        Sardine sardine = getSardine(nextcloudContext);
        QName displayNameQName = new QName("DAV:", "displayname", "x0");

        List<DavResource> docs = sardine.list(
                nextcloudUrl + AGENDA_URL + nextcloudContext.getUser().getNextcloudId() + "/",
                1,
                Set.of(displayNameQName)
        );

        ArrayList<AgendaInfoDto> agendas = new ArrayList<>();
        AgendaInfoDto personnalAgenda = null;

        for (DavResource doc : docs) {
            if (doc.getDisplayName() != null) {
                AgendaInfoDto agenda = new AgendaInfoDto(doc.getDisplayName(), doc.getName());
                if ("personal".equals(agenda.getName())) {
                    personnalAgenda = agenda;
                } else {
                    agendas.add(agenda);
                }
            }
        }

        if (personnalAgenda != null) {
            agendas.addFirst(personnalAgenda);
        }

        return agendas;
    }

    public Boolean createEvent(NextcloudChildContext context, EditEventDto event) throws IOException {
        log.info("Creation of event asked");
        net.fortuna.ical4j.model.Calendar cal = new net.fortuna.ical4j.model.Calendar();
        createEventFromUIEvent(cal, event, context.getChild().getNextcloudGroup());
        String icalToSend = cal.toString();

        if (cal.getComponents().getFirst().getUid().isEmpty()) {
            throw new IOException();
        }

        Sardine sardine = getSardine(context);

        String url = nextcloudUrl + AGENDA_URL + context.getUser().getNextcloudId() + "/personal/" + cal.getComponents().getFirst().getUid().get().getValue();
        // Convertir la chaîne en flux de données (InputStream)
        ByteArrayInputStream inputStream = new ByteArrayInputStream(icalToSend.getBytes(StandardCharsets.UTF_8));
        sardine.put(url, inputStream);
        return true;
    }

    private void createEventFromUIEvent(Calendar cal, EditEventDto createEventDto, String childId) {
        // Créer un nouvel objet Calendar
        java.util.Calendar calendarStart = java.util.Calendar.getInstance();
        java.util.Calendar calendarEnd = java.util.Calendar.getInstance();

        AgendaEventDto event = createEventDto.getEvent();

        PropertyList calendarProperties = new PropertyList();
        calendarProperties.add(new ProdId("-//MyApp//iCal4j 1.0//EN"));
        calendarProperties.add(ImmutableVersion.VERSION_2_0);
        calendarProperties.add(ImmutableCalScale.GREGORIAN);

        List<String> recipients = new ArrayList<>();
        createEventDto.setRecipients(recipients);

        List<String> recipientsName = new ArrayList<>();
        createEventDto.setRecipientsName(recipientsName);

        VEvent vevent = null;

        UidGenerator ug = new RandomUidGenerator();
        if (Boolean.TRUE.equals(event.getEventAllDay())) {
            calendarStart.set(java.util.Calendar.MONTH, event.getEventStartDate().getMonth() - 1);
            calendarStart.set(java.util.Calendar.DAY_OF_MONTH, event.getEventStartDate().getDay());

            //If enddate, set event normally
            if (event.getEventEndDate() != null) {
                calendarEnd.set(java.util.Calendar.MONTH, event.getEventEndDate().getMonth() - 1);
                calendarEnd.set(java.util.Calendar.DAY_OF_MONTH, event.getEventEndDate().getDay());
                vevent = new VEvent(convertToLocalDate(event.getEventStartDate()), convertToLocalDate(event.getEventEndDate()), event.getEventName());
            }
            //Otherwise, set event as only during the startingDay
            else {
                LocalDateTime endDate = convertToLocalDate(event.getEventStartDate());
                long millisEndDate = endDate.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli() + 86400000;
                LocalDateTime finalEndDate = Instant.ofEpochMilli(millisEndDate).atZone(ZoneId.systemDefault()).toLocalDateTime();
                vevent = new VEvent(convertToLocalDate(event.getEventStartDate()), finalEndDate, event.getEventName());
            }

        } else {
            calendarStart.set(java.util.Calendar.MONTH, event.getEventStartDate().getMonth() - 1);
            calendarStart.set(java.util.Calendar.DAY_OF_MONTH, event.getEventStartDate().getDay());

            //If enddate, set event normally
            if (event.getEventEndDate() != null) {
                calendarEnd.set(java.util.Calendar.MONTH, event.getEventEndDate().getMonth() - 1);
                calendarEnd.set(java.util.Calendar.DAY_OF_MONTH, event.getEventEndDate().getDay());
                vevent = new VEvent(convertToLocalDate(event.getEventStartDate()), convertToLocalDate(event.getEventEndDate()), event.getEventName());
            }
            //Otherwise, throw an exception
            else {
                throw new IllegalArgumentException("An EndDate is mandatory !");
            }
        }
        if (event.getEventDescription() != null) {
            vevent.add(new Description(event.getEventDescription()));
        }
        if (event.getEventLocation() != null) {
            vevent.add(new Location(event.getEventLocation()));
        }

        if (event.getEventUrl() != null) {
            vevent.add(new Url(URI.create(event.getEventUrl())));
        }

        String categories = childId;
        if (!event.getEventCategories().isEmpty()) {
            categories = categories.concat("," + event.getEventCategories().getFirst());
            vevent.add(new Categories(categories));
        }

        if (event.getEventAttendees() != null && !event.getEventAttendees().isEmpty()) {
            for (AttendeeDto attendeeDto : event.getEventAttendees()) {
                recipients.add(attendeeDto.getEmail());
                recipientsName.add(attendeeDto.getName());
                Attendee attendee = new Attendee(URI.create("mailto:" + attendeeDto.getEmail()));
                attendee.add(new Cn(attendeeDto.getName()));
                attendee.add(CuType.INDIVIDUAL);
                attendee.add(PartStat.NEEDS_ACTION);
                attendee.add(Role.REQ_PARTICIPANT);
                attendee.add(Rsvp.TRUE);
                attendee.add(new Language("fr"));
                vevent.add(attendee);
            }
            //create organiszer
            Organizer organizer = new Organizer(URI.create("mailto:" + SecurityContext.getUser().getPerson().getEmail()));
            vevent.add(organizer);
        }

        vevent.add(ug.generateUid());
        cal.add(vevent);
    }

    public LocalDateTime convertToLocalDate(DateDto dateDto) {
        // Créer un LocalDateTime à partir de DateDto
        return LocalDateTime.of(
                dateDto.getYear(),
                dateDto.getMonth(),
                dateDto.getDay(),
                dateDto.getHour(),
                dateDto.getMinute()
        );
    }

    public List<String> searchAttendees() throws IOException {
        Optional<String> response = nextcloudUserClient.searchAttendee("json", "", 100, "user");
        if (response.isEmpty()) {
            throw new IOException();
        }
        JSONObject json = new JSONObject(response.get());
        JSONArray jsonUsers = json.getJSONObject("ocs").getJSONObject("data").getJSONArray("users");
        if (jsonUsers.length() < 1) {
            return new ArrayList<>();
        } else {

            //get all users related to the child
            List<ChildUserProjection> childUserProjections = this.userService.getUsersRelatedToChild(SecurityContext.getChild().getChildId());

            // Filter users that are not related to the child by nextcloudId
            Iterator<Object> iterator = jsonUsers.iterator();
            while (iterator.hasNext()) {
                JSONObject user = (JSONObject) iterator.next();
                boolean isUserInSameGroup = false;

                for (ChildUserProjection childUserProjection : childUserProjections) {
                    String nextcloudIdInBase = childUserProjection.getNextcloudId();
                    String nextcloudIdInNextcloud = user.getJSONObject("value").getString("shareWith");
                    if (nextcloudIdInBase.equals(nextcloudIdInNextcloud)) {
                        isUserInSameGroup = true;
                        break;
                    }
                }

                if (!isUserInSameGroup) {
                    iterator.remove();
                }
            }


            ArrayList<String> attendees = new ArrayList<>();
            for (int i = 0; i < jsonUsers.length(); i++) {
                JSONObject user = jsonUsers.getJSONObject(i);
                attendees.add(user.getString("shareWithDisplayNameUnique") + "/" + user.getString("label"));
            }

            return attendees;
        }
    }

    public void deleteEvent(NextcloudChildContext context, String uid) throws IOException {
        log.info("Delete event asked");
        Sardine sardine = getSardine(context);
        String url = nextcloudUrl + AGENDA_URL + context.getUser().getNextcloudId() + "/personal/" + uid;
        sardine.delete(url);
    }

    public List<EventHomeDto> listLastTwoAppointment(NextcloudChildContext context) throws IOException {
        long dateMilli =  new Date().getTime();
        String dateMilliString = Long.toString(dateMilli);

        List<AgendaEventDto> allEvents = getAllEventFromAgendaName("personal", dateMilliString, null, context);
        allEvents = allEvents.stream()
                .map(event -> new AbstractMap.SimpleEntry<>(event, buildStartDate(event.getEventStartDate())))
                .sorted(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .toList();

        return allEvents.stream()
                .limit(2)
                .map(event -> EventHomeDto.builder()
                        .day(event.getEventStartDate().getDay())
                        .month(convertMonthNumberToName(event.getEventStartDate().getMonth()))
                        .eventDate("À " + event.getEventStartDate().getHour() + "h" +
                                (event.getEventStartDate().getMinute() == 0 ? "00" : event.getEventStartDate().getMinute()))
                        .title(event.getEventName())
                        .category(event.getEventCategories().getFirst().toString())
                        .build())
                .collect(Collectors.toList());
    }

    public LocalDate buildStartDate(DateDto dateDto) {
        return LocalDate.of(dateDto.getYear(), dateDto.getMonth(), dateDto.getDay());
    }

    public static String convertMonthNumberToName(int monthNumber) {
        LocalDate date = LocalDate.of(2023, monthNumber, 1); // Year and day are arbitrary
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMMM", Locale.FRENCH);
        return date.format(formatter);
    }
}
