import java.util.ArrayList;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

public class MusicPracticeAssistantTest {

    private static int passed = 0;
    private static int failed = 0;
    private static final double EPSILON = 0.000001;

    private static void check(String name, boolean condition) {
        if (condition) {
            System.out.println("[PASS] " + name);
            passed++;
        } else {
            System.out.println("[FAIL] " + name);
            failed++;
        }
    }

    private static boolean approximatelyEqual(double a, double b) {
        return Math.abs(a - b) < EPSILON;
    }

    private static void expectException(String name, Runnable action) {
        try {
            action.run();
            check(name, false);
        } catch (IllegalArgumentException e) {
            check(name, true);
        }
    }

    private static String captureOutput(Runnable action) {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        PrintStream originalOutput = System.out;

        try {
            System.setOut(new PrintStream(buffer));
            action.run();
        } finally {
            System.setOut(originalOutput);
        }

        return buffer.toString();
    }
    // The testing of PracticeTask

    private static void testPracticeTask() {

        System.out.println("\n--- 1. PRACTICE TASK TESTS ---");

        PracticeTask task = new PracticeTask("Scales", 10, 8);

        check("T01: Valid task creation", task.name.equals("Scales") && task.duration == 10 && task.value == 8);
        check("T02: Correct priority calculation", approximatelyEqual(task.getPriority(), 0.8));
        expectException("T03: Invalid task duration", () -> new PracticeTask("Scales", 0, 8));
    }
    // The testing of custom heap

    private static void testHeap() {

        System.out.println("\n--- 2. CUSTOM HEAP TESTS ---");

        PracticeTaskHeap heap = new PracticeTaskHeap();

        PracticeTask scales = new PracticeTask("Scales", 10, 8);
        PracticeTask reading = new PracticeTask("Sight-reading", 20, 14);
        PracticeTask passage = new PracticeTask("Difficult passage", 30, 20);

        heap.insert(passage);
        heap.insert(scales);
        heap.insert(reading);

        check("T04: Heap insertion and size", heap.size() == 3 && !heap.isEmpty());
        check("T05: Maximum priority extraction", heap.extractMax() == scales);

        PracticeTaskHeap copy = heap.copy();
        copy.extractMax();
        check("T06: Heap copy independence", heap.size() == 2 && copy.size() == 1);
    }
    //Greedy testing

    private static void testGreedy() {

        System.out.println("\n--- 3. GREEDY ALGORITHM TESTS ---");

        GreedyScheduler greedy = new GreedyScheduler();

        greedy.addTask(new PracticeTask("Scales", 10, 8));
        greedy.addTask(new PracticeTask("Sight-reading", 20, 14));
        greedy.addTask(new PracticeTask("Difficult passage", 30, 20));

        String output = captureOutput(() -> greedy.createSchedule(50));

        check("T07: Expected greedy task selection", output.contains("Scales") && output.contains("Sight-reading") && !output.contains("Difficult passage"));

        String limitedOutput = captureOutput(() -> greedy.createSchedule(10));

        check("T08: Greedy time constraint", limitedOutput.contains("Scales") && !limitedOutput.contains("Sight-reading") && !limitedOutput.contains("Difficult passage"));
    }
    //Dynamic Programming testing

    private static void testDynamicProgramming() {

        System.out.println("\n--- 4. DYNAMIC PROGRAMMING TESTS ---");

        DynamicProgrammingScheduler dp = new DynamicProgrammingScheduler();

        dp.addTask(new PracticeTask("Scales", 10, 8));
        dp.addTask(new PracticeTask("Sight-reading", 20, 14));
        dp.addTask(new PracticeTask("Difficult passage", 30, 20));

        check("T09: Optimal practice value", dp.calculateOptimalValue(50) == 34);

        ArrayList<PracticeTask> selected = dp.getSelectedTasks(50);

        int totalDuration = 0;
        int totalValue = 0;

        boolean hasReading = false;
        boolean hasPassage = false;

        for (PracticeTask task : selected) {
            totalDuration += task.duration;
            totalValue += task.value;

            if (task.name.equals("Sight-reading")) {
                hasReading = true;
            }

            if (task.name.equals("Difficult passage")) {
                hasPassage = true;
            }
        }

        check("T10: Optimal task reconstruction", selected.size() == 2 && totalDuration == 50 && totalValue == 34 && hasReading && hasPassage);
        check("T11: Insufficient practice time", dp.calculateOptimalValue(5) == 0 && dp.getSelectedTasks(5).isEmpty());
    }

    //DTW Testing

