/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.dslapp.repository;

import java.util.HashMap;
import java.util.Map;


/**
 *
 * @author Vitor Rodrigues
 */

public class MemoryRepository {
    private final Map<String, Object> variables = new HashMap<>();
    
    public void setVariable(String name, Object value){
        variables.put(name, value);
    }
    
    public Object getVariable(String name){
        return variables.get(name);
    }
    
    public Map<String, Object> getAllVariables(){
        return variables;
    }
}
