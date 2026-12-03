package org.example;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** Unit tests for GradeBook and domain classes. */
class GradeBookTest {

    /** Tests CourseRequirement validation, getters, and equality. */
    @Test
    void testCourseRequirement() {
        CourseRequirement req1 = new CourseRequirement("  ООП  ", 3, AssessmentType.EXAM);
        assertEquals("ООП", req1.getSubject());
        assertEquals(3, req1.getSemester());
        assertEquals(AssessmentType.EXAM, req1.getAssessmentType());
        assertEquals(req1, req1);

        CourseRequirement req2 = new CourseRequirement("ООП", 3, AssessmentType.EXAM);
        assertEquals(req1, req2);
        assertEquals(req1.hashCode(), req2.hashCode());

        CourseRequirement req3 = new CourseRequirement("ООП", 4, AssessmentType.EXAM);
        assertNotEquals(req1, req3);
        assertNotEquals(req1, "ООП");
        assertTrue(req1.toString().contains("ООП"));

        assertThrows(
                IllegalArgumentException.class,
                () -> new CourseRequirement(null, 1, AssessmentType.EXAM));
        assertThrows(
                IllegalArgumentException.class,
                () -> new CourseRequirement("  ", 1, AssessmentType.EXAM));
        assertThrows(
                IllegalArgumentException.class,
                () -> new CourseRequirement("ООП", 0, AssessmentType.EXAM));
        assertThrows(
                IllegalArgumentException.class,
                () -> new CourseRequirement("ООП", 9, AssessmentType.EXAM));
        assertThrows(
                IllegalArgumentException.class,
                () -> new CourseRequirement("ООП", 1, null));
    }

    /** Tests Grade and AssessmentType helper methods. */
    @Test
    void testGradeAndAssessmentType() {
        assertTrue(Grade.EXCELLENT.isNumeric());
        assertEquals(5, Grade.EXCELLENT.getNumericValue());
        assertFalse(Grade.PASSED.isNumeric());
        assertThrows(IllegalStateException.class, Grade.PASSED::getNumericValue);

        assertTrue(Grade.SATISFACTORY.isPassing());
        assertTrue(Grade.PASSED.isPassing());
        assertFalse(Grade.UNSATISFACTORY.isPassing());
        assertFalse(Grade.NOT_PASSED.isPassing());

        assertTrue(Grade.PASSED.isCompatibleWith(AssessmentType.PASS_FAIL));
        assertFalse(Grade.EXCELLENT.isCompatibleWith(AssessmentType.PASS_FAIL));
        assertTrue(Grade.EXCELLENT.isCompatibleWith(AssessmentType.EXAM));
        assertFalse(Grade.PASSED.isCompatibleWith(AssessmentType.EXAM));
        assertTrue(Grade.PASSED.isCompatibleWith(AssessmentType.TASK));
        assertTrue(Grade.GOOD.isCompatibleWith(AssessmentType.COLLOQUIUM));
        assertThrows(IllegalArgumentException.class, () -> Grade.GOOD.isCompatibleWith(null));

        assertTrue(AssessmentType.PROTECTION_OF_PRACTICE_REPORT.isSessionAssessment());
        assertFalse(AssessmentType.TEST.isSessionAssessment());
        assertTrue(AssessmentType.THESIS.goesToDiploma());
        assertFalse(AssessmentType.PASS_FAIL.goesToDiploma());
    }

