package com.rikkei.forum.modules.survey.dto.request;

import java.util.List;

public record SurveyRequest(
        boolean skipped,
        List<Long> categoryIds
) {
}