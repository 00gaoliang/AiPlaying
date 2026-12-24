package com.example.aiplaying.dto;

import java.util.List;

public record SubmitResponse(
        int score,
        int correctCount,
        int total,
        boolean passed,
        List<WrongItem> wrongAnswers
) {
}
