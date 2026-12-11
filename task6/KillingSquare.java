package task6;

import java.util.Arrays;
import java.util.HashMap;

public class KillingSquare {

    private int n;
    private int T;
    private int S;

    private boolean[][] breaks;

    private HashMap<String, Integer> dp;
    private HashMap<String, Integer> choice;

    public int[][] breakAllSquares(int n) {

        this.n = n;

        T = 2 * n * (n + 1);
        S = n * (n + 1) * (2 * n + 1) / 6;

        breaks = new boolean[T][S];

        dp = new HashMap<>();
        choice = new HashMap<>();

        // Determine which squares each toothpick breaks
        int s = 0;

        for (int k = 1; k <= n; k++) {
            for (int r = 0; r <= n - k; r++) {
                for (int c = 0; c <= n - k; c++) {

                    for (int j = 0; j < k; j++) {

                        // Top boundary
                        breaks[r * n + c + j][s] = true;

                        // Bottom boundary
                        breaks[(r + k) * n + c + j][s] = true;

                        // Left boundary
                        breaks[n * (n + 1)
                                + (r + j) * (n + 1) + c][s] = true;

                        // Right boundary
                        breaks[n * (n + 1)
                                + (r + j) * (n + 1) + c + k][s] = true;
                    }

                    s++;
                }
            }
        }

        // Initially, all squares are intact
        boolean[] broken = new boolean[S];

        int minimum = solve(broken);

        // Reconstruct the optimal solution
        int[][] removedToothpicks = new int[minimum][2];

        for (int i = 0; i < minimum; i++) {

            String state = Arrays.toString(broken);

            int t = choice.get(state);

            removedToothpicks[i] = getCoordinates(t);

            for (int j = 0; j < S; j++) {
                if (breaks[t][j]) {
                    broken[j] = true;
                }
            }
        }

        return removedToothpicks;
    }

    private int solve(boolean[] broken) {

        int square = firstIntactSquare(broken);

        // Base case: all squares are broken
        if (square == -1) {
            return 0;
        }

        String state = Arrays.toString(broken);

        // Memoization
        if (dp.containsKey(state)) {
            return dp.get(state);
        }

        int minimum = T + 1;

        for (int t = 0; t < T; t++) {

            // Only consider toothpicks of the intact square
            if (!breaks[t][square]) {
                continue;
            }

            boolean[] next = broken.clone();

            // Break all squares affected by this toothpick
            for (int s = 0; s < S; s++) {
                if (breaks[t][s]) {
                    next[s] = true;
                }
            }

            int cost = 1 + solve(next);

            if (cost < minimum) {
                minimum = cost;
                choice.put(state, t);
            }
        }

        dp.put(state, minimum);

        return minimum;
    }

    private int firstIntactSquare(boolean[] broken) {

        for (int s = 0; s < S; s++) {
            if (!broken[s]) {
                return s;
            }
        }

        return -1;
    }

    private int[] getCoordinates(int t) {

        int horizontalCount = n * (n + 1);

        if (t < horizontalCount) {
            return new int[]{
                2 * (t / n),
                2 * (t % n) + 1
            };
        }

        t -= horizontalCount;

        return new int[]{
            2 * (t / (n + 1)) + 1,
            2 * (t % (n + 1))
        };
    }
}