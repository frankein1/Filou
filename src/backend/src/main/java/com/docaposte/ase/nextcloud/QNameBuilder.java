// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.nextcloud;

import javax.xml.namespace.QName;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class QNameBuilder {

    private QNameBuilder(){
        // pirvate constructor to avoid instanciation
    }

    private static final String NEXTCLOUD_NAMESPACE = "http://nextcloud.com/ns";
    private static final String CALDAV = "urn:ietf:params:xml:ns:caldav";

    public static Set<QName> buildEnvUser() {
        // Map pour stocker les espaces de noms et leurs préfixes
        Map<String, String> namespaces = new HashMap<>();
        namespaces.put("DAV:", "x0");
        namespaces.put(CALDAV, "x1");
        namespaces.put("http://sabredav.org/ns", "x2");
        namespaces.put(NEXTCLOUD_NAMESPACE, "x3");

        // Création des QNames pour les éléments
        QName propfind = new QName("DAV:", "propfind", "x0");
        QName prop = new QName("DAV:", "prop", "x0");
        QName displayname = new QName("DAV:", "displayname", "x0");
        QName calendarUserType = new QName(CALDAV, "calendar-user-type", "x1");
        QName calendarUserAddressSet = new QName(CALDAV, "calendar-user-address-set", "x1");
        QName principalURL = new QName("DAV:", "principal-URL", "x0");
        QName alternateURISet = new QName("DAV:", "alternate-URI-set", "x0");
        QName emailAddress = new QName("http://sabredav.org/ns", "email-address", "x2");
        QName language = new QName(NEXTCLOUD_NAMESPACE, "language", "x3");
        QName calendarHomeSet = new QName(CALDAV, "calendar-home-set", "x1");
        QName scheduleInboxURL = new QName(CALDAV, "schedule-inbox-URL", "x1");
        QName scheduleOutboxURL = new QName(CALDAV, "schedule-outbox-URL", "x1");
        QName scheduleDefaultCalendarURL = new QName(CALDAV, "schedule-default-calendar-URL", "x1");
        QName resourceType = new QName(NEXTCLOUD_NAMESPACE, "resource-type", "x3");
        QName resourceVehicleType = new QName(NEXTCLOUD_NAMESPACE, "resource-vehicle-type", "x3");
        QName resourceVehicleMake = new QName(NEXTCLOUD_NAMESPACE, "resource-vehicle-make", "x3");
        QName resourceVehicleModel = new QName(NEXTCLOUD_NAMESPACE, "resource-vehicle-model", "x3");
        QName resourceVehicleIsElectric = new QName(NEXTCLOUD_NAMESPACE, "resource-vehicle-is-electric", "x3");
        QName resourceVehicleRange = new QName(NEXTCLOUD_NAMESPACE, "resource-vehicle-range", "x3");
        QName resourceVehicleSeatingCapacity = new QName(NEXTCLOUD_NAMESPACE, "resource-vehicle-seating-capacity", "x3");
        QName resourceContactPerson = new QName(NEXTCLOUD_NAMESPACE, "resource-contact-person", "x3");
        QName resourceContactPersonVCard = new QName(NEXTCLOUD_NAMESPACE, "resource-contact-person-vcard", "x3");
        QName roomType = new QName(NEXTCLOUD_NAMESPACE, "room-type", "x3");
        QName roomSeatingCapacity = new QName(NEXTCLOUD_NAMESPACE, "room-seating-capacity", "x3");
        QName roomBuildingAddress = new QName(NEXTCLOUD_NAMESPACE, "room-building-address", "x3");
        QName roomBuildingStory = new QName(NEXTCLOUD_NAMESPACE, "room-building-story", "x3");
        QName roomBuildingRoomNumber = new QName(NEXTCLOUD_NAMESPACE, "room-building-room-number", "x3");
        QName roomFeatures = new QName(NEXTCLOUD_NAMESPACE, "room-features", "x3");
        QName principalCollectionSet = new QName("DAV:", "principal-collection-set", "x0");
        QName supportedReportSet = new QName("DAV:", "supported-report-set", "x0");

        return Set.of(propfind, prop, displayname, calendarUserType, calendarUserAddressSet,
                principalURL, alternateURISet, emailAddress, language, calendarHomeSet,
                scheduleInboxURL, scheduleOutboxURL, scheduleDefaultCalendarURL, resourceType,
                resourceVehicleType, resourceVehicleMake, resourceVehicleModel, resourceVehicleIsElectric,
                resourceVehicleRange, resourceVehicleSeatingCapacity, resourceContactPerson, resourceContactPersonVCard,
                roomType, roomSeatingCapacity, roomBuildingAddress, roomBuildingStory,
                roomBuildingRoomNumber, roomFeatures, principalCollectionSet, supportedReportSet);
    }
}
