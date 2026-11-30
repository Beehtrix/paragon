/*
 * Copyright 2026 Isha Agrawal
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package io.paragon.cli.report;

import io.paragon.cli.runner.TestRunner;

/**
 * Console reporter that prints human-readable test results.
 * Outputs results to stdout with colors, icons, boxed panels and a progress bar.
 */
public class ConsoleReporter {
    // Reset
    private static final String RESET = "\u001B[0m";
    private static final String BOLD = "\u001B[1m";
    private static final String DIM = "\u001B[2m";

    // Foreground colors
    private static final String GREEN = "\u001B[32m";
    private static final String RED = "\u001B[31m";
    private static final String YELLOW = "\u001B[33m";
    private static final String BLUE = "\u001B[34m";
    private static final String CYAN = "\u001B[36m";
    private static final String GRAY = "\u001B[90m";
    private static final String WHITE = "\u001B[97m";

    // Bright / bold variants used for emphasis
    private static final String B_GREEN = "\u001B[1;32m";
    private static final String B_RED = "\u001B[1;31m";
    private static final String B_CYAN = "\u001B[1;36m";
    private static final String B_WHITE = "\u001B[1;97m";

    private static final int WIDTH = 64;

    /**
     * Reports test results to console.
     *
     * @param result the test run results
     */
    public void report(TestRunner.TestRunResult result) {
        printHeader();

        for (TestRunner.TestCaseResult caseResult : result.getTestCaseResults()) {
            reportTestCase(caseResult);
        }

        printSummary(result);
    }

    // ---------------------------------------------------------------------
    // Header
    // ---------------------------------------------------------------------

    private void printHeader() {
        System.out.println();
        System.out.println(CYAN + "╭" + "─".repeat(WIDTH - 2) + "╮" + RESET);
        System.out.println(CYAN + "│" + RESET + center(B_WHITE + "TEST RESULTS" + RESET, "TEST RESULTS".length(), WIDTH - 2) + CYAN + "│" + RESET);
        System.out.println(CYAN + "╰" + "─".repeat(WIDTH - 2) + "╯" + RESET);
    }

    // ---------------------------------------------------------------------
    // Per-test-case reporting
    // ---------------------------------------------------------------------

    private void reportTestCase(TestRunner.TestCaseResult caseResult) {
        boolean passed = caseResult.isPassed();
        String badge = passed ? (B_GREEN + " PASS " + RESET) : (B_RED + " FAIL " + RESET);
        String icon = passed ? (GREEN + "✓" + RESET) : (RED + "✗" + RESET);
        int passedCount = caseResult.getPassedCount();
        int total = caseResult.getTotalCount();

        System.out.println();
        System.out.println(badgeBg(passed) + " " + icon + " " + BOLD + caseResult.getName() + RESET
                + "  " + GRAY + "(" + passedCount + "/" + total + " assertions)" + RESET);

        if (caseResult.getError() != null) {
            System.out.println("   " + RED + "⚠ " + caseResult.getError() + RESET);
            return;
        }

        for (TestRunner.AssertionResult assertResult : caseResult.getAssertionResults()) {
            reportAssertion(assertResult);
        }

        printMiniProgressBar(passedCount, total);
    }

    private String badgeBg(boolean passed) {
        // Returns a colored vertical bar as a left-accent instead of a background (more portable across terminals)
        return passed ? (GREEN + "▎" + RESET) : (RED + "▎" + RESET);
    }

    private void reportAssertion(TestRunner.AssertionResult assertResult) {
        if (assertResult.isPassed()) {
            System.out.println("     " + GREEN + "✓" + RESET + " " + DIM + assertResult.getType() + RESET);
        } else {
            System.out.println("     " + RED + "✗" + RESET + " " + assertResult.getType());
            if (assertResult.getError() != null) {
                System.out.println("       " + YELLOW + "↳ " + assertResult.getError() + RESET);
            }
        }
    }

    private void printMiniProgressBar(int passed, int total) {
        if (total == 0) return;
        int barWidth = 24;
        int filled = (int) Math.round((double) passed / total * barWidth);
        String color = passed == total ? GREEN : (passed == 0 ? RED : YELLOW);

        StringBuilder bar = new StringBuilder();
        bar.append("     ").append(color);
        bar.append("█".repeat(Math.max(0, filled)));
        bar.append(GRAY).append("░".repeat(Math.max(0, barWidth - filled))).append(RESET);
        int pct = (int) Math.round((double) passed / total * 100);
        bar.append("  ").append(color).append(pct).append("%").append(RESET);
        System.out.println(bar);
    }

