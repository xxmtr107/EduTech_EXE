package com.edutech.exam.domain.model.vo;

public record TabSwitchCount(int count) {

    public TabSwitchCount {
        if (count < 0) {
            throw new IllegalArgumentException("Tab switch count cannot be negative");
        }
    }

    public TabSwitchCount increment() {
        return new TabSwitchCount(count + 1);
    }
}
