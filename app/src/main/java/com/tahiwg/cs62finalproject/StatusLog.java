package com.tahiwg.cs62finalproject;

/**
 * A completely static class for formatted logging to the terminal
 *
 * @author Tahi Wilton Geary
 * @version 1.1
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
     * @param errorMessage Message describing what broke
     */
    public static void printError(String errorMessage) {
        System.err.println(BOLD_RED + "Error! " + errorMessage + RESET);
    }

    /**
     * Print debug information for an error
     *
     * @param errorMessage Message describing what broke
     * @param errorLocation Message describing where it broke
     */
    public static void printError(String errorMessage, String errorLocation) {
        System.err.println(BOLD_RED + "Error! " + errorMessage + "\n" +
                           errorLocation + RESET);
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
