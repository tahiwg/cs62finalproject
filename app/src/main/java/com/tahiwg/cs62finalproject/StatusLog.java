package com.tahiwg.cs62finalproject;

/**
 * A completely static class for formatted logging to the terminal
 *
 * @author Tahi Wilton Geary
 * @version 1.0
 */
public class StatusLog {
    /*
     * ANSI escape sequences for terminal colors
     *
     * See https://gist.github.com/fnky/458719343aabd01cfb17a3a4f7296797
     */
    private static final String BOLD_RED = "\u001B[1;31m";
    private static final String BOLD_GREEN = "\u001B[1;32m";
    private static final String RESET = "\u001B[0m";

    /**
     * Print debug information for an error
     *
     * @param error_message Message describing what broke
     */
    public static void printError(String error_message) {
        System.err.println(BOLD_RED + "Error! " + error_message + RESET);
    }

    /**
     * Print debug information for an error
     *
     * @param error_message Message describing what broke
     * @param error_location Message describing where it broke
     */
    public static void printError(String error_message, String error_location) {
        System.err.println(BOLD_RED + "Error! " + error_message + "\n" +
                           error_location + RESET);
    }

    /**
     * Print debug information for a successful action
     *
     * @param message Message describing what succeeded
     */
    public static void printSuccess(String message) {
        System.out.println(BOLD_GREEN + message + RESET);
    }
}