    // ---------------------------------------------------------------------
    // Summary panel
    // ---------------------------------------------------------------------

    private void printSummary(TestRunner.TestRunResult result) {
        int passed = result.getPassedCount();
        int total = result.getTotalCount();
        int failed = total - passed;
        boolean allPassed = result.allPassed();
        int pct = total == 0 ? 0 : (int) Math.round((double) passed / total * 100);

        System.out.println();
        System.out.println(CYAN + "╭" + "─".repeat(WIDTH - 2) + "╮" + RESET);
        System.out.println(CYAN + "│" + RESET + center(B_WHITE + "SUMMARY" + RESET, "SUMMARY".length(), WIDTH - 2) + CYAN + "│" + RESET);
        System.out.println(CYAN + "├" + "─".repeat(WIDTH - 2) + "┤" + RESET);

        printRow("Total",  String.valueOf(total),  WHITE);
        printRow("Passed", String.valueOf(passed),  GREEN);
        printRow("Failed", String.valueOf(failed),  failed > 0 ? RED : GRAY);

        System.out.println(CYAN + "├" + "─".repeat(WIDTH - 2) + "┤" + RESET);

        // Big progress bar
        int barWidth = WIDTH - 4 - 6; // leave room for percentage
        int filled = total == 0 ? 0 : (int) Math.round((double) passed / total * barWidth);
        String barColor = allPassed ? GREEN : (passed == 0 ? RED : YELLOW);
        StringBuilder bar = new StringBuilder();
        bar.append(barColor).append("█".repeat(Math.max(0, filled)));
        bar.append(GRAY).append("░".repeat(Math.max(0, barWidth - filled))).append(RESET);
        String barLine = " " + bar + "  " + barColor + String.format("%3d%%", pct) + RESET;
        System.out.println(CYAN + "│" + RESET + padRight(barLine, WIDTH - 2) + CYAN + "│" + RESET);

        System.out.println(CYAN + "├" + "─".repeat(WIDTH - 2) + "┤" + RESET);

        String verdict = allPassed
                ? (B_GREEN + "  ✓ ALL TESTS PASSED" + RESET)
                : (B_RED + "  ✗ SOME TESTS FAILED" + RESET);
        System.out.println(CYAN + "│" + RESET + padRight(verdict, WIDTH - 2) + CYAN + "│" + RESET);

        String exitLine = "  Exit code: " + (allPassed ? GREEN : RED) + result.getExitCode() + RESET;
        System.out.println(CYAN + "│" + RESET + padRight(exitLine, WIDTH - 2) + CYAN + "│" + RESET);

        System.out.println(CYAN + "╰" + "─".repeat(WIDTH - 2) + "╯" + RESET);
        System.out.println();
    }

    private void printRow(String label, String value, String valueColor) {
        String line = "  " + GRAY + label + ":" + RESET + " ".repeat(Math.max(1, 10 - label.length())) + valueColor + value + RESET;
        System.out.println(CYAN + "│" + RESET + padRight(line, WIDTH - 2) + CYAN + "│" + RESET);
    }

    // ---------------------------------------------------------------------
    // String helpers (ANSI-aware padding is approximate since we don't strip
    // codes for width calc; we pad based on visible-character estimate)
    // ---------------------------------------------------------------------

    /** Pads a string (that may contain ANSI codes) on the right to visually fill a target width. */
    private String padRight(String ansiText, int targetVisibleWidth) {
        int visibleLen = visibleLength(ansiText);
        int padding = Math.max(0, targetVisibleWidth - visibleLen);
        return ansiText + " ".repeat(padding);
    }

    /** Centers plain/ansi text within a target width, given the known visible length of the core text. */
    private String center(String ansiText, int visibleTextLength, int targetVisibleWidth) {
        int totalPad = Math.max(0, targetVisibleWidth - visibleTextLength);
        int left = totalPad / 2;
        int right = totalPad - left;
        return " ".repeat(left) + ansiText + " ".repeat(right);
    }

    /** Rough estimate of visible length by stripping ANSI escape sequences. */
    private int visibleLength(String ansiText) {
        return ansiText.replaceAll("\u001B\\[[;\\d]*m", "").length();
    }
}

