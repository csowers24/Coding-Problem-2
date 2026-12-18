import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.List;

public final class CodingProblem2 {

    /**
     * Matches students to schools by stable matching.
     * Preference entries are IDs, listed from most to least preferred.
     */
    public static List<List<Integer>> matchCapacitated(int[][] studentPrefs, int[][] schoolPrefs, int[] capacities) {
        int studentCount = studentPrefs.length;
        int schoolCount = capacities.length;

        // Store each school's rank for each student; a smaller rank means a better choice.
        int[][] schoolRank = new int[schoolCount][studentCount];
        // Convert each ordered school preference list into direct rank lookups.
        for (int school = 0; school < schoolCount; school++) {
            for (int rank = 0; rank < studentCount; rank++) {
                schoolRank[school][schoolPrefs[school][rank]] = rank;
            }
        }

        // Keep the students each school is currently holding.
        List<List<Integer>> admitted = new ArrayList<List<Integer>>();
        for (int school = 0; school < schoolCount; school++) {
            admitted.add(new ArrayList<Integer>());
        }

        // Track the next school each student should contact and queue all students as initially unmatched.
        int[] nextChoice = new int[studentCount];
        Deque<Integer> freeStudents = new ArrayDeque<Integer>();
        for (int student = 0; student < studentCount; student++) {
            freeStudents.addLast(student);
        }

        // Continue while an unmatched student still has a school to propose to.
        while (!freeStudents.isEmpty()) {
            int student = freeStudents.removeFirst();

            // This student keeps trying schools until accepted or their list is exhausted.
            while (nextChoice[student] < schoolCount) {
                // Use this preference now, then advance so the student will not propose here again.
                int school = studentPrefs[student][nextChoice[student]++];

                List<Integer> schoolAdmits = admitted.get(school);
                // If there is room, the school tentatively accepts this student.
                if (schoolAdmits.size() < capacities[school]) {
                    schoolAdmits.add(student);
                    break;
                }

                // Find the least-preferred student currently admitted; larger ranks are worse.
                int worstIndex = 0;
                for (int i = 1; i < schoolAdmits.size(); i++) {
                    if (schoolRank[school][schoolAdmits.get(i)]
                            > schoolRank[school][schoolAdmits.get(worstIndex)]) {
                        worstIndex = i;
                    }
                }

                // Replace the worst admit only if the new student has a better (smaller) rank.
                int worstAdmit = schoolAdmits.get(worstIndex);
                if (schoolRank[school][student] < schoolRank[school][worstAdmit]) {
                    schoolAdmits.set(worstIndex, student);
                    // The displaced student becomes unmatched and will try their next choice.
                    freeStudents.addLast(worstAdmit);
                    break;
                }
            }
        }

        // Build the result in each school's preference order, not proposal order.
        List<List<Integer>> result = new ArrayList<List<Integer>>();
        for (int school = 0; school < schoolCount; school++) {
            List<Integer> orderedStudents = new ArrayList<Integer>();
            // Walk the school's ranking and keep only students it finally admitted.
            for (int student : schoolPrefs[school]) {
                if (admitted.get(school).contains(student)) {
                    orderedStudents.add(student);
                }
            }
            result.add(orderedStudents);
        }
        return result;
    }

    public static void main(String[] args) {
        // IDs in the preference arrays refer to positions in these name arrays.
        printSample(
                "Sample 1: Multiple students compete for UMN",
                new String[]{"Ava", "Ben", "Sarah", "Daniel", "Eli"},
                new String[]{"UMN", "UW"},
                new int[][]{{0, 1}, {0, 1}, {0, 1}, {0, 1}, {1, 0}},
                new int[][]{{3, 1, 4, 0, 2}, {0, 4, 1, 2, 3}},
                new int[]{3, 2},
                Arrays.asList(Arrays.asList(3, 1, 0), Arrays.asList(4, 2)));

        printSample(
                "Sample 2: UMN has one seat",
                new String[]{"Ava", "Ben", "Sarah", "Daniel"},
                new String[]{"UMN", "UW"},
                new int[][]{{0, 1}, {0, 1}, {0, 1}, {0, 1}},
                new int[][]{{3, 1, 2, 0}, {0, 1, 2, 3}},
                new int[]{1, 3},
                Arrays.asList(Arrays.asList(3), Arrays.asList(0, 1, 2)));

        printSample(
                "Sample 3: UMN, UW, and UMN Duluth",
                new String[]{"Maya", "Noah", "Zoe"},
                new String[]{"UMN", "UW", "UMN Duluth"},
                new int[][]{{0, 1, 2}, {1, 2, 0}, {0, 2, 1}},
                new int[][]{{1, 0, 2}, {0, 2, 1}, {0, 2, 1}},
                new int[]{1, 1, 1},
                Arrays.asList(
                        Arrays.asList(0),
                        Arrays.asList(1),
                        Arrays.asList(2)));
    }

    private static void printSample(String title, String[] studentNames, String[] schoolNames, int[][] studentPrefs,
                                    int[][] schoolPrefs, int[] capacities, List<List<Integer>> expected) {
        System.out.println("\n" + title);
        System.out.println("Students: " + Arrays.toString(studentNames));
        System.out.println("Student preferences (most preferred first):");
        // Convert each student's school IDs to names for readable output.
        for (int student = 0; student < studentPrefs.length; student++) {
            System.out.println("  " + studentNames[student] + ": "
                    + namesForIds(studentPrefs[student], schoolNames));
        }
        System.out.println("School preferences (most preferred student first):");
        // Show each school's ranking and capacity.
        for (int school = 0; school < schoolPrefs.length; school++) {
            System.out.println("  " + schoolNames[school] + " (capacity "
                    + capacities[school] + "): "
                    + namesForIds(schoolPrefs[school], studentNames));
        }

        System.out.println("Expected matches:");
        printAssignments(expected, schoolNames, studentNames, capacities);
        System.out.println("Actual matches:");
        // Run the algorithm and print its result beside the expected assignments.
        printAssignments(
                matchCapacitated(studentPrefs, schoolPrefs, capacities),
                schoolNames, studentNames, capacities);
    }

    private static List<String> namesForIds(int[] ids, String[] names) {
        List<String> result = new ArrayList<String>();
        // Replace each numeric ID with the corresponding readable name.
        for (int id : ids) {
            result.add(names[id]);
        }
        return result;
    }

    private static void printAssignments(List<List<Integer>> assignments, String[] schoolNames, String[] studentNames, int[] capacities) {
        // Print one line for each school's final assigned students.
        for (int school = 0; school < assignments.size(); school++) {
            List<String> assignedNames = new ArrayList<String>();
            // Convert this school's assigned student IDs to names.
            for (int student : assignments.get(school)) {
                assignedNames.add(studentNames[student]);
            }
            System.out.println("  " + schoolNames[school] + " (capacity "
                    + capacities[school] + "): " + assignedNames);
        }
    }
}
