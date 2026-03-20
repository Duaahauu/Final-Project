package com.rikkei.forum.modules.survey.controller;

import com.rikkei.forum.modules.survey.dto.response.StatusResponse;
import com.rikkei.forum.modules.survey.dto.request.SurveyRequest;
import com.rikkei.forum.modules.survey.dto.response.SurveyResponse;
import com.rikkei.forum.modules.survey.service.service.SurveyService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/survey")
@RequiredArgsConstructor
public class SurveyController {

    private final SurveyService surveyService;

    @PreAuthorize("hasRole('USER')")
    @PostMapping("/submit-once")
    public ResponseEntity<SurveyResponse> submit(
            @AuthenticationPrincipal Long userId,
            @RequestBody SurveyRequest request) {
        return ResponseEntity.ok(surveyService.submit(userId, request));
    }

    @PreAuthorize("hasRole('USER')")
    @PutMapping("/update")
    public ResponseEntity<SurveyResponse> update(
            @AuthenticationPrincipal Long userId,
            @RequestBody SurveyRequest request) {
        return ResponseEntity.ok(surveyService.update(userId, request));
    }

    @PreAuthorize("hasRole('USER')")
    @GetMapping("/my-survey")
    public ResponseEntity<SurveyResponse> getMySurvey(
            @AuthenticationPrincipal Long userId) {
        return ResponseEntity.ok(surveyService.getMySurvey(userId));
    }

    @PreAuthorize("hasRole('USER')")
    @GetMapping("/status")
    public ResponseEntity<StatusResponse> getStatus(
            @AuthenticationPrincipal Long userId) {
        return ResponseEntity.ok(surveyService.getStatus(userId));
    }
}