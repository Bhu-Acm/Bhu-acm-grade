package com.acmgrade.web.sync;

import org.springframework.stereotype.Component;

@Component
public class NowcoderAdapterImpl implements NowcoderAdapter {

    @Override
    public NowcoderSyncResult fetchStudent(String handle, String userId) {
        return new NowcoderSyncResult("{\"handle\":\"" + safe(handle) + "\",\"userId\":\"" + safe(userId) + "\",\"contests\":[]}");
    }

    private String safe(String value) {
        return value == null ? "" : value.replace("\"", "'");
    }
}
