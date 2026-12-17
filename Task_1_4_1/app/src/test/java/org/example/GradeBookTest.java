package org.example;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

/** Unit tests for GradeBook and domain classes. */
class GradeBookTest {

    private record Entry(
            String subject, int semester, AssessmentType assessmentType, Grade grade) {
    }

    /** Tests creating CourseRequirement and trimming subject spaces. */
    @Test
    void shouldCreateAndTrimCourseRequirement() {
        CourseRequirement req = new CourseRequirement("  ООП  ", 3, AssessmentType.EXAM);

        assertEquals("ООП", req.getSubject());
        assertEquals(3, req.getSemester());
        assertEquals(AssessmentType.EXAM, req.getAssessmentType());
        assertTrue(req.toString().contains("ООП"));
    }

    /** Tests equals and hashCode for CourseRequirement. */
    @Test
    void shouldCompareCourseRequirementsByFields() {
        CourseRequirement req1 = new CourseRequirement("ООП", 3, AssessmentType.EXAM);
        CourseRequirement req2 = new CourseRequirement("ООП", 3, AssessmentType.EXAM);

        assertEquals(req1, req1);
        assertEquals(req1, req2);
        assertEquals(req1.hashCode(), req2.hashCode());

        CourseRequirement diffSemester = new CourseRequirement("ООП", 4, AssessmentType.EXAM);
        assertNotEquals(req1, diffSemester);
        assertNotEquals(req1, "ООП");
    }

    /** Tests rejecting invalid arguments in CourseRequirement constructor. */
    @ParameterizedTest
    @MethodSource("invalidCourseRequirements")
    void shouldRejectInvalidCourseRequirement(
            String subject, int semester, AssessmentType assessmentType) {
        assertThrows(
                IllegalArgumentException.class,
                () -> new CourseRequirement(subject, semester, assessmentType));
    }

    private static Stream<Arguments> invalidCourseRequirements() {
        return Stream.of(
                Arguments.of(null, 1, AssessmentType.EXAM),
                Arguments.of("   ", 1, AssessmentType.EXAM),
                Arguments.of("ООП", 0, AssessmentType.EXAM),
                Arguments.of("ООП", 9, AssessmentType.EXAM),
                Arguments.of("ООП", 1, null));
    }

    /** Tests numeric values of numeric grades. */
    @ParameterizedTest
    @CsvSource({
        "EXCELLENT, 5",
        "GOOD, 4",
        "SATISFACTORY, 3",
        "UNSATISFACTORY, 2"
    })
    void shouldReturnNumericValueForNumericGrades(Grade grade, int expectedValue) {
        assertTrue(grade.isNumeric());
        assertEquals(expectedValue, grade.getNumericValue());
    }

    /** Tests that pass/fail grades throw when asking for a numeric value. */
    @ParameterizedTest
    @EnumSource(
            value = Grade.class,
            names = {"PASSED", "NOT_PASSED"})
    void shouldThrowForNonNumericGrades(Grade grade) {
        assertFalse(grade.isNumeric());
        assertThrows(IllegalStateException.class, grade::getNumericValue);
    }

    /** Tests whether grades count as passing without debt. */
    @ParameterizedTest
    @CsvSource({
        "EXCELLENT, true",
        "GOOD, true",
        "SATISFACTORY, true",
        "UNSATISFACTORY, false",
        "PASSED, true",
        "NOT_PASSED, false"
    })
    void shouldCheckWhetherGradeIsPassing(Grade grade, boolean expectedPassing) {
        assertEquals(expectedPassing, grade.isPassing());
    }

    /** Tests grade compatibility with different assessment types. */
    @ParameterizedTest
    @CsvSource({
        "PASSED, PASS_FAIL, true",
        "NOT_PASSED, PASS_FAIL, true",
        "EXCELLENT, PASS_FAIL, false",
        "EXCELLENT, EXAM, true",
        "SATISFACTORY, GRADED_CREDIT, true",
        "PASSED, EXAM, false",
        "PASSED, TASK, true",
        "GOOD, COLLOQUIUM, true"
    })
    void shouldCheckGradeCompatibility(
            Grade grade, AssessmentType assessmentType, boolean expectedCompatible) {
        assertEquals(expectedCompatible, grade.isCompatibleWith(assessmentType));
    }

