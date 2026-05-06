package com.quasient.pal.examples.cafeflow;

/**
 * Launcher class that does NOT extend {@link javafx.application.Application}.
 *
 * <p>This indirection is the standard workaround for running JavaFX from the
 * classpath (rather than the module path) on Java 11+. When the main class
 * does not extend Application, JavaFX skips its module-system checks.
 */
public class App {

    public static void main(String[] args) {
        CafeFlowApp.launch(CafeFlowApp.class, args);
    }
}
