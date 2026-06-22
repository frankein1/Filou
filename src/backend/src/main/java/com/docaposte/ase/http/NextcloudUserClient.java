// SPDX-FileCopyrightText: 2025 La Manufacture
// SPDX-FileContributor: La Manufacture
//
// SPDX-License-Identifier: AGPL-3.0-only

package com.docaposte.ase.http;

import java.util.Optional;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "nextcloud-user", url = "${app.nextcloud.url}", configuration = NextcloudUserConfiguration.class, dismiss404 = true)
public interface NextcloudUserClient {

    @GetMapping("core/preview?fileId={fileId}&x={width}&y={height}")
    Optional<byte[]> filePreview(@PathVariable("fileId") String fileId, @PathVariable("width") int width, @PathVariable("height") int height);

    @GetMapping("ocs/v2.php/apps/files_sharing/api/v1/sharees")
    Optional<String> searchAttendee(
            @RequestParam("format") String format,
            @RequestParam("search") String search,
            @RequestParam("perPage") int perPage,
            @RequestParam("itemType") String itemType
    );

}
