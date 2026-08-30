package com.acmgrade.web.imports;

import com.acmgrade.web.imports.dto.ImportPreviewResponse;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;

@Component
public class ImportSessionStore {

    private final Map<String, ImportSession> sessions = new ConcurrentHashMap<>();

    public void put(String token, ImportSession session) {
        sessions.put(token, session);
    }

    public ImportSession get(String token) {
        return sessions.get(token);
    }

    public ImportSession remove(String token) {
        return sessions.remove(token);
    }

    public record ImportSession(
            String type,
            List<Map<String, String>> rows,
            ImportPreviewResponse previewResponse) {
    }
}
