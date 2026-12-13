package pmvf;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        Scene scene = new Scene(FXMLLoader.load(App.class.getResource("main.fxml")));
        stage.setTitle("PMVF - Marital Verification");
        stage.setScene(scene);
        stage.show();
    }
}
