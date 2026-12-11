package org.passwordgenerator;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.cell.CheckBoxListCell;
import javafx.stage.Stage;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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

public class CharacterSelectionController {

    @FXML
    private Label lblSymbols;

    @FXML
    private Label lblUppers;

    @FXML
    private Label lblLowers;

    @FXML
    private Label lblNumbers;

    @FXML
    private ListView<String> lsvSymbols;

    @FXML
    private ListView<String> lsvUppers;

    @FXML
    private ListView<String> lsvLowers;

    @FXML
    private ListView<String> lsvNumbers;

    @FXML
    private Button btnSaveCharacterSet;

    @FXML
    private CheckBox chkSelectAllSymbols;

    @FXML
    private CheckBox chkSelectAllUppers;

    @FXML
    private CheckBox chkSelectAllLowers;

    @FXML
    private CheckBox chkSelectAllNumbers;

    private String characterSetFileSaved = LABEL_SAVE_MESSAGE_ITALIAN;

    private final Map<String, BooleanProperty> selectionStatesSymbols = new HashMap<>();

    private final Map<String, BooleanProperty> selectionStatesUppers = new HashMap<>();

    private final Map<String, BooleanProperty> selectionStatesLowers = new HashMap<>();

    private final Map<String, BooleanProperty> selectionStatesNumbers = new HashMap<>();

    @FXML
    public void initialize() {
        ObservableList<String> symbols = FXCollections.observableArrayList("!","\"","#","$","%","&","(",")","*","+",",","-",".","/",":",";","<","=",">","?","@","[","\\","]","^","_","`","{","|","}","~");
        ObservableList<String> uppers = FXCollections.observableArrayList("A", "B", "C", "D", "E", "F", "G", "H", "I", "J", "K", "L", "M", "N", "O", "P", "Q", "R", "S", "T", "U", "V", "W", "X", "Y", "Z");
        ObservableList<String> lowers = FXCollections.observableArrayList("a", "b", "c", "d", "e", "f", "g", "h", "i", "j", "k", "l", "m", "n", "o", "p", "q", "r", "s", "t", "u", "v", "w", "x", "y", "z");
        ObservableList<String> numbers = FXCollections.observableArrayList("0", "1", "2", "3", "4", "5", "6", "7", "8", "9");

        List<String> selectedCharactersList = new ArrayList<>();

        try {
            selectedCharactersList = Files.readAllLines(Path.of(CHARACTER_SET_FILE_NAME));
        } catch (IOException e) {
            System.out.println(e.getMessage());
        }

        setSelectedCharacters(symbols, selectedCharactersList, uppers, lowers, numbers);

        checkAllCharactersCheckbox(selectedCharactersList, symbols, uppers, lowers, numbers);

        populateCharactersListViewObjects(symbols, uppers, lowers, numbers);
    }

    private void populateCharactersListViewObjects(ObservableList<String> symbols, ObservableList<String> uppers, ObservableList<String> lowers, ObservableList<String> numbers) {
        lsvSymbols.setItems(symbols);
        lsvUppers.setItems(uppers);
        lsvLowers.setItems(lowers);
        lsvNumbers.setItems(numbers);

        lsvSymbols.setCellFactory(CheckBoxListCell.forListView(selectionStatesSymbols::get));
        lsvUppers.setCellFactory(CheckBoxListCell.forListView(selectionStatesUppers::get));
        lsvLowers.setCellFactory(CheckBoxListCell.forListView(selectionStatesLowers::get));
        lsvNumbers.setCellFactory(CheckBoxListCell.forListView(selectionStatesNumbers::get));
    }

    private void checkAllCharactersCheckbox(List<String> selectedCharactersList, ObservableList<String> symbols, ObservableList<String> uppers, ObservableList<String> lowers, ObservableList<String> numbers) {
        chkSelectAllSymbols.setSelected(selectedCharactersList.get(0).length() == symbols.toArray().length);
        chkSelectAllUppers.setSelected(selectedCharactersList.get(1).length() == uppers.toArray().length);
        chkSelectAllLowers.setSelected(selectedCharactersList.get(2).length() == lowers.toArray().length);
        chkSelectAllNumbers.setSelected(selectedCharactersList.get(3).length() == numbers.toArray().length);
    }