    private static void testDTW() {

        System.out.println("\n--- 5. DYNAMIC TIME WARPING TESTS ---");
        DynamicTimeWarping identical = new DynamicTimeWarping(new double[]{1.0, 2.0, 3.0, 4.0}, new double[]{1.0, 2.0, 3.0, 4.0});
        check("T12: Identical sequences", approximatelyEqual(identical.calculateDTWDistance(), 0));
        DynamicTimeWarping different = new DynamicTimeWarping(new double[]{1.0, 2.0, 3.0, 4.0}, new double[]{1.0, 1.8, 2.9, 4.2});
        check("T13: Different sequences", approximatelyEqual(different.calculateDTWDistance(), 0.5) && approximatelyEqual(different.calculateNormalizedDistance(), 0.125) && approximatelyEqual(different.calculateMaximumDeviation(), 0.2));
        DynamicTimeWarping unequal = new DynamicTimeWarping(new double[]{1.0, 2.0, 3.0}, new double[]{1.0, 2.0, 2.0, 3.0});

        ArrayList<int[]> path = unequal.getAlignmentPath();
        check("T14: Unequal sequence lengths", approximatelyEqual(unequal.calculateDTWDistance(), 0) && path.size() == 4 && path.get(0)[0] == 0 && path.get(0)[1] == 0 && path.get(3)[0] == 2 && path.get(3)[1] == 3);
        expectException("T15: Invalid sequence input",() -> new DynamicTimeWarping(new double[]{}, new double[]{1.0, 2.0}));
    }
    //Testing of MIDI parser

    private static void testMIDIParser() {

        System.out.println("\n--- 6. MIDI PARSER TESTS ---");

        try {
            MIDIParser parser = new MIDIParser("midi/01_reference.mid");

            check("T16: MIDI note extraction", parser.getNoteCount() == 8);

            check("T17: MIDI tempo detection", approximatelyEqual(parser.getBPM(), 120));

            double[] onsets = parser.extractOnsetTimes();

            boolean correctOnsets = onsets.length == 8;

            for (int i = 0; i < onsets.length; i++) {
                if (!approximatelyEqual(onsets[i], i * 0.5)) {
                    correctOnsets = false;
                }
            }

            check("T18: MIDI onset time conversion", correctOnsets);

        } catch (Exception e) {
            System.out.println("MIDI error: " + e.getMessage());

            check("T16: MIDI note extraction", false);
            check("T17: MIDI tempo detection", false);
            check("T18: MIDI onset time conversion", false);
        }
    }
    //Testing of Performance Analysis integration

    private static void testPerformanceAnalysis() {

        System.out.println("\n--- 7. PERFORMANCE ANALYSIS TESTS ---");

        try {
            MIDIParser reference = new MIDIParser("midi/01_reference.mid");
            MIDIParser performance = new MIDIParser("midi/02_identical.mid");
            DynamicTimeWarping dtw = new DynamicTimeWarping(reference.extractOnsetTimes(), performance.extractOnsetTimes());
            PerformanceAnalyzer analyzer = new PerformanceAnalyzer("midi/01_reference.mid", "midi/02_identical.mid");
            String output = captureOutput(() -> analyzer.analyzePerformance());
            check("T19: Identical MIDI performance analysis", approximatelyEqual(dtw.calculateDTWDistance(), 0) && approximatelyEqual(dtw.calculateMaximumDeviation(), 0) && !output.trim().isEmpty());
        } catch (Exception e) {
            check("T19: Identical MIDI performance analysis", false);
            System.out.println(e.getMessage());
        }

        try {
            MIDIParser reference =  new MIDIParser("midi/01_reference.mid");

            MIDIParser performance = new MIDIParser("midi/07_late_notes.mid");

            DynamicTimeWarping dtw = new DynamicTimeWarping(reference.extractOnsetTimes(), performance.extractOnsetTimes());

            PerformanceAnalyzer analyzer = new PerformanceAnalyzer("midi/01_reference.mid", "midi/07_late_notes.mid");

            String output = captureOutput(() -> analyzer.analyzePerformance());

            check("T20: Late MIDI performance analysis",approximatelyEqual(dtw.calculateDTWDistance(), 7.0 / 12.0) && approximatelyEqual(dtw.calculateMaximumDeviation(), 1.0 / 12.0) && !output.trim().isEmpty());
        } catch (Exception e) {
            check("T20: Late MIDI performance analysis", false);
            System.out.println(e.getMessage());
        }
    }
    //Testing Main java
    public static void main(String[] args) {

        System.out.println("========================================");
        System.out.println("  MUSIC PRACTICE ASSISTANT - TESTING");
        System.out.println("========================================");

        testPracticeTask();
        testHeap();
        testGreedy();
        testDynamicProgramming();
        testDTW();
        testMIDIParser();
        testPerformanceAnalysis();

        int total = passed + failed;
        double successRate = (double) passed / total * 100;

        System.out.println("\n========================================");
        System.out.println("             TEST SUMMARY");
        System.out.println("========================================");

        System.out.println("Total tests: " + total);
        System.out.println("Passed: " + passed);
        System.out.println("Failed: " + failed);

        System.out.printf("Success rate: %.2f%%%n", successRate);

        if (failed == 0) {
            System.out.println("All tests passed successfully!");
        } else {
            System.out.println("Some tests require further investigation.");
        }

        System.out.println("========================================");
    }
}
