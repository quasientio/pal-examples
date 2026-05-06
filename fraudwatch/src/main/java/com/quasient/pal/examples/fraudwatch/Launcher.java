package com.quasient.pal.examples.fraudwatch;

/**
 * Non-{@link javafx.application.Application} entry point.
 *
 * <p>JavaFX requires the module path for classes that extend
 * {@code Application}.  By launching from a plain class, we avoid the
 * module-path check and can run from the classpath with {@code pal run}.
 */
public class Launcher {

    public static void main(String[] args) {
        FraudWatchApp.launch(FraudWatchApp.class, args);
    }
}
