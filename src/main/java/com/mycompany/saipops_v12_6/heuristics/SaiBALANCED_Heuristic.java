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
public   class SaiBALANCED_Heuristic  extends Sai_BASE_Heuristic{
    //
       
    public SaiBALANCED_Heuristic (  Set<Attributes> attributes ,     
            TreeMap<String, Double>  objectiveFunctionMap  ){
          
        super(attributes ,   objectiveFunctionMap) ;
          
    }//end constructor method
    
    @Override
    protected TreeSet<String>  selectBranchingVariable  (){
        TreeSet<String>  winners = new  TreeSet<String> ();
   
        winners.addAll( getPrimaryOnlyVariables());
        boolean doPrimaryOnlyVariablesExist = ! winners.isEmpty();
        if (winners.isEmpty()){
            winners.addAll(this.primaryVariablesWithFrequency_AtLowestDim.keySet() );
        }
        
        final int LOWEST_PRIMARY_DIM= this.lowestKnownPrimaryDimension;
        final int LOWEST_SECONDARY_DIM= doPrimaryOnlyVariablesExist ? BILLION: this.lowestKnownSecondaryDimension;
        
        //prepare obj magn map for the down branch
        TreeMap<String, Double>   downBranch_ObjFuncMap  = null;
        if (LOWEST_PRIMARY_DIM==ONE) {
            downBranch_ObjFuncMap  = getDownBranch_ObjFuncMap(winners);
        }
        //
        TreeMap<String, Double>   upBranch_ObjFuncMap  = null;
        if (LOWEST_SECONDARY_DIM==ONE) {
            upBranch_ObjFuncMap  = getModifiedObjFuncMap (winners);
        }
        
        if (LOWEST_PRIMARY_DIM> ONE && LOWEST_SECONDARY_DIM > ONE ) {
            //use POPS
            //highest obj magn
            winners = MathUtils.getMaxObjMagn(winners, objectiveFunctionMap );
        }else if (LOWEST_PRIMARY_DIM> ONE && LOWEST_SECONDARY_DIM == ONE ){
            //use TED
            winners =   MathUtils.getMaxObjMagn( winners, upBranch_ObjFuncMap );
        }else   if (LOWEST_PRIMARY_DIM == ONE && LOWEST_SECONDARY_DIM == ONE){
            //use both modified maps
            winners = MathUtils.getMaxiMinFrequency (winners,  upBranch_ObjFuncMap, downBranch_ObjFuncMap)  ;      
        }else {
            //use only the down branch modified map
            winners = MathUtils.getMaxiMinFrequency (winners,  objectiveFunctionMap , downBranch_ObjFuncMap)  ;    
        }
         
        //tie break on highest frequency
        winners = MathUtils.getMaxiMinFrequency (winners, this.primaryVariablesWithFrequency_AtLowestDim, new  TreeMap<String, Double>  ())  ;  
                
        return winners;
    }    
    
    private TreeMap<String, Double>   getDownBranch_ObjFuncMap ( TreeSet<String> winners){
        
        TreeMap<String, Double> downObjFuncMap = new TreeMap<String, Double> ();
        
        for (Map.Entry <String , TreeSet<String>  > entry:  primaryVariableFixes_AtDimOne.entrySet() ){
            if (!winners.contains( entry.getKey())) continue;
            downObjFuncMap .put(entry.getKey(), MathUtils.objMagnSum( entry.getValue(), objectiveFunctionMap)) ;
        }
        
        return downObjFuncMap;
        
    }
   
    private TreeMap<String, Double>   getModifiedObjFuncMap ( TreeSet<String> winners){
        
        TreeMap<String, Double> modifiedObjFuncMap = new TreeMap<String, Double> ();
        
        //first fill up the map with the original objective magnitude
        for (String var: winners ){
            modifiedObjFuncMap.put (var, Math.abs ( this.objectiveFunctionMap.get(var))) ;
        }
        
        //now run BCP at level 2 
        /* 
        for (;;){
            int  numAdditionsInThisIteration = ZERO;
            for (String key : secondaryVariables_AtLowestDim.keySet()){
                 
                //
                TreeSet<String> currentImplications  = secondaryVariables_AtLowestDim.get(key);
                TreeSet<String> copyOfcurrentImplications = new  TreeSet<String>  ();
                copyOfcurrentImplications.addAll(currentImplications);
                for (String impl: currentImplications){
                    TreeSet<String> implicationsToAdd =   secondaryVariables_AtLowestDim.get(impl);
                    if (implicationsToAdd !=null) {
                        copyOfcurrentImplications.addAll( implicationsToAdd);                        
                    }                    
                }        
                numAdditionsInThisIteration += (copyOfcurrentImplications.size() - currentImplications.size()) ;
                secondaryVariables_AtLowestDim.put(key,copyOfcurrentImplications );                
            }            
            if (numAdditionsInThisIteration==ZERO) break;
        }
        */
        
        for (String winner: winners){
            double current = modifiedObjFuncMap.get (winner );
            
            //if this lowest dim primary var is also a secondary var at dim 1
            if (null!= secondaryVariables_AtLowestDim.get(winner)){
                modifiedObjFuncMap.put (winner, current + MathUtils.objMagnSum(secondaryVariables_AtLowestDim.get(winner) , objectiveFunctionMap) );            
            }
            
        } 
        
        return modifiedObjFuncMap;
    }
   
    
}
