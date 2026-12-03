package org.example;

/** Assessment types in the FIT grade book. */
public enum AssessmentType {
    TASK,
    TEST,
    COLLOQUIUM,
    EXAM,
    GRADED_CREDIT,
    PASS_FAIL,
    PROTECTION_OF_PRACTICE_REPORT,
    THESIS;

    /** Checks whether this assessment is part of an examination session. */
    public boolean isSessionAssessment() {
        return this == EXAM
                || this == GRADED_CREDIT
                || this == PASS_FAIL
                || this == PROTECTION_OF_PRACTICE_REPORT
                || this == THESIS;
    }

    /** Checks whether this assessment goes into the diploma supplement. */
    public boolean goesToDiploma() {
        return this == EXAM
                || this == GRADED_CREDIT
                || this == PROTECTION_OF_PRACTICE_REPORT
                || this == THESIS;
    }
}
