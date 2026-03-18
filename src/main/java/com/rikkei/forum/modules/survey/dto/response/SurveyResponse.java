package com.rikkei.forum.modules.survey.dto.response;

import java.time.LocalDateTime;
import java.util.List;

public record SurveyResponse(
        Long userId,
        boolean skipped,
        List<Long> selectedCategoryIds,
        LocalDateTime completedAt
) {
}