    /** Tests rejecting null assessment type in compatibility check. */
    @Test
    void shouldRejectNullAssessmentTypeInCompatibilityCheck() {
        assertThrows(IllegalArgumentException.class, () -> Grade.GOOD.isCompatibleWith(null));
    }

    /** Tests classification of assessment types. */
    @ParameterizedTest
    @CsvSource({
        "TASK, false, false",
        "TEST, false, false",
        "COLLOQUIUM, false, false",
        "EXAM, true, true",
        "GRADED_CREDIT, true, true",
        "PASS_FAIL, true, false",
        "PROTECTION_OF_PRACTICE_REPORT, true, true",
        "THESIS, true, true"
    })
    void shouldClassifyAssessmentTypes(
            AssessmentType type, boolean expectedSession, boolean expectedDiploma) {
        assertEquals(expectedSession, type.isSessionAssessment());
        assertEquals(expectedDiploma, type.goesToDiploma());
    }

    /** Tests rejecting invalid constructor arguments in GradeBook. */
    @ParameterizedTest
    @MethodSource("invalidGradeBookArguments")
    void shouldRejectInvalidGradeBookCreation(StudyForm studyForm, int semester) {
        assertThrows(
                IllegalArgumentException.class,
                () -> new GradeBook(studyForm, semester));
    }

    private static Stream<Arguments> invalidGradeBookArguments() {
        return Stream.of(
                Arguments.of(null, 1),
                Arguments.of(StudyForm.TUITION, 0),
                Arguments.of(StudyForm.TUITION, 9));
    }

    /** Tests rejecting invalid arguments in addGrade. */
    @ParameterizedTest
    @MethodSource("invalidAddGradeArguments")
    void shouldRejectInvalidAddGrade(
            String subject, int semester, AssessmentType type, Grade grade) {
        GradeBook gb = new GradeBook(StudyForm.TUITION, 2);

        assertThrows(
                IllegalArgumentException.class,
                () -> gb.addGrade(subject, semester, type, grade));
    }

    private static Stream<Arguments> invalidAddGradeArguments() {
        return Stream.of(
                Arguments.of("Матан", 1, AssessmentType.EXAM, null),
                Arguments.of("Матан", 3, AssessmentType.EXAM, Grade.EXCELLENT),
                Arguments.of("Физра", 1, AssessmentType.PASS_FAIL, Grade.EXCELLENT),
                Arguments.of("Матан", 1, AssessmentType.EXAM, Grade.PASSED));
    }

    /** Tests rejecting invalid semester updates in setCurrentSemester. */
    @ParameterizedTest
    @ValueSource(ints = {0, 9, 1})
    void shouldRejectInvalidSetCurrentSemester(int targetSemester) {
        GradeBook gb = new GradeBook(StudyForm.TUITION, 2);
        gb.addGrade("Матан", 2, AssessmentType.EXAM, Grade.EXCELLENT);

        assertThrows(IllegalArgumentException.class, () -> gb.setCurrentSemester(targetSemester));
    }

    /** Tests valid update of current semester. */
    @Test
    void shouldUpdateCurrentSemester() {
        GradeBook gb = new GradeBook(StudyForm.TUITION, 2);
        gb.addGrade("Матан", 2, AssessmentType.EXAM, Grade.EXCELLENT);

        gb.setCurrentSemester(4);

        assertEquals(4, gb.getCurrentSemester());
        assertEquals(1, gb.getGrades().size());
    }

    /** Tests that average grade is 0.0 when no numeric grades exist. */
    @Test
    void shouldReturnZeroAverageWhenNoNumericGrades() {
        GradeBook gb = new GradeBook(StudyForm.STATE_FUNDED, 2);
        assertEquals(0.0, gb.calculateCurrentAverageGrade(), 1e-9);

        gb.addGrade("Физкультура", 1, AssessmentType.PASS_FAIL, Grade.PASSED);
        assertEquals(0.0, gb.calculateCurrentAverageGrade(), 1e-9);
    }

