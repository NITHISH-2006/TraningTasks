package day17.set3.learner;

public record LearnerProgress(int learnerId, String name, String course,
                              int completedLessons, int totalLessons, double percent) {
}
