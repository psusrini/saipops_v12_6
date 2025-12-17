/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.saipops_v12_6.heuristics;
    
 
import static com.mycompany.saipops_v12_6.Constants.*; 
import com.mycompany.saipops_v12_6.constraints.*;
import com.mycompany.saipops_v12_6.utils.MathUtils;
import java.util.ArrayList;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

/**
 *
 * @author sst119
 *  
 * 
 *  
 */
public   class SaiTED_Heuristic  extends Sai_BASE_Heuristic{
    //
       
    public SaiTED_Heuristic (  Set<Attributes> attributes ,     
            TreeMap<String, Double>  objectiveFunctionMap  ){
          
        super(attributes ,   objectiveFunctionMap) ;
          
    }//end constructor method
    
    @Override
    protected TreeSet<String>  selectBranchingVariable  (){
        TreeSet<String>  winners = new  TreeSet<String> ();
   
        winners.addAll( getPrimaryOnlyVariables());
        
        if (this.lowestKnownSecondaryDimension > ONE || !winners.isEmpty()){
            //same as POPS
         
            if (winners.isEmpty()){
                winners.addAll(this.primaryVariablesWithFrequency_AtLowestDim.keySet() );
            }

            //highest obj magn
            winners = MathUtils.getMaxObjMagn(winners, objectiveFunctionMap );

            //tie break on highest frequency
            winners = MathUtils.getMaxiMinFrequency (winners, this.primaryVariablesWithFrequency_AtLowestDim, new  TreeMap<String, Double>  ())  ;  
            
        } else {
            
            TreeSet<String> candidates = new  TreeSet<String>() ;
            candidates.addAll(this.primaryVariablesWithFrequency_AtLowestDim.keySet());
            
            //get objective map that has level 2 BCP objectives for dominating triggers, and 0 for dominated triggers
            final TreeMap<String, Double>  BCP_OBJ_MAGNITUDE_MAP = getModifiedObjFuncMap (candidates);
            
            winners =   MathUtils.getMaxObjMagn( candidates, BCP_OBJ_MAGNITUDE_MAP);
            
            //tie break on highest frequency
            winners = MathUtils.getMaxiMinFrequency (winners, this.primaryVariablesWithFrequency_AtLowestDim, new  TreeMap<String, Double>  ())  ;  
            
        }
        
        return winners;
    }    
    
   
    private TreeMap<String, Double>   getModifiedObjFuncMap ( TreeSet<String> winners){
        
        TreeMap<String, Double> modifiedObjFuncMap = new TreeMap<String, Double> ();
        
        //first fill up the map with the original objective magnitude
        for (String var: winners ){
            modifiedObjFuncMap.put (var, Math.abs ( this.objectiveFunctionMap.get(var))) ;
        }
        
        //now run BCP at level 2 and identify dominated triggers
        
        TreeSet<String> dominatedVariables = new TreeSet<String>   ();
         
        for (;;){
            int  numAdditionsInThisIteration = ZERO;
            for (String key : secondaryVariables_AtLowestDim.keySet()){
                 
                if (dominatedVariables.contains(key))  continue;
                //
                TreeSet<String> currentImplications  = secondaryVariables_AtLowestDim.get(key);
                TreeSet<String> copyOfcurrentImplications = new  TreeSet<String>  ();
                copyOfcurrentImplications.addAll(currentImplications);
                for (String impl: currentImplications){
                    TreeSet<String> implicationsToAdd =   secondaryVariables_AtLowestDim.get(impl);
                    if (implicationsToAdd !=null) {
                        copyOfcurrentImplications.addAll( implicationsToAdd);
                        if (winners.contains(key)){
                            dominatedVariables.add(impl);
                        }
                    }                    
                }        
                numAdditionsInThisIteration += (copyOfcurrentImplications.size() - currentImplications.size()) ;
                secondaryVariables_AtLowestDim.put(key,copyOfcurrentImplications );                
            }            
            if (numAdditionsInThisIteration==ZERO) break;
        }
        
        for ( String dom:  dominatedVariables){
            modifiedObjFuncMap.put (dom, DOUBLE_ZERO );
        }
        for (String winner: winners){
            if (dominatedVariables.contains(winner))continue;
            double current = modifiedObjFuncMap.get (winner );
            
            //if this lowest dim primary var is also a secondary var at dim 1
            if (null!= secondaryVariables_AtLowestDim.get(winner)){
                modifiedObjFuncMap.put (winner, current + MathUtils.objMagnSum(secondaryVariables_AtLowestDim.get(winner) , objectiveFunctionMap) );            
            }
            
        } 
        
        return modifiedObjFuncMap;
    }
   
    
}
