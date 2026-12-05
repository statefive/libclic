/**
 * Copyright 2019 www.statefive.org
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.typesafe.clic.properties;

import java.util.List;
import org.statefive.clic.properties.PropertiesSource;

/**
 * Fallback source; all source implementations must implement this interface to
 * be processed by the {@link TypesafeConfigReader}.
 * 
 * @since 1.1
 * 
 * @param <S> Properties source.
 */
public interface TypesafeFallbackPropertiesSource<S> extends PropertiesSource<S> {
    
    /**
     * Get the list of fallback names.
     * 
     * @return non-{@code null} fallback names; may be empty.
     */
    List<String> getFallbackNames();
    
    /**
     * Add the name of the specified fallback source.
     * 
     * @param name non-{@code null} fallback name.
     * 
     * @return {@code true} if the name was added, {@code false} otherwise.
     */
    boolean addFallBackName(String name);
}