    /** Tests average grade calculation for different sets of numeric grades. */
    @ParameterizedTest
    @MethodSource("averageGradeCases")
    void shouldCalculateAverageGrade(double expectedAverage, List<Entry> entries) {
        GradeBook gb = buildGradeBook(StudyForm.STATE_FUNDED, 4, entries);

        assertEquals(expectedAverage, gb.calculateCurrentAverageGrade(), 1e-9);
    }

    private static Stream<Arguments> averageGradeCases() {
        return Stream.of(
                Arguments.of(
                        4.0,
                        List.of(
                                new Entry("Матан", 1, AssessmentType.EXAM, Grade.GOOD),
                                new Entry("Матан", 2, AssessmentType.EXAM, Grade.EXCELLENT),
                                new Entry("Лаба", 2, AssessmentType.TASK, Grade.SATISFACTORY),
                                new Entry(
                                        "Практика",
                                        3,
                                        AssessmentType.PROTECTION_OF_PRACTICE_REPORT,
                                        Grade.GOOD),
                                new Entry("Физра", 1, AssessmentType.PASS_FAIL, Grade.PASSED))),
                Arguments.of(
                        4.5,
                        List.of(
                                new Entry("Матан", 1, AssessmentType.EXAM, Grade.EXCELLENT),
                                new Entry("ООП", 2, AssessmentType.GRADED_CREDIT, Grade.GOOD))));
    }

    /** Tests that retaking an assessment updates the average grade. */
    @Test
    void shouldUpdateAverageAfterRetake() {
        GradeBook gb = new GradeBook(StudyForm.STATE_FUNDED, 2);
        gb.addGrade("Матан", 1, AssessmentType.EXAM, Grade.GOOD);
        gb.addGrade("Лаба", 2, AssessmentType.TASK, Grade.SATISFACTORY);
        assertEquals(3.5, gb.calculateCurrentAverageGrade(), 1e-9);

        gb.addGrade("Лаба", 2, AssessmentType.TASK, Grade.EXCELLENT);
        assertEquals(4.5, gb.calculateCurrentAverageGrade(), 1e-9);
    }

    /** Tests that state-funded students cannot transfer to state-funded study again. */
    @Test
    void shouldForbidTransferForStateFundedStudent() {
        GradeBook gb = new GradeBook(StudyForm.STATE_FUNDED, 3);
        gb.addGrade("Матан", 1, AssessmentType.EXAM, Grade.EXCELLENT);
        gb.addGrade("Матан", 2, AssessmentType.EXAM, Grade.EXCELLENT);

        assertFalse(gb.canTransferToStateFunded());
        assertThrows(IllegalStateException.class, gb::transferToStateFunded);
    }

    /** Tests that fewer than two completed sessions disallow transfer. */
    @ParameterizedTest
    @ValueSource(ints = {0, 1})
    void shouldForbidTransferWithLessThanTwoSessions(int sessionsCount) {
        GradeBook gb = new GradeBook(StudyForm.TUITION, 2);
        if (sessionsCount == 1) {
            gb.addGrade("Матан", 1, AssessmentType.EXAM, Grade.EXCELLENT);
        }

        assertFalse(gb.canTransferToStateFunded());
    }

    /** Tests executing transfer from tuition to state-funded study. */
    @Test
    void shouldAllowTransferAndSwitchStudyForm() {
        GradeBook gb = new GradeBook(StudyForm.TUITION, 3);
        gb.addGrade("Матан", 1, AssessmentType.EXAM, Grade.GOOD);
        gb.addGrade("ООП", 2, AssessmentType.EXAM, Grade.EXCELLENT);

        assertTrue(gb.canTransferToStateFunded());
        gb.transferToStateFunded();

        assertEquals(StudyForm.STATE_FUNDED, gb.getStudyForm());
        assertFalse(gb.canTransferToStateFunded());
    }