    /** Tests GradeBook validation and semester updates. */
    @Test
    void testGradeBookValidation() {
        assertThrows(IllegalArgumentException.class, () -> new GradeBook(null, 1));
        assertThrows(IllegalArgumentException.class, () -> new GradeBook(StudyForm.TUITION, 0));
        assertThrows(IllegalArgumentException.class, () -> new GradeBook(StudyForm.TUITION, 9));

        GradeBook gb = new GradeBook(StudyForm.TUITION, 2);
        assertEquals(StudyForm.TUITION, gb.getStudyForm());
        assertEquals(2, gb.getCurrentSemester());

        assertThrows(
                IllegalArgumentException.class,
                () -> gb.addGrade("Матан", 1, AssessmentType.EXAM, null));
        assertThrows(
                IllegalArgumentException.class,
                () -> gb.addGrade("Матан", 3, AssessmentType.EXAM, Grade.EXCELLENT));
        assertThrows(
                IllegalArgumentException.class,
                () -> gb.addGrade("Физра", 1, AssessmentType.PASS_FAIL, Grade.EXCELLENT));
        assertThrows(
                IllegalArgumentException.class,
                () -> gb.addGrade("Матан", 1, AssessmentType.EXAM, Grade.PASSED));

        gb.addGrade("Матан", 2, AssessmentType.EXAM, Grade.EXCELLENT);
        assertEquals(1, gb.getGrades().size());

        assertThrows(IllegalArgumentException.class, () -> gb.setCurrentSemester(0));
        assertThrows(IllegalArgumentException.class, () -> gb.setCurrentSemester(9));
        assertThrows(IllegalArgumentException.class, () -> gb.setCurrentSemester(1));
        gb.setCurrentSemester(4);
        assertEquals(4, gb.getCurrentSemester());
    }

    /** Tests current average grade calculation across all time of study. */
    @Test
    void testCalculateCurrentAverageGrade() {
        GradeBook gb = new GradeBook(StudyForm.STATE_FUNDED, 3);
        assertEquals(0.0, gb.calculateCurrentAverageGrade(), 1e-9);

        gb.addGrade("Физкультура", 1, AssessmentType.PASS_FAIL, Grade.PASSED);
        assertEquals(0.0, gb.calculateCurrentAverageGrade(), 1e-9);

        gb.addGrade("Матан", 1, AssessmentType.EXAM, Grade.GOOD);
        gb.addGrade("Матан", 2, AssessmentType.EXAM, Grade.EXCELLENT);
        gb.addGrade("Лаба", 2, AssessmentType.TASK, Grade.SATISFACTORY);
        gb.addGrade("Практика", 3, AssessmentType.PROTECTION_OF_PRACTICE_REPORT, Grade.GOOD);
        assertEquals(4.0, gb.calculateCurrentAverageGrade(), 1e-9);

        gb.addGrade("Лаба", 2, AssessmentType.TASK, Grade.EXCELLENT);
        assertEquals(4.5, gb.calculateCurrentAverageGrade(), 1e-9);
    }

    /** Tests eligibility and transfer from tuition to state-funded study. */
    @Test
    void testCanTransferToStateFunded() {
        GradeBook budget = new GradeBook(StudyForm.STATE_FUNDED, 3);
        budget.addGrade("Матан", 1, AssessmentType.EXAM, Grade.EXCELLENT);
        budget.addGrade("Матан", 2, AssessmentType.EXAM, Grade.EXCELLENT);
        assertFalse(budget.canTransferToStateFunded());
        assertThrows(IllegalStateException.class, budget::transferToStateFunded);

        GradeBook gb = new GradeBook(StudyForm.TUITION, 4);
        gb.addGrade("Матан", 1, AssessmentType.EXAM, Grade.SATISFACTORY);
        assertFalse(gb.canTransferToStateFunded());

        gb.addGrade("Матан", 2, AssessmentType.EXAM, Grade.EXCELLENT);
        gb.addGrade("История", 2, AssessmentType.GRADED_CREDIT, Grade.SATISFACTORY);
        gb.addGrade("Физра", 2, AssessmentType.PASS_FAIL, Grade.PASSED);
        gb.addGrade("ООП", 3, AssessmentType.EXAM, Grade.GOOD);
        gb.addGrade("ООП", 3, AssessmentType.TASK, Grade.SATISFACTORY);
        assertTrue(gb.canTransferToStateFunded());

        gb.addGrade("ОС", 4, AssessmentType.EXAM, Grade.SATISFACTORY);
        assertFalse(gb.canTransferToStateFunded());

        gb.addGrade("ОС", 4, AssessmentType.EXAM, Grade.GOOD);
        assertTrue(gb.canTransferToStateFunded());
        gb.transferToStateFunded();
        assertEquals(StudyForm.STATE_FUNDED, gb.getStudyForm());
        assertFalse(gb.canTransferToStateFunded());

        GradeBook withDebt = new GradeBook(StudyForm.TUITION, 3);
        withDebt.addGrade("Матан", 1, AssessmentType.EXAM, Grade.UNSATISFACTORY);
        withDebt.addGrade("Матан", 2, AssessmentType.EXAM, Grade.EXCELLENT);
        assertFalse(withDebt.canTransferToStateFunded());
    }

