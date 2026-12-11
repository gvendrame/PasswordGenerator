package org.passwordgenerator;

import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.passwordgenerator.PasswordGeneratorApplication;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

class PasswordGeneratorApplicationTest {

    private Stage testStage;

    @BeforeAll
    static void initJavaFxToolkit() throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(1);
        try {
            Platform.startup(() -> {
                Platform.setImplicitExit(false);
                latch.countDown();
            });
        } catch (IllegalStateException e) {
            Platform.setImplicitExit(false);
            latch.countDown();
        }
        assertTrue(latch.await(5, TimeUnit.SECONDS), "Timeout avvio JavaFX Toolkit");
    }

    @AfterEach
    void tearDown() throws Exception {
        if (testStage != null) {
            runOnFxThread(() -> {
                if (testStage.isShowing()) {
                    testStage.close();
                }
            });
        }
    }

    @Test
    void testFxmlResourceExists() {
        assertNotNull(
                PasswordGeneratorApplication.class.getResource("password-generator.fxml"),
                "Il file password-generator.fxml deve essere presente nelle risorse del package"
        );
    }

    @Test
    void testStart_InitializesStageTitleDimensionsAndShowsWindow() throws Exception {
        PasswordGeneratorApplication app = new PasswordGeneratorApplication();

        runOnFxThread(() -> {
            try {
                testStage = new Stage();
                app.start(testStage);

                assertEquals("Generatore password", testStage.getTitle(), "Il titolo della finestra deve corrispondere");
                assertFalse(testStage.isResizable(), "La finestra principale non deve essere ridimensionabile");
                assertTrue(testStage.isShowing(), "La finestra deve essere visibile dopo start()");

                Scene scene = testStage.getScene();
                assertNotNull(scene, "La Scene non deve essere null");
                assertEquals(400.0, scene.getWidth(), 0.1, "La larghezza della Scene deve essere 400");
                assertEquals(300.0, scene.getHeight(), 0.1, "L'altezza della Scene deve essere 300");
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
    }

    // --- Metodo di supporto per il thread JavaFX ---

    private void runOnFxThread(Runnable action) throws Exception {
        CountDownLatch latch = new CountDownLatch(1);
        final Throwable[] errorHolder = new Throwable[1];
        Platform.runLater(() -> {
            try {
                action.run();
            } catch (Throwable t) {
                errorHolder[0] = t;
            } finally {
                latch.countDown();
            }
        });
        assertTrue(latch.await(5, TimeUnit.SECONDS), "Timeout esecuzione sul thread JavaFX");
        if (errorHolder[0] != null) {
            if (errorHolder[0] instanceof Exception ex) throw ex;
            throw new AssertionError(errorHolder[0]);
        }
    }
}