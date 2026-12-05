package org.example;

/** Possible grades in the grade book. */
public enum Grade {
    EXCELLENT(5),
    GOOD(4),
    SATISFACTORY(3),
    UNSATISFACTORY(2),
    PASSED(null),
    NOT_PASSED(null);

    private final Integer value;

    Grade(Integer value) {
        this.value = value;
    }

    /** Checks whether this grade is numeric (2..5). */
    public boolean isNumeric() {
        return value != null;
    }

    /** Returns the numeric value (2..5) of this grade. */
    public int getNumericValue() {
        if (value == null) {
            throw new IllegalStateException("Non-numeric grade: " + this);
        }
        return value;
    }

    /** Checks whether this grade is passing without academic debt. */
    public boolean isPassing() {
        return this != UNSATISFACTORY && this != NOT_PASSED;
    }

    /** Checks whether this grade is valid for the given assessment type. */
    public boolean isCompatibleWith(AssessmentType type) {
        if (type == null) {
            throw new IllegalArgumentException("assessmentType must not be null");
        }
        if (type == AssessmentType.PASS_FAIL) {
            return !isNumeric();
        }
        if (type.goesToDiploma()) {
            return isNumeric();
        }
        return true;
    }
}
