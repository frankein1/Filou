// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.util;

import java.util.ArrayList;
import java.util.List;

import javax.xml.namespace.QName;

import org.w3c.dom.Element;

import com.docaposte.ase.dto.AclDto;
import com.docaposte.ase.enums.FilePermission;
import com.github.sardine.util.SardineUtil;

import lombok.experimental.UtilityClass;

@UtilityClass
public class NextcloudUtils {

    private static final String NAMESPACE = "http://nextcloud.org/ns";
    private static final String PREFIX = "nc";

    public static List<FilePermission> getPermissions(String permissionCode) {
        List<FilePermission> permissionsList = new ArrayList<>();
        for (FilePermission permission : FilePermission.values()) {
            for (String code : permission.getValue()) {
                if (permissionCode.contains(code)) {
                    permissionsList.add(permission);
                }
            }
        }
        return permissionsList;
    }

    public static String cleanIcal(String icalContext){
        if (icalContext.startsWith("[#text:")) {
            icalContext = icalContext.substring(8).trim(); // Retire les 8 premiers caractères (y compris l'espace)
        }
        if(icalContext.endsWith("]")){
            icalContext = icalContext.substring(0, icalContext.length() - 1);
        }
        return icalContext;
    }

    private static void addAclProperty(Element elt, String property, String content) {
        Element aclMappingType = SardineUtil.createElement(elt, new QName(NAMESPACE, property, PREFIX));
        aclMappingType.setTextContent(content);
        elt.appendChild(aclMappingType);
    }

    public static Element createAclListElement(List<AclDto> acls) {
        Element eltSet = SardineUtil.createElement(SardineUtil.createQNameWithDefaultNamespace("set"));

        Element eltProp = SardineUtil.createElement(eltSet, SardineUtil.createQNameWithDefaultNamespace("prop"));
        eltSet.appendChild(eltProp);

        Element eltAclList = SardineUtil.createElement(eltProp, new QName(NAMESPACE, "acl-list", PREFIX));
        eltProp.appendChild(eltAclList);
        acls.forEach(acl -> {
            Element aclElt = SardineUtil.createElement(eltAclList, new QName(NAMESPACE, "acl", PREFIX));
            eltAclList.appendChild(aclElt);
            addAclProperty(aclElt, "acl-mapping-type", acl.getType().getValue());
            addAclProperty(aclElt, "acl-mapping-id", acl.getGroupOrUser());
            addAclProperty(aclElt, "acl-permissions", acl.getPermission().getValue());
            addAclProperty(aclElt, "acl-mask", acl.getPermission().getMaskValue());
        });
        return eltAclList;
    }
}
