package com.acmgrade.infra.persistence.repository;

import com.acmgrade.infra.persistence.entity.NowcoderContestEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface NowcoderContestRepository extends JpaRepository<NowcoderContestEntity, Long>, JpaSpecificationExecutor<NowcoderContestEntity> {

    List<NowcoderContestEntity> findByPeriodIdOrderByContestDateDescIdDesc(Long periodId);

    java.util.Optional<NowcoderContestEntity> findByPeriodIdAndPaperId(Long periodId, Long paperId);
}
