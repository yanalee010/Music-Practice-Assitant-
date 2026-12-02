import java.io.IOException;
import javax.sound.midi.InvalidMidiDataException;
import java.util.ArrayList;
import java.util.Arrays;

public class PerformanceAnalyzer {
    private final MIDIParser referenceParser;
    private final MIDIParser performanceParser;

    private final double[] referenceSequence;
    private final double[] performanceSequence;

    private final DynamicTimeWarping dtw;

    private static final double TIMING_TOLERANCE = 0.05;

    public PerformanceAnalyzer(String referencePath, String performancePath) throws InvalidMidiDataException, IOException {
        referenceParser = new MIDIParser(referencePath);
        performanceParser = new MIDIParser(performancePath);

        referenceSequence = referenceParser.extractOnsetTimes();

        performanceSequence = performanceParser.extractOnsetTimes();

        dtw = new DynamicTimeWarping(referenceSequence, performanceSequence);
    }

    public void printFileComparison() {
        System.out.println("\nREFERENCE FILE");
        referenceParser.printFileInformation();
        System.out.println("\nPERFORMANCE FILE");
        performanceParser.printFileInformation();

        int difference = performanceParser.getNoteCount() - referenceParser.getNoteCount();

        if(difference == 0) {
            System.out.println("\nNote counts match.");
        } else if (difference > 0) {
            System.out.println("\nAdditional note events: " + difference);
        } else {
            System.out.println("\nFewer note events: " + Math.abs(difference));
        }
    }
    public void printSequences() {
        System.out.println("\nReference onset sequence:");
        System.out.println(Arrays.toString(referenceSequence));
        System.out.println("\nPerformance onset sequence:");
        System.out.println(performanceSequence);
    }
    public void printMetrics() {
        System.out.println("PERFORMANCE METRICS");
        System.out.println("------------------------------------");

        System.out.printf("DTW distance: %.4f seconds%n", dtw.calculateDTWDistance());
        System.out.printf("Average aligned deviation: %.4f seconds%n", dtw.calculateMaximumDeviation());
        System.out.println("Alignment path length: " + dtw.getAlignmentPath().size());
    }
    private String classifyDeviation(double deviation) {

        if (Math.abs(deviation) <= TIMING_TOLERANCE) {
            return "Within tolerance";
        } else if (deviation < 0) {
            return "Early";
        } else {
            return "Late";
        }
    }
    public void printAlignmentAnalysis() {
        ArrayList<int[]> path = dtw.getAlignmentPath();

        int onTime = 0;
        int early = 0;
        int late = 0;

        System.out.println("\nALIGNMENT ANALYSIS");
        System.out.println("------------------------------------");
        System.out.printf("%-8s %-8s %-12s %-12s %-12s %-18s%n", "Ref.", "Perf.", "Ref. time", "Perf. time", "Deviation", "Status");

        for(int[]pair : path) {
            int referenceIndex = pair[0];
            int performanceIndex = pair[1];

            double referenceTime = referenceSequence[referenceIndex];
            double performanceTime = performanceSequence[performanceIndex];
            double deviation = performanceTime - referenceTime;

            String status = classifyDeviation(deviation);
            if (Math.abs(deviation) <= TIMING_TOLERANCE) {
                onTime++;
            } else if (deviation < 0) {
                early++;
            } else {
                late++;
            }

            System.out.printf("%-8d %-8d %-12.3f %-12.3f %-+12.3f %-18s%n", referenceIndex + 1, performanceIndex + 1, referenceTime, performanceTime, deviation, status);
        }
        System.out.println("\nTIMING SUMMARY");
        System.out.println("------------------------------------");

        System.out.println("Paris within tolerance: " + onTime);
        System.out.println("Early aligned pairs: " + early);
        System.out.println("Late aligned pairs: " + late);
        printRecommendations(onTime, early, late);
    }
    private void printRecommendations(int onTime, int early, int late) {
        System.out.println("\nPRACTICE RECOMMENDATIONS");
        System.out.println("------------------------------------");
        if(early == 0 && late == 0) {
            System.out.println("Timing is consistent within the selected tolerance.");
        } else {
            if(early > 0) {
                System.out.println("- Practice maintaining a steady tempo.");

                System.out.println("- Avoid rushing through musical passages.");
            }
            if(late >0) {
                System.out.println("- Practice difficult passages at a slower tempo.");

                System.out.println("- Use a metronome to reduce timing delays.");
            }
            if(early > 0 && late > 0) {
                System.out.println("- Focus on rhythmic consistency.");
            }
        }
        if(referenceSequence.length != performanceSequence.length) {
            System.out.println("- Review the difference in note event counts.");
        }
    }
    public void analyzePerformance() {
        System.out.println("\n===================================");
        System.out.println("         MIDI PERFORMANCE ANALYSIS");
        System.out.println("===================================");

        printFileComparison();
        printSequences();
        printMetrics();
        printAlignmentAnalysis();

        System.out.println("\n===================================");
    }
}
