/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.dslapp.service;
import com.dslapp.model.Token;
import com.dslapp.repository.MemoryRepository;
import java.util.HashMap;

import java.util.List;
import java.util.Map;

/**
 *
 * @author Vitor Rodrigues
 */
public class DslService {
    private final MemoryRepository repository;
    
    public DslService(MemoryRepository repository){
        this.repository = repository;
    }
    
    public Map<String, Object> execute(String code){
        LexerService lexer = new LexerService(code);
        List<Token> tokens = lexer.tokenize();
        
        com.dslapp.parser.Parser parser = new com.dslapp.parser.Parser(tokens);
        java.util.List<com.dslapp.parser.ast.Stmt> program = parser.parse();

        com.dslapp.runtime.Interpreter interp = new com.dslapp.runtime.Interpreter(repository);
        interp.execute(program);

        Map<String, Object> response = new HashMap<>();
        response.put("output", interp.getOutput());
        response.put("variables", repository.getAllVariables());
        return response;
    
    }
}
