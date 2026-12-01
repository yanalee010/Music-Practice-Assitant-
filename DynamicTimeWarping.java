import java.util.ArrayList;
import java.util.Collections;

public class DynamicTimeWarping {
    private double[] referenceSequence;
    private double[] performanceSequence;
    private double[][] costMatrix;

    public DynamicTimeWarping(double[] referenceSequence, double[] performanceSequence) {
        if(referenceSequence == null || performanceSequence == null) {
            throw new IllegalArgumentException("Sequences cannot be null.");
        }

        if(referenceSequence.length == 0 || performanceSequence.length == 0) {
            throw new IllegalArgumentException("Sequences cannot be empty.");
        }
        for(double value : referenceSequence) {
            if(!Double.isFinite(value)) {
                throw new IllegalArgumentException("Reference sequence contains an invalid number.");
            }
        }
        for (double value : performanceSequence){
            if(!Double.isFinite(value)) {
                throw new IllegalArgumentException("Performance sequence contains an invalid number.");
            }
        }
        this.referenceSequence = referenceSequence.clone();
        this.performanceSequence = performanceSequence.clone();
    }
    public int getReferenceLength() {
        return referenceSequence.length;
    }
    public int getPerformanceLength() {
        return performanceSequence.length;
    }
    private double calculateDistance(double reference, double performance) {
        return Math.abs(reference - performance);
    }
    private double[][] buildCostMatrix() {
        int n = referenceSequence.length;
        int m = performanceSequence.length;
        double[][] costMatrix = new double[n+1][m+1];

        for(int i = 0; i <= n; i++) {
            for(int j = 0; j <= m; j++) {
                costMatrix[i][j] = Double.POSITIVE_INFINITY;
            }
        }
        costMatrix[0][0] = 0;
        for(int i = 1; i <= n; i++){
            for(int j = 1; j <= m; j++) {
                double distance = calculateDistance(referenceSequence[i-1], performanceSequence[j-1]);
                double minimumPreviousCost = Math.min(costMatrix[i-1][j-1], Math.min(costMatrix[i-1][j], costMatrix[i][j-1]));
                costMatrix[i][j] = distance + minimumPreviousCost;
            }
        }
        return costMatrix;
    }
    private double[][] getCostMatrix() {
        if (costMatrix == null) {
            costMatrix = buildCostMatrix();
        }
        return costMatrix;
    }
    public double calculateDTWDistance() {
        double[][] matrix = getCostMatrix();
        return matrix[referenceSequence.length][performanceSequence.length];
    }

    public ArrayList<int[]> getAlignmentPath() {

        double[][] costMatrix = getCostMatrix();

        ArrayList<int[]> path = new ArrayList<>();

        int i = referenceSequence.length;
        int j = performanceSequence.length;

        while (i > 0 && j > 0) {

            path.add(new int[]{i - 1, j - 1});

            double diagonal = costMatrix[i - 1][j - 1];
            double up = costMatrix[i - 1][j];
            double left = costMatrix[i][j - 1];

            if (diagonal <= up && diagonal <= left) {
                i--;
                j--;
            } else if (up <= left) {
                i--;
            } else {
                j--;
            }
        }

        Collections.reverse(path);

        return path;
    }
    public double calculateNormalizedDistance(){
        int pathLength = getAlignmentPath().size();

        return calculateDTWDistance() / pathLength;
    }
    public double calculateMaximumDeviation() {
        double maximumDeviation = 0;
        for(int[] pair : getAlignmentPath()) {
            double deviation = calculateDistance(referenceSequence[pair[0]], performanceSequence[pair[1]]);
            if(deviation > maximumDeviation) {
                maximumDeviation = deviation;
            }
        }
        return maximumDeviation;
    }
}
