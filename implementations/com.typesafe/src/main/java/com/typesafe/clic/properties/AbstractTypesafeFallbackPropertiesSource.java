/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.typesafe.clic.properties;

import java.util.ArrayList;
import java.util.List;

/**
 * Fallback implementation.
 * 
 * @since 1.1
 * 
 * @param <S> Properties source.
 */
public abstract class AbstractTypesafeFallbackPropertiesSource<S>
        implements TypesafeFallbackPropertiesSource<S> {

    /**
     * Fallback name.
     */
    private final List<String> fallbackNames = new ArrayList<>();
    
    /**
     * {@inheritDoc}
     */
    @Override
    public List<String> getFallbackNames() {
        return fallbackNames;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean addFallBackName(String name) {
        return fallbackNames.add(name);
    }
    
}
