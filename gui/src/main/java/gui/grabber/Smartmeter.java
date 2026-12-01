package gui.grabber;

import eventbroker.Event;
import org.json.JSONObject;

import java.util.concurrent.ConcurrentHashMap;

public class Smartmeter extends Grabber{
    //threadsafe hashmap
    private ConcurrentHashMap<String, Double> vermogenPerDevice = new ConcurrentHashMap<>();

    @Override
    protected void analyseEvent(Event event){

        JSONObject json = new JSONObject(event.getPayload());
        if(event.getType().equals("device-data")){
        Double  power   =  json.getDouble("power");
        String id = json.getString("id");
        vermogenPerDevice.put(id, power);
        super.analyseEvent(event);}
    }

    public double getTotalLoad(){
        double som=0;
        for(Double vermogen: vermogenPerDevice.values()){
            if(vermogen<0){
                som+=vermogen;
            }
        }
        return som;
    }
    public double getPVGeneration(){
        double som=0;
        for(Double vermogen: vermogenPerDevice.values()){
            if(vermogen>0){
                som+=vermogen;
            }
        }
        return som;
    }
}
