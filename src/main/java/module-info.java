module org.example.passwordgenerator {
    requires javafx.controls;
    requires javafx.fxml;
    requires jdk.jfr;


    opens org.passwordgenerator;

    exports org.passwordgenerator;
}