package com.acmgrade.web.scoring;

import com.acmgrade.web.scoring.model.AttendanceScoreConfig;
import com.acmgrade.web.scoring.model.CodeforcesScoreConfig;
import com.acmgrade.web.scoring.model.LevelBandConfig;
import com.acmgrade.web.scoring.model.NowcoderScoreConfig;
import com.acmgrade.web.scoring.model.WeightConfig;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class ScoreConfigMapper {

    private final ObjectMapper objectMapper;

    public ScoreConfigMapper(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public WeightConfig readWeightConfig(String json) {
        return read(json, WeightConfig.class);
    }

    public AttendanceScoreConfig readAttendanceConfig(String json) {
        return read(json, AttendanceScoreConfig.class);
    }

    public NowcoderScoreConfig readNowcoderConfig(String json) {
        return read(json, NowcoderScoreConfig.class);
    }

    public CodeforcesScoreConfig readCodeforcesConfig(String json) {
        return read(json, CodeforcesScoreConfig.class);
    }

    public List<LevelBandConfig> readLevelBands(String json) {
        try {
            JavaType type = objectMapper.getTypeFactory().constructCollectionType(List.class, LevelBandConfig.class);
            return objectMapper.readValue(json, type);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("无法解析等级配置", e);
        }
    }

    public String write(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("无法序列化配置", e);
        }
    }

    private <T> T read(String json, Class<T> type) {
        try {
            return objectMapper.readValue(json, type);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("无法解析配置: " + type.getSimpleName(), e);
        }
    }
}
