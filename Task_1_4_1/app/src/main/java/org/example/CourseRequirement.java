package org.example;

import java.util.Objects;

/** Curriculum requirement: subject, semester (1..8), and assessment type. */
public final class CourseRequirement {
    /** Minimum allowed semester. */
    public static final int MIN_SEMESTER = 1;
    /** Maximum allowed semester. */
    public static final int MAX_SEMESTER = 8;

    private final String subject;
    private final int semester;
    private final AssessmentType assessmentType;

    /** Creates a course requirement. */
    public CourseRequirement(String subject, int semester, AssessmentType assessmentType) {
        if (subject == null || subject.isBlank()) {
            throw new IllegalArgumentException("subject must not be null or blank");
        }
        if (semester < MIN_SEMESTER || semester > MAX_SEMESTER) {
            throw new IllegalArgumentException("semester must be between 1 and 8");
        }
        if (assessmentType == null) {
            throw new IllegalArgumentException("assessmentType must not be null");
        }
        this.subject = subject.trim();
        this.semester = semester;
        this.assessmentType = assessmentType;
    }

    /** Returns the subject name. */
    public String getSubject() {
        return subject;
    }

    /** Returns the semester number. */
    public int getSemester() {
        return semester;
    }

    /** Returns the assessment type. */
    public AssessmentType getAssessmentType() {
        return assessmentType;
    }

    /** Compares course requirements by subject, semester, and assessment type. */
    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof CourseRequirement that)) {
            return false;
        }
        return semester == that.semester
                && subject.equals(that.subject)
                && assessmentType == that.assessmentType;
    }

    /** Returns hash code of this course requirement. */
    @Override
    public int hashCode() {
        return Objects.hash(subject, semester, assessmentType);
    }

    /** Returns string representation of this course requirement. */
    @Override
    public String toString() {
        return subject + " (sem " + semester + ", " + assessmentType + ")";
    }
}
