package com.acmgrade.web.sync;

import java.util.List;

public record NowcoderUserRecordsResult(
        String userKey,
        List<NowcoderPaperRecord> records,
        String rawJson) {
}
