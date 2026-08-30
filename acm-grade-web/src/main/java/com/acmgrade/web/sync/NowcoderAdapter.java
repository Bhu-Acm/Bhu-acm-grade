package com.acmgrade.web.sync;

public interface NowcoderAdapter {

    NowcoderUserRecordsResult fetchUserRecords(String userKey, Long startTimeMillis, Long endTimeMillis);

    NowcoderPaperRecord fetchPaperRecord(String userKey, Long paperId);
}
