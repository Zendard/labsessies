package gui.logger;

import javafx.collections.FXCollections;

import javafx.collections.ObservableList;
import org.json.JSONObject;

public class LogModel {
    private final ObservableList<String> logLijst = FXCollections.observableArrayList();
    public void addLog(String log){
        logLijst.add(log);
    }
    public ObservableList<String> getLogLijst(){return this.logLijst;}
}