    /** Tests honors diploma forecast before and after thesis. */
    @Test
    void testCanGetHonorsDiploma() {
        GradeBook gb = new GradeBook(StudyForm.STATE_FUNDED, 8);
        assertTrue(gb.canGetHonorsDiploma());

        gb.addGrade("Домашка", 1, AssessmentType.TASK, Grade.SATISFACTORY);
        gb.addGrade("Контрольная", 1, AssessmentType.TEST, Grade.UNSATISFACTORY);
        gb.addGrade("Коллоквиум", 2, AssessmentType.COLLOQUIUM, Grade.SATISFACTORY);
        gb.addGrade("Физра", 2, AssessmentType.PASS_FAIL, Grade.PASSED);
        assertTrue(gb.canGetHonorsDiploma());

        gb.addGrade("Матан", 1, AssessmentType.EXAM, Grade.SATISFACTORY);
        assertFalse(gb.canGetHonorsDiploma());

        gb.addGrade("Матан", 2, AssessmentType.EXAM, Grade.EXCELLENT);
        gb.addGrade("Алгебра", 1, AssessmentType.EXAM, Grade.EXCELLENT);
        gb.addGrade("Физика", 2, AssessmentType.EXAM, Grade.EXCELLENT);
        gb.addGrade("История", 2, AssessmentType.GRADED_CREDIT, Grade.GOOD);
        assertTrue(gb.canGetHonorsDiploma());

        gb.addGrade("БД", 4, AssessmentType.GRADED_CREDIT, Grade.SATISFACTORY);
        gb.addGrade("БД", 4, AssessmentType.EXAM, Grade.EXCELLENT);
        assertTrue(gb.canGetHonorsDiploma());

        gb.addGrade("ВКР", 8, AssessmentType.THESIS, Grade.GOOD);
        assertFalse(gb.canGetHonorsDiploma());

        gb.addGrade("ВКР", 8, AssessmentType.THESIS, Grade.EXCELLENT);
        assertTrue(gb.canGetHonorsDiploma());

        gb.addGrade("Философия", 3, AssessmentType.GRADED_CREDIT, Grade.SATISFACTORY);
        assertFalse(gb.canGetHonorsDiploma());
    }

    /** Tests increased scholarship calculation for the current semester. */
    @Test
    void testCanGetIncreasedScholarship() {
        GradeBook sem1 = new GradeBook(StudyForm.STATE_FUNDED, 1);
        sem1.addGrade("Матан", 1, AssessmentType.EXAM, Grade.EXCELLENT);
        assertFalse(sem1.canGetIncreasedScholarship());

        GradeBook tuition = new GradeBook(StudyForm.TUITION, 2);
        tuition.addGrade("Матан", 1, AssessmentType.EXAM, Grade.EXCELLENT);
        assertFalse(tuition.canGetIncreasedScholarship());

        GradeBook gb = new GradeBook(StudyForm.STATE_FUNDED, 2);
        assertFalse(gb.canGetIncreasedScholarship());
        gb.addGrade("Домашка", 1, AssessmentType.TASK, Grade.GOOD);
        assertFalse(gb.canGetIncreasedScholarship());

        gb.addGrade("Матан", 1, AssessmentType.EXAM, Grade.EXCELLENT);
        gb.addGrade("Программирование", 1, AssessmentType.GRADED_CREDIT, Grade.EXCELLENT);
        gb.addGrade("Физкультура", 1, AssessmentType.PASS_FAIL, Grade.PASSED);
        assertTrue(gb.canGetIncreasedScholarship());

        gb.addGrade("Английский", 1, AssessmentType.GRADED_CREDIT, Grade.GOOD);
        assertFalse(gb.canGetIncreasedScholarship());

        gb.addGrade("Английский", 1, AssessmentType.GRADED_CREDIT, Grade.EXCELLENT);
        gb.addGrade("БЖД", 1, AssessmentType.PASS_FAIL, Grade.NOT_PASSED);
        assertFalse(gb.canGetIncreasedScholarship());
    }
}
