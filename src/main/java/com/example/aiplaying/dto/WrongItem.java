package com.example.aiplaying.dto;

public record WrongItem(
        int questionId,
        String sentence,
        String word,
        String phonetic,
        String selectedOption,
        String correctOption,
        String translation,
        String explanation
) {
}
