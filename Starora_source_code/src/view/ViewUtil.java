package view;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import java.io.IOException;

public class ViewUtil {
    public static FXMLLoader createFXMLLoader(String fxmlName) {
        return new FXMLLoader(ViewUtil.class.getResource("/resources/" + fxmlName));
    }

    public static Parent loadFXML(String fxmlName) throws IOException {
        return createFXMLLoader(fxmlName).load();
    }
}
