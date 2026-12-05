/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.typesafe.clic.properties;

/**
 * Named resource.
 * 
 * @since 1.1
 */
public class TypesafePropertiesNamedResource extends AbstractTypesafeFallbackPropertiesSource<String> {

    /**
     * Name of the resource.
     */
    private final String resource;
    
    /**
     * Create a new resource from the given resource name.
     * 
     * @param resource non-{@code null} existing resource.
     */
    public TypesafePropertiesNamedResource(String resource) {
        this.resource = resource;
    }
    
    /**
     * Get the resource name.
     * 
     * @return non-{@code null} resource name.
     */
    @Override
    public String getSource() {
        return resource;
    }
    
}
