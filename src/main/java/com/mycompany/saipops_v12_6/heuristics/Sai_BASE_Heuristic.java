/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.saipops_v12_6.heuristics;

import static com.mycompany.saipops_v12_6.Constants.BILLION;
import static com.mycompany.saipops_v12_6.Constants.DOUBLE_ONE;
import static com.mycompany.saipops_v12_6.Constants.DOUBLE_ZERO;
import static com.mycompany.saipops_v12_6.Constants.ONE;
import static com.mycompany.saipops_v12_6.Constants.TWO;
import static com.mycompany.saipops_v12_6.Constants.ZERO;
import static com.mycompany.saipops_v12_6.Parameters.PERF_VARIABILITY_RANDOM_GENERATOR;
import com.mycompany.saipops_v12_6.constraints.Attributes;
import com.mycompany.saipops_v12_6.utils.MathUtils;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

/**
 *
 * @author sst119
 */
public abstract class Sai_BASE_Heuristic {
     
    protected  Set<Attributes> attributes;
    protected  TreeMap<String, Double>  objectiveFunctionMap;
    
    protected  TreeMap<String , Double>  neutralVariables_WithScore   = new  TreeMap<String , Double>   ();
    
    protected int lowestKnownSecondaryDimension = BILLION;
    //secondary variable and the primary variables it will fix if the lowestKnownSecondaryDimension is 1 
    protected  TreeMap<String , TreeSet<String>  >  secondaryVariables_AtLowestDim   = new  TreeMap<String , TreeSet<String>  >   ();
    protected  TreeSet<String > allFractionalSecondaryVariables = new TreeSet<String >();
    
    protected int lowestKnownPrimaryDimension = BILLION;
    protected  TreeMap<String , Double>  primaryVariablesWithFrequency_AtLowestDim   = new  TreeMap<String , Double>   ();
    //
    //used by the balanced heuristic
    protected  TreeMap<String , TreeSet<String>  >  primaryVariableFixes_AtDimOne   = new  TreeMap<String , TreeSet<String>  >   ();
    
    public Sai_BASE_Heuristic (  Set<Attributes> attributes ,     
            TreeMap<String, Double>  objectiveFunctionMap  ){
                      
        this. objectiveFunctionMap = objectiveFunctionMap;
        this.attributes = attributes;    
        
        // populate the maps  
        for (Attributes attr: attributes){
            
            if (attr.hasFractionalNeutralVariables()){
                double score = Math.pow( TWO, TWO - attr.constraintSize);
                for (String neutralVar : attr.fractionalNeutralVariables){
                    //
                    Double currentScore =  neutralVariables_WithScore.get (neutralVar)  ;
                    if (null == currentScore)currentScore= DOUBLE_ZERO;
                    neutralVariables_WithScore.put (neutralVar,score+ currentScore)  ;
                }
            }
            
            if (attr.hasFractionalSecondaryVariables()){ 
                
                allFractionalSecondaryVariables.addAll( attr.fractionalSecondaryVariables);
                
                if (lowestKnownSecondaryDimension > attr.secondaryDimension){
                    lowestKnownSecondaryDimension = attr.secondaryDimension;
                    secondaryVariables_AtLowestDim.clear();                   
                } 
                
                for (String sVar : attr.fractionalSecondaryVariables){
                    if (lowestKnownSecondaryDimension == attr.secondaryDimension){
                        //for every fractional secondary var, append the list of primary variables in this constraint
                        TreeSet<String> current = secondaryVariables_AtLowestDim.get (sVar) ;
                        if (current ==null)   current=     new TreeSet<String> ();
                        current.addAll( attr.allPrimaryVariables);
                        secondaryVariables_AtLowestDim.put (sVar, current) ;   
                    }                    
                }                  
            }
            
                             
            if (attr.hasFractionalPrimaryVariables()){ 
                               
                if (lowestKnownPrimaryDimension > attr.primaryDimension){                    
                    lowestKnownPrimaryDimension = attr.primaryDimension;                   
                    this.primaryVariablesWithFrequency_AtLowestDim.clear();                    
                }
                
                for (String var: attr.fractionalPrimaryVariables ){
                    if (lowestKnownPrimaryDimension == attr.primaryDimension){
                        //
                        Double currentFreq= primaryVariablesWithFrequency_AtLowestDim .get ( var);
                        if (null==currentFreq)currentFreq=DOUBLE_ZERO;
                        primaryVariablesWithFrequency_AtLowestDim .put ( var, currentFreq + DOUBLE_ONE);                  
                    }  
                    
                    if (ONE == attr.primaryDimension){
                        TreeSet<String> current = primaryVariableFixes_AtDimOne.get (var);   
                        if (null ==current)current = new TreeSet<String> ();
                        current.addAll( attr.allPrimaryVariables);
                        current.remove( var);
                        primaryVariableFixes_AtDimOne.put (var, current);   
                    }                    
                }
            } 
                      
        }//for all attrs
             
    }//end constructor method
        
    public String getBranchingVariable() {
        TreeSet<String>  candidates  ;
        
        if ( primaryVariablesWithFrequency_AtLowestDim.isEmpty()){            
            //Only neutral vars (no primary). Use MOM_S on neutral vars         
            candidates = getMOMS ( ) ;
        } else  candidates =   selectBranchingVariable()  ;
        
        //random tiebreak        
        String[] candidateArray = candidates.toArray(new String[ZERO]);        
        return candidateArray[ PERF_VARIABILITY_RANDOM_GENERATOR.nextInt(candidates.size())];
    }
    
    protected abstract TreeSet<String>  selectBranchingVariable  ();
    
    protected TreeSet<String>  getPrimaryOnlyVariables  (){
        TreeSet<String>  winners = new  TreeSet<String> ();
        
        winners.addAll( this.primaryVariablesWithFrequency_AtLowestDim.keySet());
        winners.removeAll( this.allFractionalSecondaryVariables);
        
        return winners;        
    }
    
    // 
    private TreeSet<String>  getMOMS  (){
        TreeSet<String>  candidates   = new TreeSet<String> ();
        candidates.addAll( neutralVariables_WithScore.keySet());
        return     MathUtils.findMaxValue (candidates, neutralVariables_WithScore  ) ;        
    }
    
 
    
}
