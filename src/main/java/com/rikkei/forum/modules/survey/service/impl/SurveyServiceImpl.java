package com.rikkei.forum.modules.survey.service.impl;

import com.rikkei.forum.exception.ApiException;
import com.rikkei.forum.exception.ErrorCode;
import com.rikkei.forum.modules.forum.model.entity.Category;
import com.rikkei.forum.modules.forum.repository.CategoryRepository;
import com.rikkei.forum.modules.survey.dto.request.SurveyRequest;
import com.rikkei.forum.modules.survey.dto.response.StatusResponse;
import com.rikkei.forum.modules.survey.dto.response.SurveyResponse;
import com.rikkei.forum.modules.survey.entity.UserSurvey;
import com.rikkei.forum.modules.survey.repository.UserSurveyRepository;
import com.rikkei.forum.modules.survey.service.service.SurveyService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
public class SurveyServiceImpl implements SurveyService {

    private final CategoryRepository categoryRepository;
    private final UserSurveyRepository userSurveyRepository;

    @Override
    @Transactional
    public SurveyResponse submit(Long userId, SurveyRequest request) {
        if (userSurveyRepository.existsByUserId(userId)) {
            log.warn("Người dùng ID {} đã hoàn thành khảo sát trước đó", userId);
            throw new ApiException(ErrorCode.SURVEY_ALREADY_SUBMITTED);
        }

        Set<Category> selectedCategories = new HashSet<>();

        if (!request.skipped() && request.categoryIds() != null && !request.categoryIds().isEmpty()) {
            selectedCategories = new HashSet<>(categoryRepository.findAllById(request.categoryIds()));
        }

        UserSurvey survey = UserSurvey.builder()
                .userId(userId)
                .skipped(request.skipped())
                .categories(selectedCategories)
                .build();

        userSurveyRepository.save(survey);
        log.info("Người dùng ID {} đã {} khảo sát",
                userId, request.skipped() ? "bỏ qua" : "hoàn thành");

        List<Long> selectedIds = selectedCategories.stream()
                .map(Category::getId)
                .toList();

        return new SurveyResponse(userId, request.skipped(), selectedIds, survey.getCompletedAt());
    }

    @Override
    @Transactional
    public SurveyResponse update(Long userId, SurveyRequest request) {
        UserSurvey survey = userSurveyRepository.findByUserId(userId)
                .orElseThrow(() -> {
                    log.warn("Không tìm thấy khảo sát của người dùng ID {}", userId);
                    return new ApiException(ErrorCode.SURVEY_NOT_FOUND);
                });

        Set<Category> selectedCategories = survey.getCategories();

        if (!request.skipped()) {
            if (request.categoryIds() != null && !request.categoryIds().isEmpty()) {
                selectedCategories = new HashSet<>(categoryRepository.findAllById(request.categoryIds()));
            } else {
                selectedCategories = new HashSet<>();
            }
            survey.setCategories(selectedCategories);
        }

        survey.setSkipped(request.skipped());

        userSurveyRepository.save(survey);
        log.info("Người dùng ID {} đã cập nhật khảo sát", userId);

        List<Long> selectedIds = selectedCategories.stream()
                .map(Category::getId)
                .toList();

        return new SurveyResponse(userId, request.skipped(), selectedIds, survey.getCompletedAt());
    }

    @Override
    @Transactional(readOnly = true)
    public SurveyResponse getMySurvey(Long userId) {
        UserSurvey survey = userSurveyRepository.findByUserId(userId)
                .orElseThrow(() -> {
                    log.warn("Không tìm thấy khảo sát của người dùng ID {}", userId);
                    return new ApiException(ErrorCode.SURVEY_NOT_FOUND);
                });

        List<Long> selectedIds = survey.getCategories().stream()
                .map(Category::getId)
                .toList();

        return new SurveyResponse(userId, survey.isSkipped(), selectedIds, survey.getCompletedAt());
    }

    @Override
    public StatusResponse getStatus(Long userId) {
        StatusResponse response = new StatusResponse();
        response.setStatus(userSurveyRepository.existsByUserId(userId));
        return response;
    }
}