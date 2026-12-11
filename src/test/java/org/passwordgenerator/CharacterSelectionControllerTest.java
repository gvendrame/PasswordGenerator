package org.passwordgenerator;

import javafx.application.Platform;
import javafx.beans.property.BooleanProperty;
import javafx.event.ActionEvent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.passwordgenerator.Constants.CHARACTER_SET_FILE_NAME;
import static org.passwordgenerator.Constants.LABEL_CHECK_ALL_ENGLISH;
import static org.passwordgenerator.Constants.LABEL_CHECK_ALL_ITALIAN;
import static org.passwordgenerator.Constants.LABEL_LOWERS_ENGLISH;
import static org.passwordgenerator.Constants.LABEL_LOWERS_ITALIAN;
import static org.passwordgenerator.Constants.LABEL_NUMBERS_ENGLISH;
import static org.passwordgenerator.Constants.LABEL_NUMBERS_ITALIAN;
import static org.passwordgenerator.Constants.LABEL_SAVE_BUTTON_ENGLISH;
import static org.passwordgenerator.Constants.LABEL_SAVE_BUTTON_ITALIAN;
import static org.passwordgenerator.Constants.LABEL_SAVE_MESSAGE_ENGLISH;
import static org.passwordgenerator.Constants.LABEL_SAVE_MESSAGE_ITALIAN;
import static org.passwordgenerator.Constants.LABEL_SYMBOLS_ENGLISH;
import static org.passwordgenerator.Constants.LABEL_SYMBOLS_ITALIAN;
import static org.passwordgenerator.Constants.LABEL_UPPERS_ENGLISH;
import static org.passwordgenerator.Constants.LABEL_UPPERS_ITALIAN;

class CharacterSelectionControllerTest {

    private CharacterSelectionController controller;

    private Label lblSymbols;
    private Label lblUppers;
    private Label lblLowers;
    private Label lblNumbers;

    private ListView<String> lsvSymbols;
    private ListView<String> lsvUppers;
    private ListView<String> lsvLowers;
    private ListView<String> lsvNumbers;

    private Button btnSaveCharacterSet;

    private CheckBox chkSelectAllSymbols;
    private CheckBox chkSelectAllUppers;
    private CheckBox chkSelectAllLowers;
    private CheckBox chkSelectAllNumbers;

    private Stage stage;
    private Path characterSetPath;
    private byte[] backupFileContent;
    private boolean fileExistedBeforeTest;

