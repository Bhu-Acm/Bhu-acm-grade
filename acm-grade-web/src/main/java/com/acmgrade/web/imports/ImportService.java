package com.acmgrade.web.imports;

import com.acmgrade.web.imports.dto.ImportConfirmResponse;
import com.acmgrade.web.imports.dto.ImportPreviewResponse;
import org.springframework.web.multipart.MultipartFile;

public interface ImportService {

    ImportPreviewResponse preview(String type, MultipartFile file);

    ImportConfirmResponse confirm(String type, String previewToken);

    byte[] template(String type);

    String fileName(String type);
}