    private void setSelectedCharacters(ObservableList<String> symbols, List<String> selectedCharactersList, ObservableList<String> uppers, ObservableList<String> lowers, ObservableList<String> numbers) {
        for (String item : symbols) {
            selectionStatesSymbols.put(item, new SimpleBooleanProperty(selectedCharactersList.getFirst().contains(item)));
        }
        for (String item : uppers) {
            selectionStatesUppers.put(item, new SimpleBooleanProperty(selectedCharactersList.get(1).contains(item)));
        }
        for (String item : lowers) {
            selectionStatesLowers.put(item, new SimpleBooleanProperty(selectedCharactersList.get(2).contains(item)));
        }
        for (String item : numbers) {
            selectionStatesNumbers.put(item, new SimpleBooleanProperty(selectedCharactersList.get(3).contains(item)));
        }
    }

    @FXML
    private void onSelectAllSymbols() {
        for (BooleanProperty prop : selectionStatesSymbols.values()) {
            prop.set(chkSelectAllSymbols.isSelected());
        }
    }

    @FXML
    private void onSelectAllUppers() {
        for (BooleanProperty prop : selectionStatesUppers.values()) {
            prop.set(chkSelectAllUppers.isSelected());
        }
    }

    @FXML
    private void onSelectAllLowers() {
        for (BooleanProperty prop : selectionStatesLowers.values()) {
            prop.set(chkSelectAllLowers.isSelected());
        }
    }

    @FXML
    private void onSelectAllNumbers() {
        for (BooleanProperty prop : selectionStatesNumbers.values()) {
            prop.set(chkSelectAllNumbers.isSelected());
        }
    }

    private String composeCharacterSetString(Map<String, BooleanProperty> selectionStates) {
        StringBuilder selectionStatesBuffer = new StringBuilder();

        for (Map.Entry<String, BooleanProperty> entry : selectionStates.entrySet()) {
            if (entry.getValue().get()) {
                selectionStatesBuffer.append(entry.getKey());
            }
        }
        return selectionStatesBuffer.toString();
    }

    @FXML
    private void onSaveCharacterSet(ActionEvent event) {
        Path characterFilePath = Path.of(CHARACTER_SET_FILE_NAME);

        List<String> selectedCharactersList = List.of(
                composeCharacterSetString(selectionStatesSymbols),
                composeCharacterSetString(selectionStatesUppers),
                composeCharacterSetString(selectionStatesLowers),
                composeCharacterSetString(selectionStatesNumbers)
        );

        try {
            Files.write(characterFilePath, selectedCharactersList);
        } catch (IOException e) {
            System.err.println(e.getMessage());
        }

        Utilities.showInfoAlert(characterSetFileSaved, characterSetFileSaved);

        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.close();
    }

    public void setEnglishLanguage() {
        lblSymbols.setText(LABEL_SYMBOLS_ENGLISH);
        lblUppers.setText(LABEL_UPPERS_ENGLISH);
        lblLowers.setText(LABEL_LOWERS_ENGLISH);
        lblNumbers.setText(LABEL_NUMBERS_ENGLISH);
        chkSelectAllSymbols.setText(LABEL_CHECK_ALL_ENGLISH);
        chkSelectAllUppers.setText(LABEL_CHECK_ALL_ENGLISH);
        chkSelectAllLowers.setText(LABEL_CHECK_ALL_ENGLISH);
        chkSelectAllNumbers.setText(LABEL_CHECK_ALL_ENGLISH);
        btnSaveCharacterSet.setText(LABEL_SAVE_BUTTON_ENGLISH);
        characterSetFileSaved = LABEL_SAVE_MESSAGE_ENGLISH;
    }

    public void setItalianLanguage() {
        lblSymbols.setText(LABEL_SYMBOLS_ITALIAN);
        lblUppers.setText(LABEL_UPPERS_ITALIAN);
        lblLowers.setText(LABEL_LOWERS_ITALIAN);
        lblNumbers.setText(LABEL_NUMBERS_ITALIAN);
        chkSelectAllSymbols.setText(LABEL_CHECK_ALL_ITALIAN);
        chkSelectAllUppers.setText(LABEL_CHECK_ALL_ITALIAN);
        chkSelectAllLowers.setText(LABEL_CHECK_ALL_ITALIAN);
        chkSelectAllNumbers.setText(LABEL_CHECK_ALL_ITALIAN);
        btnSaveCharacterSet.setText(LABEL_SAVE_BUTTON_ITALIAN);
        characterSetFileSaved = LABEL_SAVE_MESSAGE_ITALIAN;
    }
}
