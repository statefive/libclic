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

import com.typesafe.config.Config;
import com.typesafe.config.ConfigFactory;
import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import org.statefive.clic.ClcException;
import org.statefive.clic.properties.AbstractPropertiesReader;
import org.statefive.clic.properties.PropertiesLoadException;
import org.statefive.clic.properties.PropertiesSource;

/**
 * Typesafe configuration reader.
 */
public class TypesafeConfigReader extends AbstractPropertiesReader<Config> {

    /**
     * Properties.
     */
    private Config config;

    /**
     * Read the given properties source. Only implementations of
     * {@link TypesafeFallbackPropertiesSource} are accepted. If there are
     * fallbacks associated with the source they will be loaded too. Note that
     * system properties are not included since the newline splits a quote onto
     * a newline and breaks the CLC parsing process.
     *
     * @param source non-{@code null} properties source.
     *
     * @return the configuration if it could be parsed.
     *
     * @throws ClcException if the properties are not an instance of
     * {@link TypesafeFallbackPropertiesSource}.
     */
    @Override
    public Config read(PropertiesSource source) throws ClcException, PropertiesLoadException {
        if (source instanceof TypesafeFallbackPropertiesSource) {
            TypesafeFallbackPropertiesSource fallbackSource = (TypesafeFallbackPropertiesSource) source;
            // add fallback sources:
            List<Config> fallbacks = new ArrayList<>();
            List<String> fallbackNames = fallbackSource.getFallbackNames();
            for (String fallback : fallbackNames) {
                fallbacks.add(ConfigFactory.parseResources(fallback));
            }
            if (source instanceof TypesafePropertiesStreamResource) {
                try {
                    config = ConfigFactory.parseString(getResourceData(
                            (TypesafePropertiesStreamResource) source));
                } catch (IOException ex) {
                    throw new ClcException(ex.getMessage());
                }
            } else if (source instanceof TypesafePropertiesNamedResource) {
                config = ConfigFactory.parseResources(
                        ((TypesafePropertiesNamedResource) source).getSource());
            }
            // add the fallbacks now the configuration is loaded:
            for (Config fallback : fallbacks) {
                config = config.withFallback(fallback).resolve();
            }
        } else {
            throw new ClcException("Cannot load properties using "
                    + source.getClass().getName());
        }
        return config;
    }

    /**
     * Get the configuration.
     *
     * @return non-{@code null} configuration.
     */
    @Override
    public Config getProperties() {
        return config;
    }

    /**
     * Get the data from the specified resource stream.
     *
     * @param source non-{@code null} properties resource.
     *
     * @return data from the stream.
     *
     * @throws IOException if the resource does not exist or cannot be read.
     */
    private String getResourceData(TypesafePropertiesStreamResource source) throws IOException {
        InputStream is = TypesafeConfigReader.class.getResourceAsStream(source.getSource());
        BufferedInputStream bis = new BufferedInputStream(is);
        ByteArrayOutputStream buf = new ByteArrayOutputStream();
        for (int result = bis.read(); result != -1; result = bis.read()) {
            buf.write((byte) result);
        }
        bis.close();
        is.close();
        return buf.toString();
    }

}
