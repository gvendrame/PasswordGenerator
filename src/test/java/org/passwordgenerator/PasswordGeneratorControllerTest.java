package org.passwordgenerator;

import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.Slider;
import javafx.scene.control.TextField;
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
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.passwordgenerator.Constants.CHARACTER_SET_ERROR_MESSAGE_ENGLISH;
import static org.passwordgenerator.Constants.CHARACTER_SET_ERROR_MESSAGE_ITALIAN;
import static org.passwordgenerator.Constants.CHARACTER_SET_ERROR_TITLE_ENGLISH;
import static org.passwordgenerator.Constants.CHARACTER_SET_ERROR_TITLE_ITALIAN;
import static org.passwordgenerator.Constants.CHARACTER_SET_FILE_NAME;
import static org.passwordgenerator.Constants.CHARACTER_SET_SELECTION_BUTTONL_ITALIAN;
import static org.passwordgenerator.Constants.CHARACTER_SET_SELECTION_BUTTON_ENGLISH;
import static org.passwordgenerator.Constants.LABEL_GENERATE_PASSWORD_ENGLISH;
import static org.passwordgenerator.Constants.LABEL_GENERATE_PASSWORD_ITALIAN;
import static org.passwordgenerator.Constants.LABEL_PASSWORD_GENERATED_ENGLISH;
import static org.passwordgenerator.Constants.LABEL_PASSWORD_GENERATED_ITALIAN;
import static org.passwordgenerator.Constants.LANGUAGE_LABELL_ITALIAN;
import static org.passwordgenerator.Constants.LANGUAGE_LABEL_ENGLISH;
import static org.passwordgenerator.Constants.PASSWORD_GENERATOR_WINDOW_TITLE_ENGLISH;
import static org.passwordgenerator.Constants.PASSWORD_GENERATOR_WINDOW_TITLE_ITALIAN;
import static org.passwordgenerator.Constants.PASSWORD_LENGTH_ERROR_MESSAGE_ITALIAN;
import static org.passwordgenerator.Constants.PASSWORD_LENGTH_ERROR_TITLE_ITALIAN;
import static org.passwordgenerator.Constants.PASSWORD_LENGTH_LABEL_ENGLISH;
import static org.passwordgenerator.Constants.PASSWORD_LENGTH_LABEL_ITALIAN;
import static org.passwordgenerator.Constants.RADIO_BUTTON_ENG_LANGL_ITALIAN;
import static org.passwordgenerator.Constants.RADIO_BUTTON_ENG_LANG_ENGLISH;
import static org.passwordgenerator.Constants.RADIO_BUTTON_ITA_LANGL_ITALIAN;
import static org.passwordgenerator.Constants.RADIO_BUTTON_ITA_LANG_ENGLISH;

class PasswordGeneratorControllerTest {

    private PasswordGeneratorController controller;

    private Label lblPasswordLength;
    private Button btnCharacterSetSelection;
    private Button btnGeneraPassword;
    private Label lblLanguage;
    private RadioButton rdbEnglish;
    private Label lblPasswordGenerated;
    private RadioButton rdbItalian;
    private Slider sldPasswordLength;
    private TextField txtPassword;
    private TextField txtPasswordLength;
    private Stage mockStage;

    private Path characterSetPath;
    private byte[] backupFileContent;
    private boolean fileExistedBeforeTest;

    @BeforeAll
    static void initJavaFxToolkit() throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(1);
        try {
            Platform.startup(latch::countDown);
        } catch (IllegalStateException e) {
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

        controller = new PasswordGeneratorController();

        lblPasswordLength = new Label();
        btnCharacterSetSelection = new Button();
        btnGeneraPassword = new Button();
        lblLanguage = new Label();
        rdbEnglish = new RadioButton();
        lblPasswordGenerated = new Label();
        rdbItalian = new RadioButton();
        sldPasswordLength = new Slider(0, 32, 0);
        txtPassword = new TextField();
        txtPasswordLength = new TextField();

        VBox root = new VBox(
                lblPasswordLength, btnCharacterSetSelection, btnGeneraPassword,
                lblLanguage, rdbEnglish, lblPasswordGenerated, rdbItalian,
                sldPasswordLength, txtPassword, txtPasswordLength
        );
        Scene scene = new Scene(root);
        mockStage = mock(Stage.class);

        runOnFxThread(() -> {
            Stage realStage = new Stage();
            realStage.setScene(scene);
            mockStage = realStage;
        });

        setPrivateField(controller, "lblPasswordLength", lblPasswordLength);
        setPrivateField(controller, "btnCharacterSetSelection", btnCharacterSetSelection);
        setPrivateField(controller, "btnGeneraPassword", btnGeneraPassword);
        setPrivateField(controller, "lblLanguage", lblLanguage);
        setPrivateField(controller, "rdbEnglish", rdbEnglish);
        setPrivateField(controller, "lblPasswordGenerated", lblPasswordGenerated);
        setPrivateField(controller, "rdbItalian", rdbItalian);
        setPrivateField(controller, "sldPasswordLength", sldPasswordLength);
        setPrivateField(controller, "txtPassword", txtPassword);
        setPrivateField(controller, "txtPasswordLength", txtPasswordLength);
    }

    @AfterEach
    void tearDown() throws Exception {
        if (fileExistedBeforeTest) {
            Files.write(characterSetPath, backupFileContent);
        } else {
            Files.deleteIfExists(characterSetPath);
        }
    }

    @Test
    void testInitialize_SetsDefaultItalianAndSliderListener() {
        controller.initialize();

        assertTrue(rdbItalian.isSelected(), "Il radio button italiano deve essere selezionato all'avvio");

        sldPasswordLength.setValue(12.7);
        assertEquals("12", txtPasswordLength.getText(), "Il campo testo deve riflettere il valore intero dello slider");
    }

