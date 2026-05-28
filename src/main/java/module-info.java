module com.example.netcafe.netclient {
    requires javafx.controls; requires javafx.fxml; requires com.sun.jna.platform; requires com.sun.jna;
    opens com.example.netcafe.netclient to javafx.fxml; exports com.example.netcafe.netclient;
}