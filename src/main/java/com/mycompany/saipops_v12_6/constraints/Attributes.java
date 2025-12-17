/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.saipops_v12_6.constraints;
     
import static com.mycompany.saipops_v12_6.Constants.*;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

/**
 *
 * @author sst119
 */
public class Attributes {
    
    public String constraintName ;
    
    public int primaryDimension = BILLION; 
    public TreeSet<String   >  fractionalPrimaryVariables    = new TreeSet<String   > ();
    public TreeSet<String   >  allPrimaryVariables    = new TreeSet<String   > ();
    
    public int secondaryDimension = BILLION; 
    public TreeSet<String   >  fractionalSecondaryVariables    = new TreeSet<String   > ();
        
    public int constraintSize = -ONE;
    public TreeSet<String>  fractionalNeutralVariables = new TreeSet<String>(); 
 
    public boolean hasFractionalVariables () {
        return fractionalPrimaryVariables .size() +  fractionalSecondaryVariables.size()  + 
                fractionalNeutralVariables .size()   > ZERO;
    } 
    
    public boolean hasFractionalPrimaryVariables () {
        return fractionalPrimaryVariables .size()   > ZERO;
    }
    
    public boolean hasFractionalSecondaryVariables () {
        return this.fractionalSecondaryVariables.size()   > ZERO;
    }
   
    public boolean hasFractionalNeutralVariables () {
        return fractionalNeutralVariables.size()  > ZERO;
    }
    
}