    /** Tests transfer eligibility across different session grade combinations. */
    @ParameterizedTest(name = "{0}")
    @MethodSource("transferEligibilityCases")
    void shouldEvaluateTransferEligibility(
            String description, int semester, List<Entry> entries, boolean expectedEligible) {
        GradeBook gb = buildGradeBook(StudyForm.TUITION, semester, entries);

        assertEquals(expectedEligible, gb.canTransferToStateFunded(), description);
    }

    private static Stream<Arguments> transferEligibilityCases() {
        return Stream.of(
                Arguments.of(
                        "Allowed when satisfactory is only on graded credit and task",
                        3,
                        List.of(
                                new Entry("Матан", 1, AssessmentType.EXAM, Grade.GOOD),
                                new Entry(
                                        "История",
                                        1,
                                        AssessmentType.GRADED_CREDIT,
                                        Grade.SATISFACTORY),
                                new Entry("ООП", 2, AssessmentType.EXAM, Grade.EXCELLENT),
                                new Entry("ООП", 2, AssessmentType.TASK, Grade.SATISFACTORY),
                                new Entry("Физра", 2, AssessmentType.PASS_FAIL, Grade.PASSED)),
                        true),
                Arguments.of(
                        "Allowed when old exam satisfactory was before last two sessions",
                        4,
                        List.of(
                                new Entry("Матан", 1, AssessmentType.EXAM, Grade.SATISFACTORY),
                                new Entry("Матан", 2, AssessmentType.EXAM, Grade.EXCELLENT),
                                new Entry("ООП", 3, AssessmentType.EXAM, Grade.GOOD)),
                        true),
                Arguments.of(
                        "Forbidden when exam satisfactory is in the last session",
                        3,
                        List.of(
                                new Entry("Матан", 1, AssessmentType.EXAM, Grade.EXCELLENT),
                                new Entry("ООП", 2, AssessmentType.EXAM, Grade.SATISFACTORY)),
                        false),
                Arguments.of(
                        "Forbidden when exam satisfactory is in the previous of last two sessions",
                        3,
                        List.of(
                                new Entry("Матан", 1, AssessmentType.EXAM, Grade.SATISFACTORY),
                                new Entry("ООП", 2, AssessmentType.EXAM, Grade.EXCELLENT)),
                        false),
                Arguments.of(
                        "Forbidden when unresolved unsatisfactory debt exists",
                        3,
                        List.of(
                                new Entry("Матан", 1, AssessmentType.EXAM, Grade.UNSATISFACTORY),
                                new Entry("ООП", 2, AssessmentType.EXAM, Grade.EXCELLENT)),
                        false),
                Arguments.of(
                        "Forbidden when unresolved fail credit exists",
                        3,
                        List.of(
                                new Entry("Физра", 1, AssessmentType.PASS_FAIL, Grade.NOT_PASSED),
                                new Entry("ООП", 2, AssessmentType.EXAM, Grade.EXCELLENT),
                                new Entry("БД", 3, AssessmentType.EXAM, Grade.EXCELLENT)),
                        false));
    }

    /** Tests the 75 percent threshold of excellent grades for honors diploma. */
    @ParameterizedTest
    @CsvSource({
        "0, 0, true",
        "3, 1, true",
        "2, 1, false",
        "6, 2, true",
        "7, 3, false"
    })
    void shouldCheckDiplomaExcellentThreshold(
            int excellentCount, int goodCount, boolean expectedEligible) {
        GradeBook gb = new GradeBook(StudyForm.STATE_FUNDED, 8);
        for (int i = 0; i < excellentCount; i++) {
            gb.addGrade("Отличный предмет " + i, 1, AssessmentType.EXAM, Grade.EXCELLENT);
        }
        for (int i = 0; i < goodCount; i++) {
            gb.addGrade("Хороший предмет " + i, 1, AssessmentType.EXAM, Grade.GOOD);
        }

        assertEquals(expectedEligible, gb.canGetHonorsDiploma());
    }

