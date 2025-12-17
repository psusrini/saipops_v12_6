/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.saipops_v12_6.preprocessing;
  
import com.mycompany.saipops_v12_6.constraints.*;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

/**
 *
 * @author sst119
 */
public class NeutralVariableFixer {
    
    public static void fixVariables ( List<LowerBoundConstraint> lbcList, TreeMap<String, Double>  objectiveFunctionMap ){
        //find neutral variables that only appear in 1 sign
        //if positive only , fix to 1
        //if negative only,  fix to 0
        
        Set<String> positiveVariables  = new HashSet<String> ();
        Set<String> negativeVariables = new HashSet<String> ();
        
        for (LowerBoundConstraint lbc : lbcList){
            lbc.getNeutralvariables( positiveVariables, negativeVariables);
        }
        
        Set<String> positiveOnlyVariables  = new HashSet<String> ();
        Set<String> negativeOnlyVariables = new HashSet<String> ();
        
        positiveOnlyVariables.addAll(positiveVariables);
        positiveOnlyVariables.removeAll( negativeVariables);
        
        negativeOnlyVariables.addAll( negativeVariables);
        negativeOnlyVariables.removeAll(positiveVariables );
        
        TreeMap<String, Boolean> fixings = new TreeMap<String, Boolean> ();
        for (String pVar: positiveOnlyVariables){
            fixings.put (pVar, true );
        }
        for (String nVar : negativeOnlyVariables){
            fixings.put (nVar, false);
        }
        
        TreeSet<String> emptySet =new TreeSet<String> () ;
        for (LowerBoundConstraint lbc : lbcList){
            lbc.applyKnownFixings(fixings, emptySet );
        }
        
    }
    
    
}
