package CoreClasses;

import Manager.WasteCalculatorManager;

public class Resident {
    
    private String headname;
    private String headsurname;
    private String headcontact;
    private String headaddress;
    private int head_id;
    private String head_pin;
    
    public Resident(String headname,String headsurname,String headcontact,String headaddress,int head_id,String head_pin){
        this.headname=headname;
        this.headsurname=headsurname;
        this.headcontact=headcontact;
        this.headaddress=headaddress;
        this.head_id=head_id;
        this.head_pin=head_pin;
    }
    
    //getters
    public String getheadname(){
        return headname;
    }
    
    public String getheadsurname(){
        return headsurname;
    }    
    
    public String getheadcontact(){
        return headcontact;
    } 
    
    public String getheadaddress(){
        return headaddress;
    }    
    
    public int gethead_id(){
        return head_id;
    } 
    
    public String gethead_pin(){
        return head_pin;
    }      
    
}