    @BeforeAll
    static void initJavaFxToolkit() throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(1);
        try {
            Platform.startup(() -> {
                Platform.setImplicitExit(false); // Impedisce a JavaFX di spegnersi quando si chiude uno Stage
                latch.countDown();
            });
        } catch (IllegalStateException e) {
            Platform.setImplicitExit(false);
            latch.countDown();
        }
        assertTrue(latch.await(5, TimeUnit.SECONDS), "Timeout avvio JavaFX Toolkit");
    }

    @BeforeEach
    void setUp() throws Exception {
        characterSetPath = Path.of(CHARACTER_SET_FILE_NAME);
        fileExistedBeforeTest = Files.exists(characterSetPath);
        if (fileExistedBeforeTest) {
            backupFileContent = Files.readAllBytes(characterSetPath);
        }

        Files.write(characterSetPath, List.of(
                "!@#",
                "ABCDEFGHIJKLMNOPQRSTUVWXYZ",
                "abc",
                "0123456789"
        ));

        controller = new CharacterSelectionController();

        runOnFxThread(() -> {
            lblSymbols = new Label();
            lblUppers = new Label();
            lblLowers = new Label();
            lblNumbers = new Label();

            lsvSymbols = new ListView<>();
            lsvUppers = new ListView<>();
            lsvLowers = new ListView<>();
            lsvNumbers = new ListView<>();

            btnSaveCharacterSet = new Button();

            chkSelectAllSymbols = new CheckBox();
            chkSelectAllUppers = new CheckBox();
            chkSelectAllLowers = new CheckBox();
            chkSelectAllNumbers = new CheckBox();

            VBox root = new VBox(
                    lblSymbols, lblUppers, lblLowers, lblNumbers,
                    lsvSymbols, lsvUppers, lsvLowers, lsvNumbers,
                    btnSaveCharacterSet,
                    chkSelectAllSymbols, chkSelectAllUppers, chkSelectAllLowers, chkSelectAllNumbers
            );
            Scene scene = new Scene(root);
            stage = new Stage();
            stage.setScene(scene);
        });

        setPrivateField(controller, "lblSymbols", lblSymbols);
        setPrivateField(controller, "lblUppers", lblUppers);
        setPrivateField(controller, "lblLowers", lblLowers);
        setPrivateField(controller, "lblNumbers", lblNumbers);

        setPrivateField(controller, "lsvSymbols", lsvSymbols);
        setPrivateField(controller, "lsvUppers", lsvUppers);
        setPrivateField(controller, "lsvLowers", lsvLowers);
        setPrivateField(controller, "lsvNumbers", lsvNumbers);

        setPrivateField(controller, "btnSaveCharacterSet", btnSaveCharacterSet);

        setPrivateField(controller, "chkSelectAllSymbols", chkSelectAllSymbols);
        setPrivateField(controller, "chkSelectAllUppers", chkSelectAllUppers);
        setPrivateField(controller, "chkSelectAllLowers", chkSelectAllLowers);
        setPrivateField(controller, "chkSelectAllNumbers", chkSelectAllNumbers);
    }

    @AfterEach
    void tearDown() throws Exception {
        if (stage != null) {
            runOnFxThread(() -> {
                if (stage.isShowing()) {
                    stage.close();
                }
            });
        }
        if (fileExistedBeforeTest) {
            Files.write(characterSetPath, backupFileContent);
        } else {
            Files.deleteIfExists(characterSetPath);
        }
    }

    @Test
    void testInitialize_PopulatesListViewsAndSetsCheckBoxesFromFile() throws Exception {
        controller.initialize();

        assertEquals(31, lsvSymbols.getItems().size());
        assertEquals(26, lsvUppers.getItems().size());
        assertEquals(26, lsvLowers.getItems().size());
        assertEquals(10, lsvNumbers.getItems().size());

        assertFalse(chkSelectAllSymbols.isSelected());
        assertTrue(chkSelectAllUppers.isSelected());
        assertFalse(chkSelectAllLowers.isSelected());
        assertTrue(chkSelectAllNumbers.isSelected());

        Map<String, BooleanProperty> statesSymbols = getPrivateMap(controller, "selectionStatesSymbols");
        assertTrue(statesSymbols.get("!").get());
        assertTrue(statesSymbols.get("@").get());
        assertFalse(statesSymbols.get("$").get());
    }

    @Test
    void testSelectAllCheckBoxes_ToggleAllStatesInMaps() throws Exception {
        controller.initialize();

        chkSelectAllSymbols.setSelected(true);
        invokePrivateMethod(controller, "onSelectAllSymbols");
        assertTrue(getPrivateMap(controller, "selectionStatesSymbols").values().stream().allMatch(BooleanProperty::get));

        chkSelectAllUppers.setSelected(false);
        invokePrivateMethod(controller, "onSelectAllUppers");
        assertTrue(getPrivateMap(controller, "selectionStatesUppers").values().stream().noneMatch(BooleanProperty::get));

        chkSelectAllLowers.setSelected(true);
        invokePrivateMethod(controller, "onSelectAllLowers");
        assertTrue(getPrivateMap(controller, "selectionStatesLowers").values().stream().allMatch(BooleanProperty::get));

        chkSelectAllNumbers.setSelected(false);
        invokePrivateMethod(controller, "onSelectAllNumbers");
        assertTrue(getPrivateMap(controller, "selectionStatesNumbers").values().stream().noneMatch(BooleanProperty::get));
    }

    @Test
    void testOnSaveCharacterSet_WritesSelectedCharactersToFileShowsAlertAndClosesStage() throws Exception {
        controller.initialize();

        chkSelectAllSymbols.setSelected(false);
        invokePrivateMethod(controller, "onSelectAllSymbols");

        chkSelectAllUppers.setSelected(false);
        invokePrivateMethod(controller, "onSelectAllUppers");

        chkSelectAllLowers.setSelected(false);
        invokePrivateMethod(controller, "onSelectAllLowers");

        ActionEvent mockEvent = new ActionEvent(btnSaveCharacterSet, null);

        runOnFxThread(() -> {
            try (MockedStatic<Utilities> utilitiesMock = mockStatic(Utilities.class)) {
                stage.show();
                assertTrue(stage.isShowing());

                invokePrivateMethodWithEvent(controller, mockEvent);

                assertFalse(stage.isShowing(), "La finestra deve chiudersi dopo il salvataggio");
                utilitiesMock.verify(() ->
                        Utilities.showInfoAlert(LABEL_SAVE_MESSAGE_ITALIAN, LABEL_SAVE_MESSAGE_ITALIAN)
                );
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });

        List<String> lines = Files.readAllLines(characterSetPath);
        assertEquals(4, lines.size());
        assertEquals("", lines.get(0));
        assertEquals("", lines.get(1));
        assertEquals("", lines.get(2));
        assertEquals(10, lines.get(3).length());
        for (char c = '0'; c <= '9'; c++) {
            assertTrue(lines.get(3).contains(String.valueOf(c)));
        }
    }

    @Test
    void testSetEnglishLanguage_UpdatesAllLabelsAndSaveMessage() throws Exception {
        controller.initialize();
        controller.setEnglishLanguage();

        assertEquals(LABEL_SYMBOLS_ENGLISH, lblSymbols.getText());
        assertEquals(LABEL_UPPERS_ENGLISH, lblUppers.getText());
        assertEquals(LABEL_LOWERS_ENGLISH, lblLowers.getText());
        assertEquals(LABEL_NUMBERS_ENGLISH, lblNumbers.getText());

        assertEquals(LABEL_CHECK_ALL_ENGLISH, chkSelectAllSymbols.getText());
        assertEquals(LABEL_CHECK_ALL_ENGLISH, chkSelectAllUppers.getText());
        assertEquals(LABEL_CHECK_ALL_ENGLISH, chkSelectAllLowers.getText());
        assertEquals(LABEL_CHECK_ALL_ENGLISH, chkSelectAllNumbers.getText());
        assertEquals(LABEL_SAVE_BUTTON_ENGLISH, btnSaveCharacterSet.getText());

        ActionEvent mockEvent = new ActionEvent(btnSaveCharacterSet, null);
        runOnFxThread(() -> {
            try (MockedStatic<Utilities> utilitiesMock = mockStatic(Utilities.class)) {
                invokePrivateMethodWithEvent(controller, mockEvent);

                utilitiesMock.verify(() ->
                        Utilities.showInfoAlert(LABEL_SAVE_MESSAGE_ENGLISH, LABEL_SAVE_MESSAGE_ENGLISH)
                );
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
    }

    @Test
    void testSetItalianLanguage_UpdatesAllLabelsAndSaveMessage() {
        controller.setEnglishLanguage();
        controller.setItalianLanguage();

        assertEquals(LABEL_SYMBOLS_ITALIAN, lblSymbols.getText());
        assertEquals(LABEL_UPPERS_ITALIAN, lblUppers.getText());
        assertEquals(LABEL_LOWERS_ITALIAN, lblLowers.getText());
        assertEquals(LABEL_NUMBERS_ITALIAN, lblNumbers.getText());

        assertEquals(LABEL_CHECK_ALL_ITALIAN, chkSelectAllSymbols.getText());
        assertEquals(LABEL_CHECK_ALL_ITALIAN, chkSelectAllUppers.getText());
        assertEquals(LABEL_CHECK_ALL_ITALIAN, chkSelectAllLowers.getText());
        assertEquals(LABEL_CHECK_ALL_ITALIAN, chkSelectAllNumbers.getText());
        assertEquals(LABEL_SAVE_BUTTON_ITALIAN, btnSaveCharacterSet.getText());
    }

    // --- Metodi di supporto ---

    private void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }

    @SuppressWarnings("unchecked")
    private Map<String, BooleanProperty> getPrivateMap(Object target, String fieldName) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        return (Map<String, BooleanProperty>) field.get(target);
    }

    private void invokePrivateMethod(Object target, String methodName) throws Exception {
        Method method = target.getClass().getDeclaredMethod(methodName);
        method.setAccessible(true);
        method.invoke(target);
    }

    private void invokePrivateMethodWithEvent(Object target, ActionEvent event) throws Exception {
        Method method = target.getClass().getDeclaredMethod("onSaveCharacterSet", ActionEvent.class);
        method.setAccessible(true);
        method.invoke(target, event);
    }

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