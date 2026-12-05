package gui;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.StringProperty;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import network.Network;

import java.io.IOException;
import java.net.InetAddress;
import java.net.UnknownHostException;

public class ConnectWindow extends Scene {
    Stage primaryStage;
    StringProperty portProperty;
    StringProperty hostProperty;
    Label error;
    Network network;

    public ConnectWindow(Stage primaryStage, Network network) {
        var root = new VBox(16);
        root.setAlignment(Pos.CENTER);
        super(root, 500, 150);
        this.primaryStage = primaryStage;
        this.network=network;
        this.setFill(Color.LIGHTGRAY);

        var hostContainer = new HBox(16);
        hostContainer.setAlignment(Pos.CENTER);
        var hostText = new Label("Set host:");
        hostText.setFont(Font.font(16));
        hostContainer.getChildren().add(hostText);

        var hostTextField = new TextField();
        hostTextField.setMaxWidth(64);
        hostTextField.setTooltip(new Tooltip("Host"));
        hostTextField.setAlignment(Pos.CENTER);
        hostProperty = hostTextField.textProperty();
        hostContainer.getChildren().add(hostTextField);
        root.getChildren().add(hostContainer);

        var portContainer = new HBox(16);
        portContainer.setAlignment(Pos.CENTER);
        var portText = new Label("Set port number:");
        portText.setFont(Font.font(16));
        portContainer.getChildren().add(portText);

        var portTextField = new TextField();
        portTextField.setMaxWidth(64);
        portTextField.setTooltip(new Tooltip("Port number"));
        portTextField.setAlignment(Pos.CENTER);
        portProperty = portTextField.textProperty();
        portContainer.getChildren().add(portTextField);
        root.getChildren().add(portContainer);

        error = new Label();
        error.setFont(Font.font(16));
        error.setTextFill(Color.RED);
        root.getChildren().add(error);

        var button = new Button("Ok");
        button.setFont(Font.font(16));
        button.setOnAction(new EventHandler<ActionEvent>() {
            public void handle(ActionEvent event) {
                submitHandler();
            }
        });
        root.getChildren().add(button);
    }

    void submitHandler() {
        try {
            InetAddress host = InetAddress.getByName(hostProperty.getValue().trim());
            try {
                int port = Integer.parseInt(portProperty.getValue().trim());
                if (port < 1024 || port > 65535) {
                    portProperty.setValue("");
                    setError("Please enter a number between 1024 and 65535");
                } else {
                    try {
                        network.connect(host,port);
                        primaryStage.close();
                    } catch (Exception e) {
                        setError("Fout bij verbinding, poort al bezet?");
                    }
                }
            } catch (NumberFormatException e) {
                portProperty.setValue("");
                setError("Please enter a number!");
            }
        } catch (UnknownHostException e) {
            hostProperty.setValue("");
            setError("Please enter a valid host address");
        }

    }

    void setError(String errorMessage) {
        error.setText(errorMessage);
    }
}
