package CoreClasses;


public class ITEM {
    
    private String item_name;
    private String waste_type;
    private double weight;
    private final int house_id;
    private boolean isCollected;
    private int collectedBy=-1;
    
    public ITEM(int house_id,String item_name,String waste_type,double weight){
        
        this.house_id=house_id;
        this.item_name=item_name;
        this.waste_type=waste_type;
        this.weight=weight;
        this.isCollected = false;
        
    }
    
    //setters
    
    public void setCollected(boolean collected) { 
        this.isCollected = collected; 
    }
    public void setCollectedBy(int collectedBy) { 
        this.collectedBy = collectedBy;
    }
    
    //getters
    public int get_house_id(){
        return house_id; 
    }
    
    public String get_item_name(){
        return item_name;
    }
    
    public String get_waste_type(){
        return waste_type;
    }
    
    public double get_weight(){
        return weight;
    }  
    
    public boolean isCollected(){
        return isCollected; 
    }
    
    public int getCollectedBy(){
        return collectedBy; 
    }
    
}
