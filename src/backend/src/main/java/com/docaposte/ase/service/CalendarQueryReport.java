// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.service;

import com.docaposte.ase.util.IcalUtils;
import com.github.sardine.model.Multistatus;
import com.github.sardine.report.SardineReport;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class CalendarQueryReport extends SardineReport<Multistatus> {
    private final String xmlBody;

    public CalendarQueryReport(String startDate, String endDate) {
        startDate = startDate != null? IcalUtils.formatToCorrectISOFormat(startDate) : null;
        endDate = endDate != null? IcalUtils.formatToCorrectISOFormat(endDate) : null;

        startDate = startDate != null? IcalUtils.removeISOSeparator(startDate): null;
        endDate = endDate != null? IcalUtils.removeISOSeparator(endDate): null;

        log.debug("startdate req : {} ", startDate);
        log.debug("enddate req : {}", endDate);

        if(endDate == null){
            // Construit le corps de la requête XML en utilisant les dates passées en paramètres
            this.xmlBody = "<x1:calendar-query xmlns:x1=\"urn:ietf:params:xml:ns:caldav\">" +
                    "<x0:prop xmlns:x0=\"DAV:\"><x1:calendar-data/></x0:prop>" +
                    "<x1:filter>" +
                    "<x1:comp-filter name=\"VCALENDAR\">" +
                    "<x1:comp-filter name=\"VEVENT\">" +
                    "<x1:time-range start=\"" + startDate +  "\"/>" +
                    "</x1:comp-filter>" +
                    "</x1:comp-filter>" +
                    "</x1:filter>" +
                    "</x1:calendar-query>";
        }else {
            // Construit le corps de la requête XML en utilisant les dates passées en paramètres
            this.xmlBody = "<x1:calendar-query xmlns:x1=\"urn:ietf:params:xml:ns:caldav\">" +
                    "<x0:prop xmlns:x0=\"DAV:\"><x1:calendar-data/></x0:prop>" +
                    "<x1:filter>" +
                    "<x1:comp-filter name=\"VCALENDAR\">" +
                    "<x1:comp-filter name=\"VEVENT\">" +
                    "<x1:time-range start=\"" + startDate + "\" end=\"" + endDate + "\"/>" +
                    "</x1:comp-filter>" +
                    "</x1:comp-filter>" +
                    "</x1:filter>" +
                    "</x1:calendar-query>";
        }

    }

    @Override
    public String toXml() {
        // Renvoie le XML sous forme de chaîne de caractères
        return xmlBody;
    }

    @Override
    public Object toJaxb() {
        return null;
    }

    @Override
    public Multistatus fromMultistatus(Multistatus multistatus) {
        // Traite la réponse et renvoie l'objet Multistatus correspondant
        return multistatus;
    }
}
