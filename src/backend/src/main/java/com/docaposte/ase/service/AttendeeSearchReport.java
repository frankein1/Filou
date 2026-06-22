// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.service;


import com.github.sardine.model.Multistatus;
import com.github.sardine.report.SardineReport;

public class AttendeeSearchReport extends SardineReport<Multistatus> {
    private final String xmlBody;
    public AttendeeSearchReport() {
        xmlBody = "<x0:principal-property-search xmlns:x0=\"DAV:\" test=\"anyof\">\n" +
                "  <x0:property-search>\n" +
                "    <x0:prop>\n" +
                "      <x0:displayname/>\n" +
                "      <x2:email-address xmlns:x2=\"http://sabredav.org/ns\"/>\n" +
                "    </x0:prop>\n" +
                "    <x0:match>h</x0:match>\n" +
                "  </x0:property-search>\n" +
                "  <x0:prop>\n" +
                "    <x0:displayname/>\n" +
                "    <x2:email-address xmlns:x2=\"http://sabredav.org/ns\"/>\n" +
                "  </x0:prop>\n" +
                "</x0:principal-property-search>\n";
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
        return null;
    }
}
