package org.passwordgenerator;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.Slider;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.passwordgenerator.Constants.CHARACTER_SELECTION_WINDOW_FXML_FILE_NAME;
import static org.passwordgenerator.Constants.CHARACTER_SELECTION_WINDOW_TITLE_ENGLISH;
import static org.passwordgenerator.Constants.CHARACTER_SELECTION_WINDOW_TITLE_ITALIAN;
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
import static org.passwordgenerator.Constants.PASSWORD_LENGTH_ERROR_MESSAGE_ENGLISH;
import static org.passwordgenerator.Constants.PASSWORD_LENGTH_ERROR_MESSAGE_ITALIAN;
import static org.passwordgenerator.Constants.PASSWORD_LENGTH_ERROR_TITLE_ENGLISH;
import static org.passwordgenerator.Constants.PASSWORD_LENGTH_ERROR_TITLE_ITALIAN;
import static org.passwordgenerator.Constants.PASSWORD_LENGTH_LABEL_ENGLISH;
import static org.passwordgenerator.Constants.PASSWORD_LENGTH_LABEL_ITALIAN;
import static org.passwordgenerator.Constants.RADIO_BUTTON_ENG_LANGL_ITALIAN;
import static org.passwordgenerator.Constants.RADIO_BUTTON_ENG_LANG_ENGLISH;
import static org.passwordgenerator.Constants.RADIO_BUTTON_ITA_LANGL_ITALIAN;
import static org.passwordgenerator.Constants.RADIO_BUTTON_ITA_LANG_ENGLISH;

public class PasswordGeneratorController {

    @FXML
    private Label lblPasswordLength;

    @FXML
    private Button btnCharacterSetSelection;

    @FXML
    private Button btnGeneraPassword;

    @FXML
    private Label lblLanguage;

    @FXML
    private RadioButton rdbEnglish;

    @FXML
    private Label lblPasswordGenerated;

    @FXML
    private RadioButton rdbItalian;

    @FXML
    private Slider sldPasswordLength;

    @FXML
    private TextField txtPassword;

    @FXML
    private TextField txtPasswordLength;

    private String characterSetErrorTitle = CHARACTER_SET_ERROR_TITLE_ITALIAN;

    private String characterSetErrorMessage = CHARACTER_SET_ERROR_MESSAGE_ITALIAN;

    private String passwordLengthErrorTitle = PASSWORD_LENGTH_ERROR_TITLE_ITALIAN;

    private String passwordLengthErrorMessage = PASSWORD_LENGTH_ERROR_MESSAGE_ITALIAN;

    @FXML
    protected void onClick() {
        List<String> selectedCharactersList = new ArrayList<>();

        try {
            selectedCharactersList = Files.readAllLines(Path.of(CHARACTER_SET_FILE_NAME));
        } catch (IOException e) {
            System.out.println(e.getMessage());
        }

        char[] totalCharacterSet = String.join("", selectedCharactersList).toCharArray();

        if (totalCharacterSet.length == 0) {
            Utilities.showErrorAlert(characterSetErrorTitle, characterSetErrorMessage);
        }
        else if (sldPasswordLength.getValue() == 0) {
            Utilities.showErrorAlert(passwordLengthErrorTitle, passwordLengthErrorMessage);
        }
        else {
            txtPassword.setText(Utilities.getPasswordComposer(totalCharacterSet, (int) sldPasswordLength.getValue()));
        }
    }

    @FXML
    public void initialize() {
        sldPasswordLength.valueProperty().addListener((observable, oldValue, newValue) -> {
            int valoreAttuale = (int)newValue.doubleValue();
            txtPasswordLength.setText(Integer.toString(valoreAttuale));
        });
        rdbItalian.setSelected(true);
    }

    @FXML
    private void openCharacterSelectionModal() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource(CHARACTER_SELECTION_WINDOW_FXML_FILE_NAME));
            Parent root = fxmlLoader.load();
            Scene scene = new Scene(root);

            CharacterSelectionController characterSelectionController = fxmlLoader.getController();

            Stage characterSelectionStage = new Stage();

            if (rdbEnglish.isSelected()) {
                characterSelectionController.setEnglishLanguage();
                characterSelectionStage.setTitle(CHARACTER_SELECTION_WINDOW_TITLE_ENGLISH);
            }
            else if (rdbItalian.isSelected()) {
                characterSelectionController.setItalianLanguage();
                characterSelectionStage.setTitle(CHARACTER_SELECTION_WINDOW_TITLE_ITALIAN);
            }

            characterSelectionStage.setScene(scene);
            characterSelectionStage.initModality(Modality.APPLICATION_MODAL);
            characterSelectionStage.setResizable(false);
            characterSelectionStage.showAndWait();
        } catch (IOException e) {
            System.out.println(e.getMessage());
        }
    }

    @FXML
    private void onEnglishSelection() {
        lblPasswordLength.setText(PASSWORD_LENGTH_LABEL_ENGLISH);
        btnCharacterSetSelection.setText(CHARACTER_SET_SELECTION_BUTTON_ENGLISH);
        lblLanguage.setText(LANGUAGE_LABEL_ENGLISH);
        rdbItalian.setText(RADIO_BUTTON_ITA_LANG_ENGLISH);
        rdbEnglish.setText(RADIO_BUTTON_ENG_LANG_ENGLISH);
        lblPasswordGenerated.setText(LABEL_PASSWORD_GENERATED_ENGLISH);
        btnGeneraPassword.setText(LABEL_GENERATE_PASSWORD_ENGLISH);
        Stage stage = (Stage) lblPasswordLength.getScene().getWindow();
        stage.setTitle(PASSWORD_GENERATOR_WINDOW_TITLE_ENGLISH);
        characterSetErrorTitle = CHARACTER_SET_ERROR_TITLE_ENGLISH;
        characterSetErrorMessage = CHARACTER_SET_ERROR_MESSAGE_ENGLISH;
        passwordLengthErrorTitle = PASSWORD_LENGTH_ERROR_TITLE_ENGLISH;
        passwordLengthErrorMessage = PASSWORD_LENGTH_ERROR_MESSAGE_ENGLISH;
    }

    @FXML
    private void onItalianSelection() {
        lblPasswordLength.setText(PASSWORD_LENGTH_LABEL_ITALIAN);
        btnCharacterSetSelection.setText(CHARACTER_SET_SELECTION_BUTTONL_ITALIAN);
        lblLanguage.setText(LANGUAGE_LABELL_ITALIAN);
        rdbItalian.setText(RADIO_BUTTON_ITA_LANGL_ITALIAN);
        rdbEnglish.setText(RADIO_BUTTON_ENG_LANGL_ITALIAN);
        lblPasswordGenerated.setText(LABEL_PASSWORD_GENERATED_ITALIAN);
        btnGeneraPassword.setText(LABEL_GENERATE_PASSWORD_ITALIAN);
        Stage stage = (Stage) lblPasswordLength.getScene().getWindow();
        stage.setTitle(PASSWORD_GENERATOR_WINDOW_TITLE_ITALIAN);
        characterSetErrorTitle = CHARACTER_SET_ERROR_TITLE_ITALIAN;
        characterSetErrorMessage = CHARACTER_SET_ERROR_MESSAGE_ITALIAN;
        passwordLengthErrorTitle = PASSWORD_LENGTH_ERROR_TITLE_ITALIAN;
        passwordLengthErrorMessage = PASSWORD_LENGTH_ERROR_MESSAGE_ITALIAN;
    }
}
