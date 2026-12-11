package org.passwordgenerator;

import javafx.scene.control.Alert;

public class Utilities {

    private static void showAlert(Alert.AlertType alertType, String characterSetErrorTitle, String characterSetErrorMessage) {
        Alert alert = new Alert(alertType);
        alert.setTitle(characterSetErrorTitle);
        alert.setHeaderText(characterSetErrorMessage);
        alert.showAndWait();
    }

    public static void showErrorAlert(String characterSetErrorTitle, String characterSetErrorMessage) {
        showAlert(Alert.AlertType.ERROR, characterSetErrorTitle, characterSetErrorMessage);
    }

    public static void showInfoAlert(String characterSetErrorTitle, String characterSetErrorMessage) {
        showAlert(Alert.AlertType.INFORMATION, characterSetErrorTitle, characterSetErrorMessage);
    }

    public static String getPasswordComposer(char[] characterSet, int passwordLength) {
        StringBuilder passwordComposer = new StringBuilder();

        for (int i = 0; i < passwordLength; i++) {
            passwordComposer.append(characterSet[(int) (Math.random() * characterSet.length)]);
        }
        return passwordComposer.toString();
    }
}
