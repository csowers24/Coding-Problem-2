import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.List;

public final class CodingProblem2 {


    public static List<List<Integer>> matchCapacitated(int[][] studentPrefs, int[][] schoolPrefs, int[] capacities) {
        int studentCount = studentPrefs.length;
        int schoolCount = capacities.length;
        int[][] schoolRank = new int[schoolCount][studentCount];
        for (int school = 0; school < schoolCount; school++) {
            for (int rank = 0; rank < studentCount; rank++) {
                schoolRank[school][schoolPrefs[school][rank]] = rank;
            }
        }

        List<List<Integer>> admitted = new ArrayList<List<Integer>>();
        for (int school = 0; school < schoolCount; school++) {
            admitted.add(new ArrayList<Integer>());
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

                List<Integer> schoolAdmits = admitted.get(school);
                if (schoolAdmits.size() < capacities[school]) {
                    schoolAdmits.add(student);
                    break;
                }

                int worstIndex = 0;
                for (int i = 1; i < schoolAdmits.size(); i++) {
                    if (schoolRank[school][schoolAdmits.get(i)]
                            > schoolRank[school][schoolAdmits.get(worstIndex)]) {
                        worstIndex = i;
                    }
                }

                int worstAdmit = schoolAdmits.get(worstIndex);
                if (schoolRank[school][student] < schoolRank[school][worstAdmit]) {
                    schoolAdmits.set(worstIndex, student);
                    freeStudents.addLast(worstAdmit);
                    break;
                }
            }
        }

        List<List<Integer>> result = new ArrayList<List<Integer>>();
        for (int school = 0; school < schoolCount; school++) {
            List<Integer> orderedStudents = new ArrayList<Integer>();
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
                new int[]{0, 1, 2},
                Arrays.asList(
                        Arrays.<Integer>asList(),
                        Arrays.asList(0),
                        Arrays.asList(2, 1)));
    }

    private static void printSample(
            String title,
            String[] studentNames,
            String[] schoolNames,
            int[][] studentPrefs,
            int[][] schoolPrefs,
            int[] capacities,
            List<List<Integer>> expected) {
        System.out.println("\n" + title);
        System.out.println("Students: " + Arrays.toString(studentNames));
        System.out.println("Student preferences (most preferred first):");
        for (int student = 0; student < studentPrefs.length; student++) {
            System.out.println("  " + studentNames[student] + ": "
                    + namesForIds(studentPrefs[student], schoolNames));
        }
        System.out.println("School preferences (most preferred student first):");
        for (int school = 0; school < schoolPrefs.length; school++) {
            System.out.println("  " + schoolNames[school] + " (capacity "
                    + capacities[school] + "): "
                    + namesForIds(schoolPrefs[school], studentNames));
        }

        System.out.println("Expected matches:");
        printAssignments(expected, schoolNames, studentNames, capacities);
        System.out.println("Actual matches:");
        printAssignments(
                matchCapacitated(studentPrefs, schoolPrefs, capacities),
                schoolNames, studentNames, capacities);
    }

    private static List<String> namesForIds(int[] ids, String[] names) {
        List<String> result = new ArrayList<String>();
        for (int id : ids) {
            result.add(names[id]);
        }
        return result;
    }

    private static void printAssignments(
            List<List<Integer>> assignments,
            String[] schoolNames,
            String[] studentNames,
            int[] capacities) {
        for (int school = 0; school < assignments.size(); school++) {
            List<String> assignedNames = new ArrayList<String>();
            for (int student : assignments.get(school)) {
                assignedNames.add(studentNames[student]);
            }
            System.out.println("  " + schoolNames[school] + " (capacity "
                    + capacities[school] + "): " + assignedNames);
        }
    }
}
