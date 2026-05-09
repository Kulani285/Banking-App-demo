package com.bank;

import com.bank.ui.ConsoleUI;

/**
 * MAIN — Application entry point
 * ─────────────────────────────────────────────────────────────────
 * This is the ONLY class with a main() method.
 * It simply creates the UI and hands control to it.
 *
 
 *
 * No Spring, no frameworks — just Java.
 * ─────────────────────────────────────────────────────────────────
 */
public class Main {

    public static void main(String[] args) {
        ConsoleUI app = new ConsoleUI();
        app.start();
    }
}
