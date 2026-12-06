module um.tds {
    requires javafx.controls;
    requires javafx.fxml;
	requires javafx.base;
	requires jdk.compiler;

    opens um.tds.fxml to javafx.fxml;
    exports um.tds.aplicacion;
}
