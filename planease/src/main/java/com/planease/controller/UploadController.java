package com.planease.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.*;
import java.util.Set;
import java.util.UUID;

@Controller
@RequestMapping("/uploads")
public class UploadController {

    private static final Path UPLOAD_DIR = Path.of("src/main/resources/static/uploads");
    private static final Set<String> ALLOWED_EXT = Set.of("jpg","jpeg"); // JPEG בלבד

    @Value("${app.publicBaseUrl}")
    private String publicBaseUrl;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseBody
    public String upload(@RequestParam("file") MultipartFile file) throws Exception {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("No file uploaded");
        }

        // בדיקת תוכן: עדיף לפי Content-Type + סיומת
        String contentType = file.getContentType() == null ? "" : file.getContentType().toLowerCase();
        if (!contentType.equals("image/jpeg") && !contentType.equals("image/jpg")) {
            throw new IllegalArgumentException("Only JPEG files are allowed");
        }

        // בדיקת סיומת
        String originalName = StringUtils.cleanPath(file.getOriginalFilename());
        String ext = getExt(originalName);
        if (!ALLOWED_EXT.contains(ext)) {
            throw new IllegalArgumentException("Only .jpg/.jpeg are allowed");
        }

        // יצירת שם ייחודי
        Files.createDirectories(UPLOAD_DIR);
        String uniqueName = UUID.randomUUID().toString() + "." + ext;
        Path dest = UPLOAD_DIR.resolve(uniqueName);

        Files.copy(file.getInputStream(), dest, StandardCopyOption.REPLACE_EXISTING);

       
        String publicUrl = publicBaseUrl.replaceAll("/+$","") + "/uploads/" + uniqueName;
        return publicUrl;
    }

    private String getExt(String filename) {
        int dot = filename.lastIndexOf('.');
        return (dot >= 0 && dot < filename.length() - 1)
                ? filename.substring(dot + 1).toLowerCase()
                : "";
    }
}
