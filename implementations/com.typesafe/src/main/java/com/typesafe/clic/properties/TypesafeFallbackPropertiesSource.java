/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.typesafe.clic.properties;

import java.util.List;
import org.statefive.clic.properties.PropertiesSource;

/**
 * Fallback source.
 * 
 * @since 1.1
 * 
 * @param <S> Properties source.
 */
public interface TypesafeFallbackPropertiesSource<S> extends PropertiesSource<S> {
    
    /**
     * Get the fallback name.
     * 
     * @return non-{@code null} fallback name.
     */
    List<String> getFallbackNames();
    
    /**
     * Set the name of the fallback source.
     * 
     * @param name non-{@code null} fallback name.
     * 
     * @return {@code true} if the name was added, {@code false} otherwise.
     */
    boolean addFallBackName(String name);
}