    /** Tests thesis grade requirement for honors diploma. */
    @ParameterizedTest
    @CsvSource({
        "EXCELLENT, true",
        "GOOD, false",
        "SATISFACTORY, false",
        "UNSATISFACTORY, false"
    })
    void shouldCheckThesisGradeForHonorsDiploma(Grade thesisGrade, boolean expectedEligible) {
        GradeBook gb = new GradeBook(StudyForm.STATE_FUNDED, 8);
        gb.addGrade("Матан", 1, AssessmentType.EXAM, Grade.EXCELLENT);
        gb.addGrade("ООП", 2, AssessmentType.EXAM, Grade.EXCELLENT);
        gb.addGrade("БД", 3, AssessmentType.EXAM, Grade.EXCELLENT);
        gb.addGrade("ВКР", 8, AssessmentType.THESIS, thesisGrade);

        assertEquals(expectedEligible, gb.canGetHonorsDiploma());
    }

    /** Tests honors diploma forecast before thesis is defended. */
    @Test
    void shouldForecastHonorsDiplomaBeforeThesis() {
        GradeBook gb = new GradeBook(StudyForm.STATE_FUNDED, 3);
        gb.addGrade("Матан", 1, AssessmentType.EXAM, Grade.EXCELLENT);
        gb.addGrade("Алгебра", 1, AssessmentType.EXAM, Grade.EXCELLENT);
        gb.addGrade("ООП", 2, AssessmentType.EXAM, Grade.EXCELLENT);
        gb.addGrade("История", 2, AssessmentType.GRADED_CREDIT, Grade.GOOD);

        assertTrue(gb.canGetHonorsDiploma());
    }

    /** Tests that only the latest semester grade per subject counts toward honors diploma. */
    @Test
    void shouldUseLatestGradeForMultiSemesterSubject() {
        GradeBook gb = new GradeBook(StudyForm.STATE_FUNDED, 2);
        gb.addGrade("Матан", 1, AssessmentType.EXAM, Grade.SATISFACTORY);
        assertFalse(gb.canGetHonorsDiploma());

        gb.addGrade("Матан", 2, AssessmentType.EXAM, Grade.EXCELLENT);
        assertTrue(gb.canGetHonorsDiploma());
    }

    /** Tests that exam overrides graded credit in the same semester for the same subject. */
    @Test
    void shouldPreferExamOverGradedCreditInSameSemester() {
        GradeBook gb = new GradeBook(StudyForm.STATE_FUNDED, 4);
        gb.addGrade("БД", 4, AssessmentType.GRADED_CREDIT, Grade.SATISFACTORY);
        gb.addGrade("БД", 4, AssessmentType.EXAM, Grade.EXCELLENT);

        assertTrue(gb.canGetHonorsDiploma());
    }

    /** Tests that any final satisfactory grade disqualifies honors diploma. */
    @ParameterizedTest
    @EnumSource(
            value = AssessmentType.class,
            names = {"EXAM", "GRADED_CREDIT", "PROTECTION_OF_PRACTICE_REPORT"})
    void shouldForbidHonorsDiplomaWithFinalSatisfactory(AssessmentType type) {
        GradeBook gb = new GradeBook(StudyForm.STATE_FUNDED, 4);
        gb.addGrade("Матан", 1, AssessmentType.EXAM, Grade.EXCELLENT);
        gb.addGrade("Алгебра", 1, AssessmentType.EXAM, Grade.EXCELLENT);
        gb.addGrade("ООП", 2, AssessmentType.EXAM, Grade.EXCELLENT);
        gb.addGrade("Проблемный предмет", 3, type, Grade.SATISFACTORY);

        assertFalse(gb.canGetHonorsDiploma());
    }

