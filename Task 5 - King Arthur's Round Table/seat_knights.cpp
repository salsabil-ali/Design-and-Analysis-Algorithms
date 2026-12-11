#include <cstdio>
#include <vector>

using namespace std;

// Returns a valid circular seating starting with knight 0, or an empty vector if none exists.
vector<int> seatKnights(int n, const vector<vector<bool>>& friends) {
    if (n < 3) return {};

    int full = (1 << n) - 1;
    vector<vector<bool>> dp(1 << n, vector<bool>(n, false));
    dp[1][0] = true; // Start with knight 0

    // Fill DP table: dp[mask][last] = can seat `mask` ending at `last`
    for (int mask = 1; mask <= full; mask += 2) { // step by 2 since bit 0 (knight 0) is always set
        for (int last = 1; last < n; ++last) {
            if (!(mask & (1 << last))) continue;    // last knight not in mask
            int prevMask = mask ^ (1 << last);      // Get previous mask without `last`
            /*
                condition: if there exists a `prev` knight in `prevMask` such that:
                1. dp[prevMask][prev] is true (the previous configuration is valid
                2. friends[prev][last] is true (the previous knight and the last knight are friends)
            */
            for (int prev = 0; prev < n; ++prev) {
                if ((prevMask & (1 << prev)) && dp[prevMask][prev] && friends[prev][last]) {
                    dp[mask][last] = true;
                    break;
                }
            }
        }
    }

    // Find a valid closing knight and reconstruct the seating backwards
    for (int last = 1; last < n; ++last) {
        if (dp[full][last] && friends[last][0]) {
            vector<int> seating(n);
            int mask = full, cur = last;

            for (int i = n - 1; i >= 1; --i) {  // Fill seating from the back
                seating[i] = cur;
                int prevMask = mask ^ (1 << cur);   // Remove current knight from mask
                // Find the previous knight which has 1 with the prevMask and is a friend of the current knight
                for (int prev = 0; prev < n; ++prev) {
                    if ((prevMask & (1 << prev)) && dp[prevMask][prev] && friends[prev][cur]) {
                        mask = prevMask;
                        cur = prev;
                        break;
                    }
                }
            }
            seating[0] = 0;
            return seating;
        }
    }

    return {}; // No valid seating found
}

void runTest(int n, const vector<vector<bool>>& friends) {
    vector<int> seating = seatKnights(n, friends);
    if (seating.empty()) {
        printf("no seating found\n");
    } else {
        for (int knight : seating) printf("%d ", knight);
        printf("\n");
    }
}

int main() {
    // Test case 1: n = 4 Knights & 4x4 adjacency matrix
    runTest(4, {
            {0, 1, 0, 1},
            {1, 0, 1, 0},
            {0, 1, 0, 1},
            {1, 0, 1, 0}
    });

    // Test case 2: n = 5 Knights & 5x5 adjacency matrix
    runTest(5, {
            {0, 1, 1, 0, 1},
            {1, 0, 1, 1, 1},
            {1, 1, 0, 1, 0},
            {0, 1, 1, 0, 1},
            {1, 1, 0, 1, 0}
    });

    // Test case 3: n = 3 Knights & 3x3 adjacency matrix
    runTest(3, {
            {0, 1, 1},
            {1, 0, 1},
            {1, 1, 0}
    });

    return 0;
}
