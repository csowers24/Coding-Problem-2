import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Deque;
import java.util.List;
import java.util.PriorityQueue;

public final class CodingProblem2 {

    /**
     * Student-proposing Gale-Shapley matching with school capacities.
     * Preference values are IDs: lower ranking index means stronger preference.
     */
    public static List<List<Integer>> matchCapacitated(
            int[][] studentPrefs, int[][] schoolPrefs, int[] capacities) {
        validateInputs(studentPrefs, schoolPrefs, capacities);

        int studentCount = studentPrefs.length;
        int schoolCount = capacities.length;
        int[][] schoolRank = new int[schoolCount][studentCount];
        for (int school = 0; school < schoolCount; school++) {
            for (int rank = 0; rank < studentCount; rank++) {
                schoolRank[school][schoolPrefs[school][rank]] = rank;
            }
        }

        List<PriorityQueue<Integer>> admitted = new ArrayList<PriorityQueue<Integer>>();
        for (int school = 0; school < schoolCount; school++) {
            final int schoolId = school;
            admitted.add(new PriorityQueue<Integer>(
                    Math.max(1, capacities[school]),
                    (first, second) -> Integer.compare(
                            schoolRank[schoolId][second], schoolRank[schoolId][first])));
        }

        int[] nextChoice = new int[studentCount];
        Deque<Integer> freeStudents = new ArrayDeque<Integer>();
        for (int student = 0; student < studentCount; student++) {
            freeStudents.addLast(student);
        }

        while (!freeStudents.isEmpty()) {
            int student = freeStudents.removeFirst();

            while (nextChoice[student] < schoolCount) {
                int school = studentPrefs[student][nextChoice[student]++];
                if (capacities[school] == 0) {
                    continue;
                }

                PriorityQueue<Integer> schoolAdmits = admitted.get(school);
                if (schoolAdmits.size() < capacities[school]) {
                    schoolAdmits.add(student);
                    break;
                }

                int worstAdmit = schoolAdmits.peek();
                if (schoolRank[school][student] < schoolRank[school][worstAdmit]) {
                    schoolAdmits.remove();
                    schoolAdmits.add(student);
                    freeStudents.addLast(worstAdmit);
                    break;
                }
            }
        }

        List<List<Integer>> result = new ArrayList<List<Integer>>();
        for (int school = 0; school < schoolCount; school++) {
            List<Integer> students = new ArrayList<Integer>(admitted.get(school));
            final int schoolId = school;
            students.sort(Comparator.comparingInt(
                    student -> schoolRank[schoolId][student]));
            result.add(students);
        }
        return result;
    }

    private static void validateInputs(
            int[][] studentPrefs, int[][] schoolPrefs, int[] capacities) {
        if (studentPrefs == null || schoolPrefs == null || capacities == null
                || studentPrefs.length == 0 || capacities.length == 0) {
            throw new IllegalArgumentException("Inputs must be non-empty.");
        }

        int studentCount = studentPrefs.length;
        int schoolCount = capacities.length;
        if (schoolPrefs.length != schoolCount) {
            throw new IllegalArgumentException(
                    "schoolPrefs length must match the number of schools.");
        }
        for (int student = 0; student < studentCount; student++) {
            validateRanking(studentPrefs[student], schoolCount,
                    "Each student must rank every school exactly once.");
        }
        for (int school = 0; school < schoolCount; school++) {
            validateRanking(schoolPrefs[school], studentCount,
                    "Each school must rank every student exactly once.");
            if (capacities[school] < 0) {
                throw new IllegalArgumentException("Capacities must be non-negative.");
            }
        }
    }

    private static void validateRanking(int[] ranking, int size, String message) {
        if (ranking == null || ranking.length != size) {
            throw new IllegalArgumentException(message);
        }
        boolean[] seen = new boolean[size];
        for (int value : ranking) {
            if (value < 0 || value >= size || seen[value]) {
                throw new IllegalArgumentException(message);
            }
            seen[value] = true;
        }
    }

    public static void main(String[] args) {
        int[][] studentPrefs = {
                {0, 1},
                {0, 1},
                {0, 1},
                {0, 1},
                {1, 0}
        };
        int[][] schoolPrefs = {
                {3, 1, 4, 0, 2},
                {0, 4, 1, 2, 3}
        };
        int[] capacities = {3, 2};
        List<List<Integer>> expected = Arrays.asList(
                Arrays.asList(3, 1, 0),
                Arrays.asList(4, 2));

        System.out.println("Input:");
        System.out.println("Student preferences: " + Arrays.deepToString(studentPrefs));
        System.out.println("School preferences: " + Arrays.deepToString(schoolPrefs));
        System.out.println("Capacities: " + Arrays.toString(capacities));
        System.out.println("Expected output (students per school): " + expected);
        List<List<Integer>> result =
                matchCapacitated(studentPrefs, schoolPrefs, capacities);
        System.out.println("Actual output (students per school): " + result);
    }
}
