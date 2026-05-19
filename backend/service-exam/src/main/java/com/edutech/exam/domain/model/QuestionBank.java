package com.edutech.exam.domain.model;

import com.edutech.exam.domain.model.enums.DifficultyLevel;
import com.edutech.shared.domain.AggregateRoot;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

public class QuestionBank extends AggregateRoot {

    private final UUID bankId;
    private final UUID courseId;
    private final String name;
    private final List<Question> questions = new ArrayList<>();

    public QuestionBank(UUID bankId, UUID courseId, String name, List<Question> questions) {
        this.bankId = Objects.requireNonNull(bankId);
        this.courseId = Objects.requireNonNull(courseId);
        this.name = Objects.requireNonNull(name);
        this.questions.addAll(questions);
    }

    public UUID getBankId() {
        return bankId;
    }

    public UUID getCourseId() {
        return courseId;
    }

    public String getName() {
        return name;
    }

    public List<Question> getQuestions() {
        return Collections.unmodifiableList(questions);
    }

    public List<Question> generateExam(int count, DifficultyLevel preferredDifficulty) {
        List<Question> pool = new ArrayList<>(questions);
        if (preferredDifficulty != null) {
            List<Question> filtered = pool.stream()
                    .filter(q -> q.getDifficulty() == preferredDifficulty)
                    .toList();
            if (filtered.size() >= count) {
                pool = new ArrayList<>(filtered);
            }
        }
        Collections.shuffle(pool, ThreadLocalRandom.current());
        if (pool.size() <= count) {
            return List.copyOf(pool);
        }
        return List.copyOf(pool.subList(0, count));
    }

    public void addQuestion(Question question) {
        questions.add(Objects.requireNonNull(question));
    }
}
