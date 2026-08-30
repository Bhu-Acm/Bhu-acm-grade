package com.acmgrade.web.nowcoder;

import com.acmgrade.common.api.ApiPageResponse;
import com.acmgrade.web.nowcoder.dto.NowcoderContestCreateRequest;
import com.acmgrade.web.nowcoder.dto.NowcoderContestQueryRequest;
import com.acmgrade.web.nowcoder.dto.NowcoderContestResponse;
import com.acmgrade.web.nowcoder.dto.NowcoderContestUpdateRequest;
import com.acmgrade.web.nowcoder.dto.NowcoderScoreCreateRequest;
import com.acmgrade.web.nowcoder.dto.NowcoderScoreQueryRequest;
import com.acmgrade.web.nowcoder.dto.NowcoderScoreResponse;
import com.acmgrade.web.nowcoder.dto.NowcoderScoreUpdateRequest;

public interface NowcoderService {

    ApiPageResponse<NowcoderContestResponse> listContests(Long periodId, NowcoderContestQueryRequest request);

    NowcoderContestResponse createContest(Long periodId, NowcoderContestCreateRequest request);

    NowcoderContestResponse updateContest(Long id, NowcoderContestUpdateRequest request);

    void deleteContest(Long id);

    ApiPageResponse<NowcoderScoreResponse> listScores(Long contestId, NowcoderScoreQueryRequest request);

    NowcoderScoreResponse createScore(Long contestId, NowcoderScoreCreateRequest request);

    NowcoderScoreResponse updateScore(Long id, NowcoderScoreUpdateRequest request);

    void deleteScore(Long id);
}