    @Test
    void testOnClick_EmptyCharacterSet_ShowsErrorAlert() throws Exception {
        Files.write(characterSetPath, List.of());
        sldPasswordLength.setValue(10);

        try (MockedStatic<Utilities> utilitiesMock = mockStatic(Utilities.class)) {
            controller.onClick();

            utilitiesMock.verify(() ->
                    Utilities.showErrorAlert(CHARACTER_SET_ERROR_TITLE_ITALIAN, CHARACTER_SET_ERROR_MESSAGE_ITALIAN)
            );
            assertTrue(txtPassword.getText().isEmpty());
        }
    }

    @Test
    void testOnClick_ZeroPasswordLength_ShowsErrorAlert() throws Exception {
        Files.write(characterSetPath, List.of("abc", "123"));
        sldPasswordLength.setValue(0);

        try (MockedStatic<Utilities> utilitiesMock = mockStatic(Utilities.class)) {
            controller.onClick();

            utilitiesMock.verify(() ->
                    Utilities.showErrorAlert(PASSWORD_LENGTH_ERROR_TITLE_ITALIAN, PASSWORD_LENGTH_ERROR_MESSAGE_ITALIAN)
            );
            assertTrue(txtPassword.getText().isEmpty());
        }
    }

    @Test
    void testOnClick_ValidInputs_GeneratesPassword() throws Exception {
        Files.write(characterSetPath, List.of("abc", "123"));
        sldPasswordLength.setValue(8);

        try (MockedStatic<Utilities> utilitiesMock = mockStatic(Utilities.class)) {
            utilitiesMock.when(() -> Utilities.getPasswordComposer(any(char[].class), eq(8)))
                    .thenReturn("a1b2c3a1");

            controller.onClick();

            assertEquals("a1b2c3a1", txtPassword.getText());
            utilitiesMock.verify(() -> Utilities.showErrorAlert(any(), any()), never());
        }
    }

    @Test
    void testOnEnglishSelection_UpdatesAllLabelsAndErrorMessages() throws Exception {
        runOnFxThread(() -> {
            try {
                invokePrivateMethod(controller, "onEnglishSelection");
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });

        assertEquals(PASSWORD_LENGTH_LABEL_ENGLISH, lblPasswordLength.getText());
        assertEquals(CHARACTER_SET_SELECTION_BUTTON_ENGLISH, btnCharacterSetSelection.getText());
        assertEquals(LANGUAGE_LABEL_ENGLISH, lblLanguage.getText());
        assertEquals(RADIO_BUTTON_ITA_LANG_ENGLISH, rdbItalian.getText());
        assertEquals(RADIO_BUTTON_ENG_LANG_ENGLISH, rdbEnglish.getText());
        assertEquals(LABEL_PASSWORD_GENERATED_ENGLISH, lblPasswordGenerated.getText());
        assertEquals(LABEL_GENERATE_PASSWORD_ENGLISH, btnGeneraPassword.getText());
        assertEquals(PASSWORD_GENERATOR_WINDOW_TITLE_ENGLISH, mockStage.getTitle());

        Files.write(characterSetPath, List.of());
        try (MockedStatic<Utilities> utilitiesMock = mockStatic(Utilities.class)) {
            controller.onClick();
            utilitiesMock.verify(() ->
                    Utilities.showErrorAlert(CHARACTER_SET_ERROR_TITLE_ENGLISH, CHARACTER_SET_ERROR_MESSAGE_ENGLISH)
            );
        }
    }

    @Test
    void testOnItalianSelection_UpdatesAllLabelsAndTitle() throws Exception {
        runOnFxThread(() -> {
            try {
                invokePrivateMethod(controller, "onEnglishSelection");
                invokePrivateMethod(controller, "onItalianSelection");
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });

        assertEquals(PASSWORD_LENGTH_LABEL_ITALIAN, lblPasswordLength.getText());
        assertEquals(CHARACTER_SET_SELECTION_BUTTONL_ITALIAN, btnCharacterSetSelection.getText());
        assertEquals(LANGUAGE_LABELL_ITALIAN, lblLanguage.getText());
        assertEquals(RADIO_BUTTON_ITA_LANGL_ITALIAN, rdbItalian.getText());
        assertEquals(RADIO_BUTTON_ENG_LANGL_ITALIAN, rdbEnglish.getText());
        assertEquals(LABEL_PASSWORD_GENERATED_ITALIAN, lblPasswordGenerated.getText());
        assertEquals(LABEL_GENERATE_PASSWORD_ITALIAN, btnGeneraPassword.getText());
        assertEquals(PASSWORD_GENERATOR_WINDOW_TITLE_ITALIAN, mockStage.getTitle());
    }

    private void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }

    private void invokePrivateMethod(Object target, String methodName) throws Exception {
        Method method = target.getClass().getDeclaredMethod(methodName);
        method.setAccessible(true);
        method.invoke(target);
    }

    private void runOnFxThread(Runnable action) throws Exception {
        CountDownLatch latch = new CountDownLatch(1);
        final Exception[] exceptionHolder = new Exception[1];
        Platform.runLater(() -> {
            try {
                action.run();
            } catch (Exception e) {
                exceptionHolder[0] = e;
            } finally {
                latch.countDown();
            }
        });
        assertTrue(latch.await(5, TimeUnit.SECONDS), "Timeout esecuzione sul thread JavaFX");
        if (exceptionHolder[0] != null) {
            throw exceptionHolder[0];
        }
    }
}