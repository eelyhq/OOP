package org.example;

/** Application entry point. */
public class App {
    /** Demonstrates GradeBook calculations. */
    public static void main(String[] args) {
        GradeBook gradeBook = new GradeBook(StudyForm.TUITION, 3);
        gradeBook.addGrade("Математический анализ", 1, AssessmentType.EXAM, Grade.GOOD);
        gradeBook.addGrade(
                "Программирование", 1, AssessmentType.GRADED_CREDIT, Grade.SATISFACTORY);
        gradeBook.addGrade("Математический анализ", 2, AssessmentType.EXAM, Grade.EXCELLENT);
        gradeBook.addGrade("ООП", 2, AssessmentType.EXAM, Grade.EXCELLENT);
        gradeBook.addGrade("Физическая культура", 2, AssessmentType.PASS_FAIL, Grade.PASSED);

        System.out.printf("Средний балл: %.2f%n", gradeBook.calculateCurrentAverageGrade());
        System.out.println("Перевод на бюджет: " + gradeBook.canTransferToStateFunded());
        System.out.println("Шанс на красный диплом: " + gradeBook.canGetHonorsDiploma());
        System.out.println("Повышенная стипендия: " + gradeBook.canGetIncreasedScholarship());
    }
}
