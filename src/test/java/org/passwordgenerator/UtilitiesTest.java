package org.passwordgenerator;

import javafx.application.Platform;
import javafx.scene.control.Alert;
import org.passwordgenerator.Utilities;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mockito.MockedConstruction;

import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UtilitiesTest {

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

    // --- Test per getPasswordComposer ---

    @Test
    void testGetPasswordComposer_ReturnsExpectedLengthAndOnlyAllowedCharacters() {
        char[] characterSet = {'a', 'b', 'c', '1', '2', '!'};
        int requestedLength = 25;

        String password = Utilities.getPasswordComposer(characterSet, requestedLength);

        assertNotNull(password);
        assertEquals(requestedLength, password.length(), "La password deve avere la lunghezza richiesta");

        Set<Character> allowedChars = new HashSet<>();
        for (char c : characterSet) {
            allowedChars.add(c);
        }

        for (char c : password.toCharArray()) {
            assertTrue(allowedChars.contains(c), "Carattere non consentito trovato nella password: " + c);
        }
    }

    @Test
    void testGetPasswordComposer_ZeroLength_ReturnsEmptyString() {
        char[] characterSet = {'a', 'b', 'c'};

        String password = Utilities.getPasswordComposer(characterSet, 0);

        assertEquals("", password);
    }

    @Test
    void testGetPasswordComposer_SingleCharacterSet_RepeatsThatCharacter() {
        char[] characterSet = {'X'};
        int requestedLength = 10;

        String password = Utilities.getPasswordComposer(characterSet, requestedLength);

        assertEquals("XXXXXXXXXX", password);
    }

    // --- Test per showErrorAlert e showInfoAlert ---

    @Test
    void testShowErrorAlert_CreatesErrorAlertWithTitleAndHeaderAndShowsIt() throws Exception {
        String expectedTitle = "Titolo Errore";
        String expectedMessage = "Messaggio di errore dettagliato";

        runOnFxThread(() -> {
            try (MockedConstruction<Alert> mockedAlert = mockConstruction(Alert.class, (mock, context) -> {
                // Verifica che venga istanziato con AlertType.ERROR
                assertEquals(Alert.AlertType.ERROR, context.arguments().getFirst());
            })) {
                Utilities.showErrorAlert(expectedTitle, expectedMessage);

                assertEquals(1, mockedAlert.constructed().size());
                Alert alertInstance = mockedAlert.constructed().getFirst();

                verify(alertInstance).setTitle(expectedTitle);
                verify(alertInstance).setHeaderText(expectedMessage);
                verify(alertInstance).showAndWait();
            }
        });
    }

    @Test
    void testShowInfoAlert_CreatesInfoAlertWithTitleAndHeaderAndShowsIt() throws Exception {
        String expectedTitle = "Titolo Info";
        String expectedMessage = "Operazione completata con successo";

        runOnFxThread(() -> {
            try (MockedConstruction<Alert> mockedAlert = mockConstruction(Alert.class, (mock, context) -> {
                // Verifica che venga istanziato con AlertType.INFORMATION
                assertEquals(Alert.AlertType.INFORMATION, context.arguments().getFirst());
            })) {
                Utilities.showInfoAlert(expectedTitle, expectedMessage);

                assertEquals(1, mockedAlert.constructed().size());
                Alert alertInstance = mockedAlert.constructed().getFirst();

                verify(alertInstance).setTitle(expectedTitle);
                verify(alertInstance).setHeaderText(expectedMessage);
                verify(alertInstance).showAndWait();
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