    /** Tests that non-diploma assessments do not affect honors diploma eligibility. */
    @Test
    void shouldIgnoreNonDiplomaAssessmentsForHonorsDiploma() {
        GradeBook gb = new GradeBook(StudyForm.STATE_FUNDED, 2);
        gb.addGrade("Домашка", 1, AssessmentType.TASK, Grade.SATISFACTORY);
        gb.addGrade("Контрольная", 1, AssessmentType.TEST, Grade.UNSATISFACTORY);
        gb.addGrade("Коллоквиум", 2, AssessmentType.COLLOQUIUM, Grade.SATISFACTORY);
        gb.addGrade("Физра", 2, AssessmentType.PASS_FAIL, Grade.PASSED);

        assertTrue(gb.canGetHonorsDiploma());
    }

    /** Tests that first-semester and tuition students cannot receive increased scholarship. */
    @ParameterizedTest
    @CsvSource({
        "STATE_FUNDED, 1",
        "TUITION, 2"
    })
    void shouldForbidScholarshipInFirstSemesterOrOnTuition(StudyForm studyForm, int semester) {
        GradeBook gb = new GradeBook(studyForm, semester);
        gb.addGrade("Матан", 1, AssessmentType.EXAM, Grade.EXCELLENT);

        assertFalse(gb.canGetIncreasedScholarship());
    }

    /** Tests that scholarship requires session grades in the previous semester. */
    @Test
    void shouldForbidScholarshipWithoutPreviousSessionGrades() {
        GradeBook gb = new GradeBook(StudyForm.STATE_FUNDED, 2);
        assertFalse(gb.canGetIncreasedScholarship());

        gb.addGrade("Домашка", 1, AssessmentType.TASK, Grade.EXCELLENT);
        assertFalse(gb.canGetIncreasedScholarship());
    }

    /** Tests that all-excellent previous session grants increased scholarship. */
    @Test
    void shouldAllowScholarshipWhenPreviousSessionAllExcellentAndPassed() {
        GradeBook gb = new GradeBook(StudyForm.STATE_FUNDED, 2);
        gb.addGrade("Домашка", 1, AssessmentType.TASK, Grade.GOOD);
        gb.addGrade("Матан", 1, AssessmentType.EXAM, Grade.EXCELLENT);
        gb.addGrade("Программирование", 1, AssessmentType.GRADED_CREDIT, Grade.EXCELLENT);
        gb.addGrade("Физкультура", 1, AssessmentType.PASS_FAIL, Grade.PASSED);

        assertTrue(gb.canGetIncreasedScholarship());
    }

    /** Tests that any non-excellent numeric grade in previous session forbids scholarship. */
    @ParameterizedTest
    @EnumSource(
            value = Grade.class,
            names = {"GOOD", "SATISFACTORY", "UNSATISFACTORY"})
    void shouldForbidScholarshipWithNonExcellentGradeInPreviousSession(Grade grade) {
        GradeBook gb = new GradeBook(StudyForm.STATE_FUNDED, 2);
        gb.addGrade("Матан", 1, AssessmentType.EXAM, Grade.EXCELLENT);
        gb.addGrade("Английский", 1, AssessmentType.GRADED_CREDIT, grade);

        assertFalse(gb.canGetIncreasedScholarship());
    }

    /** Tests that fail credit in previous session forbids increased scholarship. */
    @Test
    void shouldForbidScholarshipWithFailCreditInPreviousSession() {
        GradeBook gb = new GradeBook(StudyForm.STATE_FUNDED, 2);
        gb.addGrade("Матан", 1, AssessmentType.EXAM, Grade.EXCELLENT);
        gb.addGrade("БЖД", 1, AssessmentType.PASS_FAIL, Grade.NOT_PASSED);

        assertFalse(gb.canGetIncreasedScholarship());
    }

    private static GradeBook buildGradeBook(
            StudyForm studyForm, int currentSemester, List<Entry> entries) {
        GradeBook gb = new GradeBook(studyForm, currentSemester);
        for (Entry entry : entries) {
            gb.addGrade(
                    entry.subject(),
                    entry.semester(),
                    entry.assessmentType(),
                    entry.grade());
        }
        return gb;
    }
}
