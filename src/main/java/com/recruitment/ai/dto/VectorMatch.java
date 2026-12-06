package com.recruitment.ai.dto;

public class VectorMatch {
    private final Long id;
    private final float score;

    public VectorMatch(Long id, float score) {
        this.id = id;
        this.score = score;
    }

    public Long getId() { return id; }
    public float getScore() { return score; }
}
