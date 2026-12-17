package org.example;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

/** Electronic grade book for a FIT student. */
public class GradeBook {
    private StudyForm studyForm;
    private int currentSemester;
    private final Map<CourseRequirement, Grade> grades = new LinkedHashMap<>();

    /** Creates a grade book for a student. */
    public GradeBook(StudyForm studyForm, int currentSemester) {
        if (studyForm == null) {
            throw new IllegalArgumentException("studyForm must not be null");
        }
        if (currentSemester < CourseRequirement.MIN_SEMESTER
                || currentSemester > CourseRequirement.MAX_SEMESTER) {
            throw new IllegalArgumentException("semester must be between 1 and 8");
        }
        this.studyForm = studyForm;
        this.currentSemester = currentSemester;
    }

    /** Returns the current study form. */
    public StudyForm getStudyForm() {
        return studyForm;
    }

    /** Returns the current semester. */
    public int getCurrentSemester() {
        return currentSemester;
    }

    /** Returns all recorded grades. */
    public Map<CourseRequirement, Grade> getGrades() {
        return Collections.unmodifiableMap(grades);
    }

    /** Updates the current semester. */
    public void setCurrentSemester(int semester) {
        if (semester < CourseRequirement.MIN_SEMESTER
                || semester > CourseRequirement.MAX_SEMESTER) {
            throw new IllegalArgumentException("semester must be between 1 and 8");
        }
        for (CourseRequirement req : grades.keySet()) {
            if (req.getSemester() > semester) {
                throw new IllegalArgumentException("Grades exist beyond semester " + semester);
            }
        }
        this.currentSemester = semester;
    }

    /** Adds or updates a grade in the grade book. */
    public void addGrade(
            String subject, int semester, AssessmentType assessmentType, Grade grade) {
        if (grade == null) {
            throw new IllegalArgumentException("grade must not be null");
        }
        if (semester > currentSemester) {
            throw new IllegalArgumentException("Cannot add grade for a future semester");
        }
        CourseRequirement requirement = new CourseRequirement(subject, semester, assessmentType);
        if (!grade.isCompatibleWith(assessmentType)) {
            throw new IllegalArgumentException("Incompatible grade for " + requirement);
        }
        grades.put(requirement, grade);
    }

    /** Transfers the student to state-funded study if eligible. */
    public void transferToStateFunded() {
        if (!canTransferToStateFunded()) {
            throw new IllegalStateException("Student is not eligible for transfer");
        }
        this.studyForm = StudyForm.STATE_FUNDED;
    }

    /** Calculates the current average numeric grade over all time of study. */
    public double calculateCurrentAverageGrade() {
        int sum = 0;
        int count = 0;
        for (Grade grade : grades.values()) {
            if (grade.isNumeric()) {
                sum += grade.getNumericValue();
                count++;
            }
        }
        if (count == 0) {
            return 0.0;
        }
        return (double) sum / count;
    }

    /** Checks whether a tuition-paying student can transfer to state-funded study. */
    public boolean canTransferToStateFunded() {
        if (studyForm != StudyForm.TUITION) {
            return false;
        }
        Set<Integer> sessionSemesters = new TreeSet<>();
        for (Map.Entry<CourseRequirement, Grade> entry : grades.entrySet()) {
            CourseRequirement req = entry.getKey();
            Grade grade = entry.getValue();
            if (req.getAssessmentType().isSessionAssessment()) {
                if (!grade.isPassing()) {
                    return false;
                }
                sessionSemesters.add(req.getSemester());
            }
        }
        if (sessionSemesters.size() < 2) {
            return false;
        }

        List<Integer> sessions = new ArrayList<>(sessionSemesters);
        int prevSession = sessions.get(sessions.size() - 2);
        int lastSession = sessions.get(sessions.size() - 1);

        for (Map.Entry<CourseRequirement, Grade> entry : grades.entrySet()) {
            CourseRequirement req = entry.getKey();
            int semester = req.getSemester();
            if ((semester == prevSession || semester == lastSession)
                    && req.getAssessmentType() == AssessmentType.EXAM
                    && entry.getValue() == Grade.SATISFACTORY) {
                return false;
            }
        }
        return true;
    }

    /** Forecasts whether the student can still graduate with an honors diploma. */
    public boolean canGetHonorsDiploma() {
        Map<String, Map.Entry<CourseRequirement, Grade>> latestBySubject = new LinkedHashMap<>();
        for (Map.Entry<CourseRequirement, Grade> entry : grades.entrySet()) {
            CourseRequirement req = entry.getKey();
            if (!req.getAssessmentType().goesToDiploma()) {
                continue;
            }
            String subject = req.getSubject();
            Map.Entry<CourseRequirement, Grade> prev = latestBySubject.get(subject);
            if (prev == null || isLaterDiplomaRequirement(req, prev.getKey())) {
                latestBySubject.put(subject, entry);
            }
        }

        int total = latestBySubject.size();
        int excellentCount = 0;
        for (Map.Entry<CourseRequirement, Grade> entry : latestBySubject.values()) {
            Grade grade = entry.getValue();
            if (grade == Grade.SATISFACTORY || grade == Grade.UNSATISFACTORY) {
                return false;
            }
            if (entry.getKey().getAssessmentType() == AssessmentType.THESIS
                    && grade != Grade.EXCELLENT) {
                return false;
            }
            if (grade == Grade.EXCELLENT) {
                excellentCount++;
            }
        }
        return excellentCount * 4 >= total * 3;
    }

    /** Checks whether the student can get an increased scholarship in the current semester. */
    public boolean canGetIncreasedScholarship() {
        if (studyForm != StudyForm.STATE_FUNDED || currentSemester <= 1) {
            return false;
        }
        int prevSemester = currentSemester - 1;
        boolean hasPrevSessionGrades = false;

        for (Map.Entry<CourseRequirement, Grade> entry : grades.entrySet()) {
            CourseRequirement req = entry.getKey();
            if (!req.getAssessmentType().isSessionAssessment()) {
                continue;
            }
            Grade grade = entry.getValue();
            if (!grade.isPassing()) {
                return false;
            }
            if (req.getSemester() == prevSemester) {
                hasPrevSessionGrades = true;
                if (grade != Grade.EXCELLENT && grade != Grade.PASSED) {
                    return false;
                }
            }
        }
        return hasPrevSessionGrades;
    }

    private static boolean isLaterDiplomaRequirement(
            CourseRequirement candidate, CourseRequirement current) {
        if (candidate.getSemester() != current.getSemester()) {
            return candidate.getSemester() > current.getSemester();
        }
        return diplomaPriority(candidate.getAssessmentType())
                > diplomaPriority(current.getAssessmentType());
    }

    private static int diplomaPriority(AssessmentType type) {
        return switch (type) {
            case GRADED_CREDIT -> 1;
            case PROTECTION_OF_PRACTICE_REPORT -> 2;
            case EXAM -> 3;
            case THESIS -> 4;
            default -> 0;
        };
    }
}
