package com.acmgrade.web.codeforces;

import com.acmgrade.common.api.ApiPageResponse;
import com.acmgrade.web.codeforces.dto.CodeforcesRecordCreateRequest;
import com.acmgrade.web.codeforces.dto.CodeforcesRecordQueryRequest;
import com.acmgrade.web.codeforces.dto.CodeforcesRecordResponse;
import com.acmgrade.web.codeforces.dto.CodeforcesRecordUpdateRequest;

public interface CodeforcesService {

    ApiPageResponse<CodeforcesRecordResponse> listRecords(Long periodId, CodeforcesRecordQueryRequest request);

    CodeforcesRecordResponse createRecord(Long periodId, CodeforcesRecordCreateRequest request);

    CodeforcesRecordResponse updateRecord(Long id, CodeforcesRecordUpdateRequest request);

    void deleteRecord(Long id);
}
