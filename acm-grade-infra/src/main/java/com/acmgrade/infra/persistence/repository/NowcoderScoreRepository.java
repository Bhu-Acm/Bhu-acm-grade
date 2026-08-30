package com.acmgrade.infra.persistence.repository;

import com.acmgrade.infra.persistence.entity.NowcoderScoreEntity;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface NowcoderScoreRepository extends JpaRepository<NowcoderScoreEntity, Long>, JpaSpecificationExecutor<NowcoderScoreEntity> {

    Optional<NowcoderScoreEntity> findByContestIdAndStudentId(Long contestId, Long studentId);

    boolean existsByContestIdAndStudentId(Long contestId, Long studentId);

    List<NowcoderScoreEntity> findByContestIdOrderByRankAscIdAsc(Long contestId);

    List<NowcoderScoreEntity> findByStudentIdOrderByUpdatedAtDescIdDesc(Long studentId);

    List<NowcoderScoreEntity> findByContestIdInAndStudentIdOrderByUpdatedAtDescIdDesc(List<Long> contestIds, Long studentId);
}
