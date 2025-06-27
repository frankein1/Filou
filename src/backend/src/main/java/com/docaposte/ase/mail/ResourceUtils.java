// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.mail;

import org.apache.commons.io.IOUtils;
import org.springframework.core.io.ClassPathResource;

import lombok.experimental.UtilityClass;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@UtilityClass
public class ResourceUtils {

    public static ResourceContent getResourceContent(String resourcePath) throws IOException {
        return new ResourceContent(IOUtils.toString(new ClassPathResource(resourcePath).getInputStream(), StandardCharsets.UTF_8));
    }
}
