package CoreClasses;

public class Collector {
    
    private final int collector_ID;
    private String collector_name;
    private String collector_service_area;
    private String collector_pin;
    
    public Collector(String collector_name,String collector_service_area,int collector_ID,String collector_pin){
        this.collector_ID=collector_ID;
        this.collector_name=collector_name;
        this.collector_service_area=collector_service_area;
        this.collector_pin = collector_pin;
    }
    
    
    public void setcollectorName(String collector_name){
        this.collector_name = collector_name; 
    }
    public void setcollectorArea(String collector_service_area){
        this.collector_service_area = collector_service_area; 
    }
    public void setcollectorpin(String collector_pin){
        this.collector_pin=collector_pin;
    }
    
    public int get_collector_ID(){
        return collector_ID;
    }
    public String get_collector_name(){
        return collector_name;
    }
    public String get_collector_service_area(){
        return collector_service_area;
    }
     public String get_collector_pin(){
        return collector_pin;
    }
       
}
