module com.datnamedoo.www {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;
    requires java.base;
    requires java.desktop;
    requires javafx.base;

    


    opens com.datnamedoo.www to javafx.fxml;
    exports com.datnamedoo.www;
}
