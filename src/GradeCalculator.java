public class GradeCalculator {

    private Student student;
    private static final int NUM_SUBJECTS = 6;

    public GradeCalculator(Student student) {
        this.student = student;
    }

    public int calculateTotal() {
        int total = 0;
        for (int m : student.getMarks()) total += m;
        return total;
    }

    public double calculateAverage() {
        return (double) calculateTotal() / NUM_SUBJECTS;
    }

    public double calculatePercentage() {
        return calculateAverage(); // out of 100
    }

    public int highestMark() {
        int max = student.getMarks()[0];
        for (int m : student.getMarks()) if (m > max) max = m;
        return max;
    }

    public int lowestMark() {
        int min = student.getMarks()[0];
        for (int m : student.getMarks()) if (m < min) min = m;
        return min;
    }

    public String calculateGrade() {
        double avg = calculateAverage();
        if (avg >= 90) return "A";
        else if (avg >= 80) return "B";
        else if (avg >= 70) return "C";
        else if (avg >= 60) return "D";
        else return "F";
    }

    public String calculateResult() {
        return calculateAverage() >= 60 ? "PASS" : "FAIL";
    }

    public String remarks() {
        double avg = calculateAverage();
        if (avg >= 90) return "Excellent";
        else if (avg >= 80) return "Very Good";
        else if (avg >= 70) return "Good";
        else if (avg >= 60) return "Satisfactory";
        else return "Needs Improvement";
    }
}