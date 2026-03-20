package com.rikkei.forum.modules.survey.service.service;

import com.rikkei.forum.modules.survey.dto.request.SurveyRequest;
import com.rikkei.forum.modules.survey.dto.response.StatusResponse;
import com.rikkei.forum.modules.survey.dto.response.SurveyResponse;

public interface SurveyService {
    SurveyResponse submit(Long userId, SurveyRequest request);
    SurveyResponse update(Long userId, SurveyRequest request);
    SurveyResponse getMySurvey(Long userId);
    StatusResponse getStatus(Long userId);
}