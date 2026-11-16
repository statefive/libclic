/**
 * Copyright 2019 www.statefive.org
 *
 * Licensed under the Apache License, Version 2.0 (the "License"); you may not
 * use this file except in compliance with the License. You may obtain a copy of
 * the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS, WITHOUT
 * WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied. See the
 * License for the specific language governing permissions and limitations under
 * the License.
 */
package org.statefive.clic.properties;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.joor.Reflect;
import org.junit.After;
import org.junit.AfterClass;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import org.statefive.clic.ClcParser;
import org.statefive.clic.Clc;
import org.statefive.clic.ClcException;
import org.statefive.clic.GlobalConfiguration;
import org.statefive.clic.OptionsTypeEnum;
import org.statefive.clic.valuetype.ValueType;

/**
 * Test that the methods
 * {@link AbstractConfigurationGenerator#generateConfiguration(java.util.Map)}
 * and
 * {@link AbstractConfigurationGenerator#generateConfiguration(java.util.Map, java.util.Map)}
 * are valid using the test implementation of
 * {@link BasicPropertiesClcGenerator}.
 *
 * @author rich
 */
public class AbstractClcGeneratorTest {

    /**
     * Configuration generation under test.
     */
    private BasicPropertiesClcGenerator generator = null;

    /**
     * Properties bindings for properties readers.
     */
    private final PropertiesListenerBindings propsBindings = PropertiesListenerBindings.getInstance();

    /**
     * Initialise value types.
     */
    @BeforeClass
    public static void setUpClass() throws Exception {
        Clc.initialiseValueTypeFactory();
    }

    /**
     * Clear all value types.
     */
    @AfterClass
    public static void tearDownUpClass() throws Exception {
        PropertiesTestHelper.clearValueTypes();
    }

    /**
     * Initialise the configuration generator.
     */
    @Before
    public void setUp() throws Exception {
        generator = new BasicPropertiesClcGenerator();
    }

    /**
     * Inspired by:
     * https://stackoverflow.com/questions/3301635/change-private-static-final-field-using-java-reflection
     */
    @After
    public void tearDown() throws Exception {
        Reflect.on(propsBindings).set("instance", null);
        Reflect.onClass(Clc.class).set("instance", null);
    }

    /**
     * Set the class generator fields with the given arguments.
     *
     * @param filter filter; may be {@code null}.
     *
     * @param typeInferralConfig type inference configurationl if {@code null},
     * a new default configuration will be created.
     *
     * @param header {@code true} to set global header.
     *
     * @param pad {@code true} to pad.
     *
     * @param insertDefaults {@code true} to insert property defaults.
     */
    private void setFields(PropertyNameFilter filter,
            TypeInferralConfig typeInferralConfig, boolean header, boolean pad,
            boolean insertDefaults) {
        setFields(filter, typeInferralConfig, header, pad, insertDefaults,
                true, null);
    }

    /**
     * Set the class generator fields with the given arguments.
     *
     * @param filter filter; may be {@code null}.
     *
     * @param typeInferralConfig type inference configurationl if {@code null},
     * a new default configuration will be created.
     *
     * @param header {@code true} to set global header.
     *
     * @param pad {@code true} to pad.
     *
     * @param insertDefaults {@code true} to insert property defaults.
     *
     * @param help {@code true} to set help (the default), {@code false} for no
     * help.
     */
    private void setFields(PropertyNameFilter filter,
            TypeInferralConfig typeInferralConfig, boolean header, boolean pad,
            boolean insertDefaults, boolean help) {
        setFields(filter, typeInferralConfig, header, pad, insertDefaults,
                help, null);
    }

    /**
     * Set the class generator fields with the given arguments.
     *
     * @param filter filter; may be {@code null}.
     *
     * @param typeInferralConfig type inference configurationl if {@code null},
     * a new default configuration will be created.
     *
     * @param header {@code true} to set global header.
     *
     * @param pad {@code true} to pad.
     *
     * @param insertDefaults {@code true} to insert property defaults.
     *
     * @param help {@code true} to set help (the default), {@code false} for no
     * help.
     *
     * @param version version to set; may be {@code null}.
     */
    private void setFields(PropertyNameFilter filter,
            TypeInferralConfig typeInferralConfig, boolean header, boolean pad,
            boolean insertDefaults, boolean help, String version) {
        generator.setPropertyNameFilter(filter);
        if (typeInferralConfig != null) {
            generator.setTypeInferralConfig(typeInferralConfig);
        } else {
            generator.setTypeInferralConfig(new TypeInferralConfig());
        }
        generator.setHeader(header);
        generator.setPad(pad);
        generator.setInsertDefault(insertDefaults);
        generator.setHelp(help);
        generator.setPropertyVersion(version);
    }

    /**
     * Test of getPropertyMappings method, of class
     * AbstractConfigurationGenerator.
     */
    @Test
    public void testGenerateConfigurationOverrideLongOptionsUsingBOTH() throws Exception {
        Map<String, String> config = new HashMap<>();
        config.put(GlobalConfiguration.GLOBAL_OPTIONS_OPTS_TYPE, "BOTH");
        setFields(null, null, true, false, false);
        String data = generator.generateConfiguration(
                getBasicPropertyMap(), config);
        String[] lines = data.split(System.lineSeparator());
        boolean defined = isDefined(lines, "global.options.opts-type", "BOTH");
        if (!defined) {
            fail("Expected to find overridden default value for"
                    + " 'global.options.opts-type' but was not present.");
        }
    }

    /**
     *
     */
    @Test
    public void testGenerateConfigurationOverrideLongOptionsUsingANY() throws Exception {
        Map<String, String> config = new HashMap<>();
        config.put(GlobalConfiguration.GLOBAL_OPTIONS_OPTS_TYPE, "ANY");
        setFields(null, null, true, false, false);
        String data = generator.generateConfiguration(
                getBasicPropertyMap(), config);
        String[] lines = data.split(System.lineSeparator());
        boolean defined = isDefined(lines, "global.options.opts-type", "ANY");
        if (!defined) {
            fail("Expected to find overridden default value for"
                    + " 'global.options.opts-type' but was not present.");
        }
    }

    /**
     * Test of getPropertyMappings method, of class
     * AbstractConfigurationGenerator.
     */
    @Test
    public void testGenerateConfigurationOverrideHelpSwitchOpts() throws Exception {
        Map<String, String> config = new HashMap<>();
        config.put(GlobalConfiguration.GLOBAL_HELP_SWITCH_OPTS, "H/RTFM");
        setFields(null, null, true, false, false);
        String data = generator.generateConfiguration(
                getBasicPropertyMap(), config);
        String[] lines = data.split(System.lineSeparator());
        boolean defined = isDefined(lines,
                GlobalConfiguration.GLOBAL_HELP_SWITCH_OPTS, "H/RTFM");
        if (!defined) {
            fail("Expected to find overridden default value for"
                    + " 'global.options.opts-type' but was not present.");
        }
    }

    /**
     * Test of getPropertyMappings method, of class
     * AbstractConfigurationGenerator.
     */
    @Test
    public void testGenerateConfigurationOverrideOpts() throws Exception {
        Map<String, String> config = new HashMap<>();
        config.put("option.foo-bar.opts", "f/foo-bar");
        setFields(null, null, true, false, false);
        String data = generator.generateConfiguration(
                getBasicPropertyMap(), config);
        String[] lines = data.split(System.lineSeparator());
        boolean defined = isDefined(lines, "option.foo-bar.opts", "f/foo-bar");
        if (!defined) {
            fail("Expected to find overridden default value for"
                    + " 'option.foo-bar.opts' but was not present.");
        }
        //more tests needed!
    }

    /**
     * Test of getPropertyMappings method, of class
     * AbstractConfigurationGenerator.
     */
    @Test
    public void testGenerateConfigurationOverride() throws Exception {
        Map<String, String> config = new HashMap<>();
        config.put("option.help.ignoreCliArgs", ClcParser.FALSE);
        setFields(null, null, true, false, false);
        String data = generator.generateConfiguration(
                getBasicPropertyMap(), config);
        String[] lines = data.split(System.lineSeparator());
        boolean defined = isDefined(lines, "option.help.ignoreCliArgs", ClcParser.FALSE);
        if (!defined) {
            fail("Expected to find overridden default value for"
                    + " 'option.foo-bar.opts' but was not present.");
        }
    }

    /**
     * Test of getPropertyMappings method, of class
     * AbstractConfigurationGenerator.
     */
    @Test
    public void testGenerateConfigurationOverrideHasArg() throws Exception {
        Map<String, String> config = new HashMap<>();
        config.put("option.foo-bar.hasArg", ClcParser.TRUE);
        setFields(null, null, true, false, false);
        String data = generator.generateConfiguration(
                getBasicPropertyMap(), config);
        String[] lines = data.split(System.lineSeparator());
        boolean defined = isDefined(lines, "option.foo-bar.hasArg", ClcParser.TRUE);
        if (!defined) {
            fail("Expected to find overridden default value for"
                    + " 'option.foo-bar.hasArg' but was not present.");
        }
    }

    /**
     * Test of getPropertyMappings method, of class
     * AbstractConfigurationGenerator.
     */
    @Test
    public void testGenerateConfigurationOverrideArgValue() throws Exception {
        Map<String, String> config = new HashMap<>();
        config.put("option.foo-bar.argName", "abc");
        setFields(null, null, true, false, false);
        String data = generator.generateConfiguration(
                getBasicPropertyMap(), config);
        String[] lines = data.split(System.lineSeparator());
        boolean defined = isDefined(lines, "option.foo-bar.argName", "abc");
        if (!defined) {
            fail("Expected to find overridden default value for"
                    + " 'option.foo-bar.argName' but was not present.");
        }
    }

    /**
     * Test of getPropertyMappings method, of class
     * AbstractConfigurationGenerator.
     */
    @Test
    public void testGenerateConfigurationOverrideHasArgThrowsException() throws Exception {
        Map<String, String> config = new HashMap<>();
        config.put("option.foo-bar.hasArg", ClcParser.FALSE);
        try {
            setFields(null, null, true, false, false);
            generator.generateConfiguration(
                    getBasicPropertyMap(), config);
            fail("Expected an exception");
        } catch (ClcException ex) {
            assertEquals(ex.getMessage(), "Configuration"
                    + " option.foo-bar.hasArg can only be 'true', use type"
                    + " inference to override false ss unary switches.");
        }
    }

    /**
     * Test that when parsing a property as false with type inference
     * configuration specified as using false for unary switches, the
     * configuration contains {@code hasArg} as {@code false}.
     */
    @Test
    public void testGenerateConfigurationOverrideFalseAsUnarySwitch() throws Exception {
        Map<String, String> config = new HashMap<>();
        config.put("option.foo-bar.hasArg", ClcParser.FALSE);
        TypeInferralConfig typeConfig = new TypeInferralConfigBuilder()
                .withFalseAsUnarySwitch().build();
        setFields(null, typeConfig, false, false, false);
        String data = generator.generateConfiguration(
                getMultiplePropertiesMap(), config);
        String[] lines = data.split(System.lineSeparator());
        assertTrue(isDefined(lines, "option.verbose.hasArg", ClcParser.FALSE));
    }

    /**
     * Test of getPropertyMappings method, of class
     * AbstractConfigurationGenerator.
     */
    @Test
    public void testGenerateConfigurationOverrideDescription() throws Exception {
        Map<String, String> config = new HashMap<>();
        config.put("option.foo-bar.description", "foo has no bar");
        setFields(null, null, true, false, false);
        String data = generator.generateConfiguration(
                getBasicPropertyMap(), config);
        String[] lines = data.split(System.lineSeparator());
        boolean defined = false;
        for (String line : lines) {
            if ("option.foo-bar.description = foo has no bar".equals(line)) {
                defined = true;
                break;
            }
        }
        if (!defined) {
            fail("Expected to find overridden default value for"
                    + " 'option.foo-bar.description' but was not present.");
        }
    }

    /**
     * Test of getPropertyMappings method, of class
     * AbstractConfigurationGenerator.
     */
    @Test
    public void testGenerateConfigurationOverrideHelpCommandName() throws Exception {
        Map<String, String> config = new HashMap<>();
        config.put(GlobalConfiguration.GLOBAL_HELP_COMMAND_USAGE, "program-foo");
        setFields(null, null, true, false, false);
        String data = generator.generateConfiguration(
                getBasicPropertyMap(), config);
        String[] lines = data.split(System.lineSeparator());
        boolean defined = isDefined(lines, GlobalConfiguration.GLOBAL_HELP_COMMAND_USAGE, "program-foo");
        if (!defined) {
            fail("Expected to find overridden default value for '"
                    + GlobalConfiguration.GLOBAL_HELP_COMMAND_USAGE + "' but was not present.");
        }
    }

    /**
     * Test of getPropertyMappings method, of class
     * AbstractConfigurationGenerator.
     */
    @Test
    public void testGenerateConfigurationOverrideHelpCommandHeader() throws Exception {
        Map<String, String> config = new HashMap<>();
        config.put(GlobalConfiguration.GLOBAL_HELP_COMMAND_HEADER,
                "Important header information");
        setFields(null, null, true, false, false);
        String data = generator.generateConfiguration(
                getBasicPropertyMap(), config);
        String[] lines = data.split(System.lineSeparator());
        boolean defined = isDefined(lines, GlobalConfiguration.GLOBAL_HELP_COMMAND_HEADER,
                "Important header information");
        if (!defined) {
            fail("Expected to find overridden default value for '"
                    + GlobalConfiguration.GLOBAL_HELP_COMMAND_HEADER
                    + "' but was not present.");
        }
    }

    /**
     * Test of getPropertyMappings method, of class
     * AbstractConfigurationGenerator.
     */
    @Test
    public void testGenerateConfigurationOverrideHelpCommandFooter() throws Exception {
        Map<String, String> config = new HashMap<>();
        config.put(GlobalConfiguration.GLOBAL_HELP_COMMAND_FOOTER,
                "Important footer information");
        setFields(null, null, true, false, false);
        String data = generator.generateConfiguration(
                getBasicPropertyMap(), config);
        String[] lines = data.split(System.lineSeparator());
        boolean defined = isDefined(lines, GlobalConfiguration.GLOBAL_HELP_COMMAND_FOOTER,
                "Important footer information");
        if (!defined) {
            fail("Expected to find overridden default value for '"
                    + GlobalConfiguration.GLOBAL_HELP_COMMAND_FOOTER
                    + "' but was not present.");
        }
    }

    /**
     * Test of getPropertyMappings method, of class
     * AbstractConfigurationGenerator.
     */
    @Test
    public void testGenerateConfigurationOverrideHelpFormatterDeprecated() throws Exception {
        Map<String, String> config = new HashMap<>();
        config.put(GlobalConfiguration.GLOBAL_HELP_DEPRECATED,
                ClcParser.FALSE);
        setFields(null, null, true, false, false);
        String data = generator.generateConfiguration(
                getBasicPropertyMap(), config);
        String[] lines = data.split(System.lineSeparator());
        boolean defined = isDefined(lines, GlobalConfiguration.GLOBAL_HELP_DEPRECATED,
                ClcParser.FALSE);
        if (!defined) {
            fail("Expected to find overridden default value for '"
                    + GlobalConfiguration.GLOBAL_HELP_DEPRECATED
                    + "' but was not present.");
        }
    }

    /**
     * Test of getPropertyMappings method, of class
     * AbstractConfigurationGenerator.
     */
    @Test
    public void testGenerateConfigurationOverrideHelpAutoUsage() throws Exception {
        Map<String, String> config = new HashMap<>();
        config.put(GlobalConfiguration.GLOBAL_HELP_AUTO_USAGE,
                ClcParser.TRUE);
        setFields(null, null, true, false, false);
        String data = generator.generateConfiguration(
                getBasicPropertyMap(), config);
        String[] lines = data.split(System.lineSeparator());
        boolean defined = isDefined(lines, GlobalConfiguration.GLOBAL_HELP_AUTO_USAGE,
                ClcParser.TRUE);
        if (!defined) {
            fail("Expected to find overridden default value for '"
                    + GlobalConfiguration.GLOBAL_HELP_AUTO_USAGE
                    + "' but was not present.");
        }
    }

    /**
     * Test of getPropertyMappings method, of class
     * AbstractConfigurationGenerator.
     */
    @Test
    public void testGenerateConfigurationOverrideHelpColumnSpacing() throws Exception {
        Map<String, String> config = new HashMap<>();
        config.put(GlobalConfiguration.GLOBAL_HELP_FORMAT_COLUMN_SPACING,
                "1");
        setFields(null, null, true, false, false);
        String data = generator.generateConfiguration(
                getBasicPropertyMap(), config);
        String[] lines = data.split(System.lineSeparator());
        boolean defined = isDefined(lines, GlobalConfiguration.GLOBAL_HELP_FORMAT_COLUMN_SPACING,
                "1");
        if (!defined) {
            fail("Expected to find overridden default value for '"
                    + GlobalConfiguration.GLOBAL_HELP_FORMAT_COLUMN_SPACING
                    + "' but was not present.");
        }
    }

    /**
     * Test of getPropertyMappings method, of class
     * AbstractConfigurationGenerator.
     */
    @Test
    public void testGenerateConfigurationOverrideHelpFormatLeftPad() throws Exception {
        Map<String, String> config = new HashMap<>();
        config.put(GlobalConfiguration.GLOBAL_HELP_FORMAT_LEFT_PAD,
                "1");
        setFields(null, null, true, false, false);
        String data = generator.generateConfiguration(
                getBasicPropertyMap(), config);
        String[] lines = data.split(System.lineSeparator());
        boolean defined = isDefined(lines, GlobalConfiguration.GLOBAL_HELP_FORMAT_LEFT_PAD,
                "1");
        if (!defined) {
            fail("Expected to find overridden default value for '"
                    + GlobalConfiguration.GLOBAL_HELP_FORMAT_LEFT_PAD
                    + "' but was not present.");
        }
    }

    /**
     * Test of getPropertyMappings method, of class
     * AbstractConfigurationGenerator.
     */
    @Test
    public void testGenerateConfigurationOverrideHelpFormatWidth() throws Exception {
        Map<String, String> config = new HashMap<>();
        config.put(GlobalConfiguration.GLOBAL_HELP_FORMAT_WIDTH,
                "100");
        setFields(null, null, true, false, false);
        String data = generator.generateConfiguration(
                getBasicPropertyMap(), config);
        String[] lines = data.split(System.lineSeparator());
        boolean defined = isDefined(lines, GlobalConfiguration.GLOBAL_HELP_FORMAT_WIDTH,
                "100");
        if (!defined) {
            fail("Expected to find overridden default value for '"
                    + GlobalConfiguration.GLOBAL_HELP_FORMAT_WIDTH
                    + "' but was not present.");
        }
    }

    /**
     * Test of getPropertyMappings method, of class
     * AbstractConfigurationGenerator.
     */
    @Test
    public void testGenerateConfigurationOverrideHelpFormatWidthFromEnv() throws Exception {
        Map<String, String> config = new HashMap<>();
        config.put(GlobalConfiguration.GLOBAL_HELP_FORMAT_WIDTH_FROM_ENV,
                ClcParser.TRUE);
        setFields(null, null, true, false, false);
        String data = generator.generateConfiguration(
                getBasicPropertyMap(), config);
        String[] lines = data.split(System.lineSeparator());
        boolean defined = isDefined(lines, GlobalConfiguration.GLOBAL_HELP_FORMAT_WIDTH_FROM_ENV,
                ClcParser.TRUE);
        if (!defined) {
            fail("Expected to find overridden default value for '"
                    + GlobalConfiguration.GLOBAL_HELP_FORMAT_WIDTH_FROM_ENV
                    + "' but was not present.");
        }
    }

    /**
     * Test of getPropertyMappings method, of class
     * AbstractConfigurationGenerator.
     */
    @Test
    public void testGenerateConfigurationOverrideHelpOptionName() throws Exception {
        Map<String, String> config = new HashMap<>();
        config.put(GlobalConfiguration.GLOBAL_HELP_CONFIG_NAME, "get-some-help");
        config.put("option.get-some-help.opts", "get-some-help");
        config.put("option.get-some-help.description", "This is what you want, this is what you get");
        setFields(null, null, true, false, false);
        String data = generator.generateConfiguration(
                getBasicPropertyMap(), config);
        String[] lines = data.split(System.lineSeparator());
        boolean defined = isDefined(lines, GlobalConfiguration.GLOBAL_HELP_CONFIG_NAME, "get-some-help");
        if (!defined) {
            fail("Expected to find overridden default value for '"
                    + GlobalConfiguration.GLOBAL_HELP_CONFIG_NAME + "' but was not present.");
        }
    }

    /**
     * Test of getPropertyMappings method, of class
     * AbstractConfigurationGenerator.
     */
    @Test
    public void testGenerateConfigurationOverrideHelpOptions() throws Exception {
        Map<String, String> config = new HashMap<>();
        config.put(GlobalConfiguration.GLOBAL_HELP_CONFIG_NAME, "get-some-help");
        config.put("option.get-some-help.opts", "get-some-help");
        config.put("option.get-some-help.description",
                "This is what you want, this is what you get");
        setFields(null, null, true, false, false);
        String data = generator.generateConfiguration(
                getBasicPropertyMap(), config);
        String[] lines = data.split(System.lineSeparator());
        boolean defined = isDefined(lines, "option.get-some-help.opts", "get-some-help");
        if (!defined) {
            fail("Expected to find overridden default value for"
                    + " 'option.get-some-help.opts' but was not present.");
        }
    }

    /**
     * Test that default help configuration generation can be disabled; this
     * results in no global help configuration being defined and no option
     * configurations for help being defined.
     */
    @Test
    public void testGenerateConfigurationNoHelp() throws Exception {
        Map<String, String> config = new HashMap<>();
        config.put("foo", "bar");
        setFields(null, null, true, false, false, false);
        String data = generator.generateConfiguration(
                getBasicPropertyMap(), config);
        String[] lines = data.split(System.lineSeparator());
        for (String line : lines) {
            if (line.startsWith("global.help")) {
                fail("Error: global help must not be defined: " + line);
            } else if (line.startsWith("option.help.")) {
                fail("Error: help configuration must not be defined: " + line);
            }
        }
    }

    /**
     * Test of getPropertyMappings method, of class
     * AbstractConfigurationGenerator.
     */
    @Test
    public void testGenerateConfigurationOverrideHelpOptionsThrowsException() throws Exception {
        Map<String, String> config = new HashMap<>();
        config.put(GlobalConfiguration.GLOBAL_HELP_CONFIG_NAME, "get-some-help");
        config.put("option.get-some-help-x.opts", "get-some-help");
        try {
            setFields(null, null, true, false, false);
            generator.generateConfiguration(
                    getBasicPropertyMap(), config);
            fail("Expected an exception");
        } catch (ClcException ex) {
            assertEquals(ex.getMessage(),
                    "No definition for option.get-some-help.opts");
        }
    }

    /**
     * Test of getPropertyMappings method, of class
     * AbstractConfigurationGenerator.
     */
    @Test
    public void testGenerateConfigurationOverrideHelpDescriptionThrowsException() throws Exception {
        Map<String, String> config = new HashMap<>();
        config.put(GlobalConfiguration.GLOBAL_HELP_CONFIG_NAME, "get-some-help");
        config.put("option.get-some-help.opts", "get-some-help");
        config.put("option.get-some-help-x.descripton", "Complex description here");
        try {
            setFields(null, null, true, false, false);
            generator.generateConfiguration(
                    getBasicPropertyMap(), config);
            fail("Expected an exception");
        } catch (ClcException ex) {
            assertEquals(ex.getMessage(),
                    "No definition for option.get-some-help.description");
        }
    }

    /**
     * Test of getPropertyMappings method, of class
     * AbstractConfigurationGenerator.
     */
    @Test
    public void testGenerateConfigurationOverrideHelpDescription() throws Exception {
        Map<String, String> config = new HashMap<>();
        config.put(GlobalConfiguration.GLOBAL_HELP_CONFIG_NAME, "get-some-help");
        config.put("option.get-some-help.opts", "get-some-help");
        config.put("option.get-some-help.description",
                "This is what you want, this is what you get");
        setFields(null, null, true, false, false);
        String data = generator.generateConfiguration(
                getBasicPropertyMap(), config);
        String[] lines = data.split(System.lineSeparator());
        boolean defined = isDefined(lines, "option.get-some-help.description",
                "This is what you want, this is what you get");
        if (!defined) {
            fail("Expected to find overridden default value for"
                    + " 'option.get-some-help.description' but was not present.");
        }
    }

    /**
     * Test of getPropertyMappings method, of class
     * AbstractConfigurationGenerator.
     */
    @Test
    public void testGenerateConfigurationOverrideDefaultThrowsException() throws Exception {
        Map<String, String> config = new HashMap<>();
        config.put("option.foo-bar.default", "123");
        try {
            setFields(null, null, true, false, false);
            generator.generateConfiguration(
                    getBasicPropertyMap(), config);
            fail("Expected an exception");
        } catch (ClcException ex) {
            assertEquals(ex.getMessage(), "Configuration cannot contain"
                    + " a 'default' value.");
        }
    }

    /**
     * Test of getPropertyMappings method, of class
     * AbstractConfigurationGenerator.
     */
    @Test
    public void testGenerateConfigurationWithIncludes() throws Exception {
        Map<String, String> config = new HashMap<>();
        PropertyNameFilter filter = PropertiesTestHelper.createPropertyNameFilter(".*port.*", true);
        setFields(filter, null, true, false, false);
        String data = generator.generateConfiguration(
                getMultiplePropertiesMap(), config);
        String[] lines = data.split(System.lineSeparator());
        Set<String> results = new HashSet<>();
        for (String line : lines) {
            if (line.startsWith(ClcParser.OPTION)) {
                results.add(line);
            }
        }
        assertTrue(results.contains("option.host-port.opts = host-port"));
        assertTrue(results.contains("option.reports.opts = reports"));
        assertFalse(results.contains("option.host-name.opts = host-name"));
        assertFalse(results.contains("option.verbose.opts = verbose"));
        assertFalse(results.contains("option.inet-verbose.opts = inet-verbose"));
    }

    /**
     * Test of getPropertyMappings method, of class
     * AbstractConfigurationGenerator.
     */
    @Test
    public void testGenerateConfigurationWithExcludes() throws Exception {
        Map<String, String> config = new HashMap<>();
        PropertyNameFilter filter = PropertiesTestHelper.createPropertyNameFilter(".*port.*", false);
        setFields(filter, null, true, false, false);
        String data = generator.generateConfiguration(
                getMultiplePropertiesMap(), config);
        String[] lines = data.split(System.lineSeparator());
        Set<String> results = new HashSet<>();
        for (String line : lines) {
            if (line.startsWith(ClcParser.OPTION)) {
                results.add(line);
            }
        }
        assertTrue(results.contains("option.host-name.opts = host-name"));
        assertTrue(results.contains("option.verbose.opts = verbose"));
        assertTrue(results.contains("option.inet-verbose.opts = inet-verbose"));
        assertFalse(results.contains("option.host-port.opts = host-port"));
        assertFalse(results.contains("option.reports.opts = reports"));
    }

    /**
     * Test of getPropertyMappings method, of class
     * AbstractConfigurationGenerator.
     */
    @Test
    public void testGenerateConfigurationWithValueTypes() throws Exception {
        Map<String, String> config = new HashMap<>();
        TypeInferralConfig typeInferralConfig = new TypeInferralConfigBuilder()
                .withInferTypes().build();
        setFields(null, typeInferralConfig, true, false, false);
        String data = generator.generateConfiguration(
                PropertiesTestHelper.getMultipleValueTypePropertiesMap(), config);
        String[] lines = data.split(System.lineSeparator());
        Set<String> results = new HashSet<>();
        for (String line : lines) {
            if (line.startsWith(ClcParser.OPTION)) {
                results.add(line);
            }
        }
        ValueType valueType = (ValueType) generator.propertyValueTypes.get("host-port");
        assertEquals(8080, valueType.getValue("8080"));
        valueType = (ValueType) generator.propertyValueTypes.get("delay");
        assertEquals(4.5f, valueType.getValue("4.5"));
        valueType = (ValueType) generator.propertyValueTypes.get("reports");
        assertEquals(true, valueType.getValue(ClcParser.TRUE));
        valueType = (ValueType) generator.propertyValueTypes.get("failover");
        assertEquals(false, valueType.getValue(ClcParser.FALSE));
    }

    /**
     * Test of getPropertyMappings method, of class
     * AbstractConfigurationGenerator.
     */
    @Test
    public void testGenerateConfigurationWithEmptyFilter() throws Exception {
        Map<String, String> config = new HashMap<>();
        PropertyNameFilter filter = PropertiesTestHelper.createPropertyNameFilter("", false);
        setFields(filter, null, true, false, false);
        String data = generator.generateConfiguration(
                getMultiplePropertiesMap(), config);
        String[] lines = data.split(System.lineSeparator());
        Set<String> results = new HashSet<>();
        for (String line : lines) {
            if (line.startsWith(ClcParser.OPTION)) {
                results.add(line);
            }
        }
        assertTrue(results.contains("option.host-name.opts = host-name"));
        assertTrue(results.contains("option.verbose.opts = verbose"));
        assertTrue(results.contains("option.inet-verbose.opts = inet-verbose"));
        assertTrue(results.contains("option.host-port.opts = host-port"));
        assertTrue(results.contains("option.reports.opts = reports"));
    }

    /**
     * Create a filter that excludes everything causing an exception to be
     * thrown.
     */
    @Test
    public void testGenerateConfigurationWithBadFilter() throws Exception {
        Map<String, String> config = new HashMap<>();
        PropertyNameFilter filter = PropertiesTestHelper.createPropertyNameFilter(".*", false);
        try {
            setFields(filter, null, true, false, false);
            generator.generateConfiguration(
                    getMultiplePropertiesMap(), config);
            fail("Expected an exception");
        } catch (ClcException ex) {
            assertEquals(ex.getMessage(), "Configuration not generated -"
                    + " bad filter or no properties?");
        }
    }

    /**
     * Test of getPropertyMappings method, of class
     * AbstractConfigurationGenerator.
     */
    @Test
    public void testGenerateConfigurationWithBadRegex() throws Exception {
        Map<String, String> config = new HashMap<>();
        PropertyNameFilter filter = PropertiesTestHelper.createPropertyNameFilter("[a-z*", false);
        try {
            setFields(filter, null, true, false, false);
            generator.generateConfiguration(
                    getMultiplePropertiesMap(), config);
            fail("Expected an exception");
        } catch (ClcException ex) {
            assertEquals(ex.getMessage(), "Bad regular expression: [a-z*");
        }
    }

    /**
     * Test that when defaults are requested in the generated configuration data
     * that the defaults have been set for the property values.
     */
    @Test
    public void testGenerateConfigurationWithInsertDefault() throws Exception {
        Map<String, String> config = new HashMap<>();
        TypeInferralConfig typeInferralConfig = new TypeInferralConfigBuilder()
                .withInferTypes().build();
        setFields(null, typeInferralConfig, true, false, true);
        String data = generator.generateConfiguration(
                PropertiesTestHelper.getMultipleValueTypePropertiesMap(), config);
        String[] lines = data.split(System.lineSeparator());
        Set<String> results = new HashSet<>();
        for (String line : lines) {
            if (line.startsWith(ClcParser.OPTION)) {
                results.add(line);
            }
        }
        PropertiesTestHelper.hasConfigDefault(results, "host-name", "localhost");
        PropertiesTestHelper.hasConfigDefault(results, "host-port", "8080");
        PropertiesTestHelper.hasConfigDefault(results, "delay", "4.5");
        PropertiesTestHelper.hasConfigDefault(results, "reports", ClcParser.TRUE);
        PropertiesTestHelper.hasConfigDefault(results, "failover", ClcParser.FALSE);
    }

    /**
     * Test that when inserting defaults that no default is added when the
     * property value is the empty string.
     */
    @Test
    public void testGenerateConfigurationNoInsertDefaultsForEmptyString() throws Exception {
        Map<String, String> config = new HashMap<>();
        Map<String, String> props = new HashMap<>();
        props.put("foo", "");
        setFields(null, null, false, false, true);
        String data = generator.generateConfiguration(props, config);
        String[] lines = data.split(System.lineSeparator());
        for (String line : lines) {
            String expected = "option.foo.default";
            if (expected.startsWith(line)) {
                fail(line + " is present but should not have been generated.");
            }
        }
    }

    /**
     * Test that when inserting defaults that no default is added when the the
     * configuration overrides is the empty string.
     */
    @Test
    public void testGenerateConfigurationConfigBasedDefeaultNoInsertDefaultsForEmptyString() throws Exception {
        Map<String, String> config = new HashMap<>();
        config.put("option.foo.default", "");
        Map<String, String> props = new HashMap<>();
        props.put("foo", "");
        setFields(null, null, false, false, true);
        String data = generator.generateConfiguration(props, config);
        String[] lines = data.split(System.lineSeparator());
        for (String line : lines) {
            String expected = "option.foo.default";
            if (expected.startsWith(line)) {
                fail(line + " is present but should not have been generated.");
            }
        }
    }

    /**
     * Test that when inserting defaults that a commented-out section is
     * generated for {@code ignoreCliArgs} for the given option.
     */
    @Test
    public void testGenerateConfigurationConfigPadIgnoreCliArgsAdded() throws Exception {
        Map<String, String> config = new HashMap<>();
        Map<String, String> props = new HashMap<>();
        props.put("foo", "bar");
        setFields(null, null, false, true, false);
        String data = generator.generateConfiguration(props, config);
        String[] lines = data.split(System.lineSeparator());
        boolean defined = false;
        String expected = "# option.foo.ignoreCliArgs = false";
        for (String line : lines) {
            if (expected.contains(line)) {
                defined = true;
                break;
            }
        }
        if (!defined) {
            fail("Expected to find " + expected + " in the generated content.");
        }
    }

    /**
     * Test that when inserting defaults that a commented-out section is not
     * generated for {@code ignoreCliArgs} for the given option.
     */
    @Test
    public void testGenerateConfigurationConfigPadIgnoreCliArgsAddedWhenConfigDefined() throws Exception {
        Map<String, String> config = new HashMap<>();
        config.put("option.foo.ignoreCliArgs", ClcParser.FALSE);
        Map<String, String> props = new HashMap<>();
        props.put("foo", "bar");
        setFields(null, null, false, true, false);
        String data = generator.generateConfiguration(props, config);
        String[] lines = data.split(System.lineSeparator());
        String expected = "# option.foo.ignoreCliArgs = false";
        for (String line : lines) {
            if (expected.equals(line)) {
                fail(expected + " found in generated data but should not have been present.");
            }
        }
    }

    /**
     * Test that when inserting defaults that a commented-out section is
     * generated for {@code argName} for the given option.
     */
    @Test
    public void testGenerateConfigurationConfigPadArgNameAdded() throws Exception {
        Map<String, String> config = new HashMap<>();
        Map<String, String> props = new HashMap<>();
        props.put("foo", "bar");
        setFields(null, null, false, true, false);
        String data = generator.generateConfiguration(props, config);
        String[] lines = data.split(System.lineSeparator());
        boolean defined = false;
        String expected = "# option.foo.argName = argName";
        for (String line : lines) {
            if (expected.contains(line)) {
                defined = true;
                break;
            }
        }
        if (!defined) {
            fail("Expected to find " + expected + " in the generated content.");
        }
    }

    /**
     * Test that when inserting defaults that a commented-out section is not
     * generated for {@code argName} for the given option.
     */
    @Test
    public void testGenerateConfigurationConfigPadArgNameAddedWhenConfigDefined() throws Exception {
        Map<String, String> config = new HashMap<>();
        config.put("option.foo.argName", "arg");
        Map<String, String> props = new HashMap<>();
        props.put("foo", "bar");
        setFields(null, null, false, true, false);
        String data = generator.generateConfiguration(props, config);
        String[] lines = data.split(System.lineSeparator());
        String expected = "# option.foo.argName = arg";
        for (String line : lines) {
            if (expected.equals(line)) {
                fail(expected + " found in generated data but should not have been present.");
            }
        }
    }

    /**
     * Test that when inserting defaults that a commented-out section is
     * generated for {@code type} for the given option.
     */
    @Test
    public void testGenerateConfigurationConfigPadTypeAdded() throws Exception {
        Map<String, String> config = new HashMap<>();
        Map<String, String> props = new HashMap<>();
        props.put("foo", "bar");
        setFields(null, null, false, true, false);
        String data = generator.generateConfiguration(props, config);
        String[] lines = data.split(System.lineSeparator());
        boolean defined = false;
        String expected = "# option.foo.type = type";
        for (String line : lines) {
            if (expected.contains(line)) {
                defined = true;
                break;
            }
        }
        if (!defined) {
            fail("Expected to find " + expected + " in the generated content.");
        }
    }

    /**
     * Test that when inserting defaults that a commented-out section is not
     * generated for {@code type} for the given option.
     */
    @Test
    public void testGenerateConfigurationConfigPadTypeAddedWhenConfigDefined() throws Exception {
        Map<String, String> config = new HashMap<>();
        config.put("option.foo.type", "int");
        Map<String, String> props = new HashMap<>();
        props.put("foo", "bar");
        setFields(null, null, false, true, false);
        String data = generator.generateConfiguration(props, config);
        String[] lines = data.split(System.lineSeparator());
        String expected = "# option.foo.type = type";
        for (String line : lines) {
            if (expected.equals(line)) {
                fail(expected + " found in generated data but should not have been present.");
            }
        }
    }

    /**
     * Test that when inserting defaults that a commented-out section is
     * generated for {@code properties} for the given option.
     */
    @Test
    public void testGenerateConfigurationConfigPadPropertiesAdded() throws Exception {
        Map<String, String> config = new HashMap<>();
        Map<String, String> props = new HashMap<>();
        props.put("foo", "bar");
        setFields(null, null, false, true, false);
        String data = generator.generateConfiguration(props, config);
        String[] lines = data.split(System.lineSeparator());
        boolean defined = false;
        String expected = "# option.foo.properties = p1 = x, p2 = y, p3 = z";
        for (String line : lines) {
            if (expected.contains(line)) {
                defined = true;
                break;
            }
        }
        if (!defined) {
            fail("Expected to find " + expected + " in the generated content.");
        }
    }

    /**
     * Test that when inserting defaults that a commented-out section is not
     * generated for {@code type} for the given option.
     */
    @Test
    public void testGenerateConfigurationConfigPadPropertiesAddedWhenConfigDefined() throws Exception {
        Map<String, String> config = new HashMap<>();
        config.put("option.foo.properties", " p1 = x, p2 = y, p3 = z");
        Map<String, String> props = new HashMap<>();
        props.put("foo", "bar");
        setFields(null, null, false, true, false);
        String data = generator.generateConfiguration(props, config);
        String[] lines = data.split(System.lineSeparator());
        String expected = "# option.foo.properties = p1 = x, p2 = y, p3 = z";
        for (String line : lines) {
            if (expected.equals(line)) {
                fail(expected + " found in generated data but should not have been present.");
            }
        }
    }

    /**
     * Test that when inserting defaults that a commented-out section is
     * generated for {@code default} for the given option.
     */
    @Test
    public void testGenerateConfigurationConfigPadDefaultAdded() throws Exception {
        Map<String, String> config = new HashMap<>();
        Map<String, String> props = new HashMap<>();
        props.put("foo", "bar");
        setFields(null, null, false, true, false);
        String data = generator.generateConfiguration(props, config);
        String[] lines = data.split(System.lineSeparator());
        boolean defined = false;
        String expected = "# option.foo.default = x";
        for (String line : lines) {
            if (expected.contains(line)) {
                defined = true;
                break;
            }
        }
        if (!defined) {
            fail("Expected to find " + expected + " in the generated content.");
        }
    }

    /**
     * Test that when inserting defaults that a commented-out section is not
     * generated for {@code default} for the given option.
     */
    @Test
    public void testGenerateConfigurationConfigPadDefaultAddedWhenConfigDefined() throws Exception {
        Map<String, String> config = new HashMap<>();
        config.put("option.foo.default", "x");
        Map<String, String> props = new HashMap<>();
        props.put("foo", "bar");
        setFields(null, null, false, true, true);
        String data = generator.generateConfiguration(props, config);
        String[] lines = data.split(System.lineSeparator());
        String expected = "# option.foo.default = x";
        for (String line : lines) {
            if (expected.equals(line)) {
                fail(expected + " found in generated data but should not have been present.");
            }
        }
    }

    /**
     * Test that when overriding global version name, if it is different from
     * the defined version, an exception is thrown.
     */
    @Test
    public void testGenerateConfigurationConfigVersionOverrideGlobalNameThrowsException() throws Exception {
        Map<String, String> config = new HashMap<>();
        config.put("global.version.name", "version-different");
        Map<String, String> props = new HashMap<>();
        props.put("foo", "bar");
        props.put("version", "1.2.3");
        setFields(null, null, true, true, true,
                false, "version");
        try {
            generator.generateConfiguration(props, config);
            fail("Expected an exception");
        } catch (ClcException ex) {
            assertEquals("Cannot override "
                    + GlobalConfiguration.GLOBAL_VERSION_OPTION_NAME
                    + ", it is defined already by the property 'version'",
                    ex.getMessage());
        }
    }

    /**
     * Test that version options can be overridden using
     * {@link GlobalConfiguration#GLOBAL_VERSION_SWITCH_OPTS}.
     */
    @Test
    public void testGenerateConfigurationConfigVersionOverrideGlobalVersionOpts() throws Exception {
        Map<String, String> config = new HashMap<>();
        config.put("global.version.switch.opts", "V / version");
        Map<String, String> props = new HashMap<>();
        props.put("foo", "bar");
        props.put("version", "1.2.3");
        setFields(null, null, true, true, true,
                false, "version");

        String data = generator.generateConfiguration(props, config);
        String[] lines = data.split(System.lineSeparator());
        String expected = "global.version.switch.opts = V / version";
        boolean found = false;
        for (String line : lines) {
            if (expected.equals(line)) {
                found = true;
                break;
            }
        }
        if (!found) {
            fail("Expected to find 'global.version.switch.opts = V / version-different'"
                    + " in the generated configuration but it was not present.");
        }
    }

    /**
     * Test that when version options can be overridden using
     * {@link GlobalConfiguration#GLOBAL_VERSION_SWITCH_OPTS} an error is
     * produced if the long version name is not the same as the property name.
     */
    @Test
    public void testGenerateConfigurationConfigVersionOverrideGlobalVersionOptsErrorWhenLongOptionNotMatches() throws Exception {
        Map<String, String> config = new HashMap<>();
        config.put("global.version.switch.opts", "V / version-info");
        Map<String, String> props = new HashMap<>();
        props.put("foo", "bar");
        props.put("version", "1.2.3");
        setFields(null, null, true, true, true,
                false, "version");

        try {
            generator.generateConfiguration(props, config);
        } catch (ClcException ex) {
            assertEquals("Long option 'version-info' is not the same as"
                    + " property-defined version 'version'; only the short"
                    + " options can be overridden (if present).",
                    ex.getMessage());
        }
    }

    /**
     * Test that when version options can be overridden using
     * {@link GlobalConfiguration#GLOBAL_VERSION_SWITCH_OPTS} no error is
     * produced when including only a short option (and that the short option is
     * present in the generated output).
     */
    @Test
    public void testGenerateConfigurationConfigVersionOverrideGlobalVersionOptsDoesNotBreak() throws Exception {
        Map<String, String> config = new HashMap<>();
        config.put("global.version.switch.opts", "V");
        Map<String, String> props = new HashMap<>();
        props.put("foo", "bar");
        props.put("version", "1.2.3");
        setFields(null, null, true, true, true,
                false, "version");

        String data = generator.generateConfiguration(props, config);
        String[] lines = data.split(System.lineSeparator());
        String expected = "global.version.switch.opts = V";
        boolean found = false;
        for (String line : lines) {
            if (expected.equals(line)) {
                found = true;
                break;
            }
        }
        if (!found) {
            fail("Expected to find 'option.version.switch.opts = Get version information'"
                    + " in the generated configuration but it was not present.");
        }
    }

    /**
     * Test that when using {@link OptionsTypeEnum#SHORT} is specified the
     * options are set to {@code v} (for short) and {@code version} (for long)
     * options.
     */
    @Test
    public void testGenerateConfigurationConfigVersionOverrideGlobalVersionShortOnly() throws Exception {
        Map<String, String> config = new HashMap<>();
        config.put(GlobalConfiguration.GLOBAL_OPTIONS_OPTS_TYPE,
                OptionsTypeEnum.SHORT.getType());
        Map<String, String> props = new HashMap<>();
        props.put("foo", "bar");
        props.put("version", "1.2.3");
        setFields(null, null, true, true, true,
                false, "version");

        String data = generator.generateConfiguration(props, config);
        String[] lines = data.split(System.lineSeparator());
        String expected = "global.version.switch.opts = v";
        boolean found = false;
        for (String line : lines) {
            if (expected.equals(line)) {
                found = true;
                break;
            }
        }
        if (!found) {
            fail("Expected to find 'option.version.switch.opts = V'"
                    + " in the generated configuration but it was not present.");
        }
    }

    /**
     * Test that when using {@link OptionsTypeEnum#BOTH} is specified the
     * options are set to {@code v} (for short) and {@code version} (for long)
     * options.
     */
    @Test
    public void testGenerateConfigurationConfigVersionOverrideGlobalVersionBothShortAndLong() throws Exception {
        Map<String, String> config = new HashMap<>();
        config.put(GlobalConfiguration.GLOBAL_OPTIONS_OPTS_TYPE,
                OptionsTypeEnum.BOTH.getType());
        Map<String, String> props = new HashMap<>();
        props.put("foo", "bar");
        props.put("version", "1.2.3");
        setFields(null, null, true, true, true,
                false, "version");

        String data = generator.generateConfiguration(props, config);
        String[] lines = data.split(System.lineSeparator());
        String expected = "global.version.switch.opts = v/version";
        boolean found = false;
        for (String line : lines) {
            if (expected.equals(line)) {
                found = true;
                break;
            }
        }
        if (!found) {
            fail("Expected to find 'option.version.switch.opts = version'"
                    + " in the generated configuration but it was not present.");
        }
    }

    /**
     * Test that when using {@link OptionsTypeEnum#ANY} is specified the options
     * are set to {@code v} (for short) and {@code version} (for long) options.
     */
    @Test
    public void testGenerateConfigurationConfigVersionOverrideGlobalVersionAnyShortAndLong() throws Exception {
        Map<String, String> config = new HashMap<>();
        config.put(GlobalConfiguration.GLOBAL_OPTIONS_OPTS_TYPE, 
                OptionsTypeEnum.ANY.getType());
        Map<String, String> props = new HashMap<>();
        props.put("foo", "bar");
        props.put("version", "1.2.3");
        setFields(null, null, true, false, true,
                false, "version");

        String data = generator.generateConfiguration(props, config);
        String[] lines = data.split(System.lineSeparator());
        String expected = "global.version.switch.opts = v/version";
        boolean found = false;
        for (String line : lines) {
            if (expected.equals(line)) {
                found = true;
                break;
            }
        }
        if (!found) {
            fail("Expected to find 'option.version.switch.opts = V'"
                    + " in the generated configuration but it was not present.");
        }
    }

    /**
     * Test that overriding version options throws an exception (API callers
     * should override the global version).
     */
    @Test
    public void testGenerateConfigurationConfigVersionOverrideVersionOptsThrowsException() throws Exception {
        Map<String, String> config = new HashMap<>();
        config.put("option.version.opts", "V");
        Map<String, String> props = new HashMap<>();
        props.put("foo", "bar");
        props.put("version", "1.2.3");
        setFields(null, null, true, true, true,
                false, "version");

        try {
            generator.generateConfiguration(props, config);
            fail("Expected an exception");
        } catch (ClcException ex) {
            assertEquals(ex.getMessage(), "Cannot override"
                    + " 'option.version.opts'; override"
                    + " 'global.version.switch.opts' instead.");
        }
    }

    /**
     * Test that version description can be overridden.
     */
    @Test
    public void testGenerateConfigurationConfigVersionOverrideDescription() throws Exception {
        Map<String, String> config = new HashMap<>();
        config.put("option.version.description", "some other kind of description");
        Map<String, String> props = new HashMap<>();
        props.put("foo", "bar");
        props.put("version", "1.2.3");
        setFields(null, null, true, true, true,
                false, "version");

        String data = generator.generateConfiguration(props, config);
        String[] lines = data.split(System.lineSeparator());
        String expected = "option.version.description = some other kind of description";
        boolean found = false;
        for (String line : lines) {
            if (expected.equals(line)) {
                found = true;
                break;
            }
        }
        if (!found) {
            fail("Expected to find 'option.version.description = some other kind of description'"
                    + " in the generated configuration but it was not present.");
        }
    }

    /**
     * Test that ignoreCliArgs can be overridden.
     */
    @Test
    public void testGenerateConfigurationConfigVersionOverrideIgnoreCliArgs() throws Exception {
        Map<String, String> config = new HashMap<>();
        config.put("option.version.ignoreCliArgs", "false");
        Map<String, String> props = new HashMap<>();
        props.put("foo", "bar");
        props.put("version", "1.2.3");
        setFields(null, null, true, true, true,
                false, "version");

        String data = generator.generateConfiguration(props, config);
        String[] lines = data.split(System.lineSeparator());
        String expected = "option.version.ignoreCliArgs = false";
        boolean found = false;
        for (String line : lines) {
            if (expected.equals(line)) {
                found = true;
                break;
            }
        }
        if (!found) {
            fail("Expected to find 'option.version.ignoreCliArgs = false'"
                    + " in the generated configuration but it was not present.");
        }
    }

    /**
     * Get a basic property map for testing.
     *
     * @return non-{@code null} property map.
     */
    private Map<String, String> getBasicPropertyMap() throws Exception {
        Map<String, String> map = new HashMap<>();
        map.put("foo-bar", "bar");
        return map;
    }

    /**
     * Get a more complex property map for testing.
     *
     * @return non-{@code null} property map.
     */
    private Map<String, String> getMultiplePropertiesMap() throws Exception {
        Map<String, String> map = new HashMap<>();
        map.put("host.name", "localhost");
        map.put("host.port", "8080");
        map.put("reports", ClcParser.TRUE);
        map.put("verbose", ClcParser.FALSE);
        map.put("inet.verbose", "");
        return map;
    }

    /**
     * Check to see if any of the lines contain the given key and value
     * separated by the equals symbol.
     *
     * @param lines non-{@code null}, non-empty lines to check.
     *
     * @param key non-{@code null} key to search for.
     *
     * @param value non-{@code null} value to search for.
     *
     * @return {@code true} if any line contains the key and value separated by
     * the equals character; {@code false} otherwise.
     */
    private boolean isDefined(String[] lines, String key, String value) {
        Pattern p = Pattern.compile("^" + key + "\\s*=\\s*" + value + "$");
        boolean defined = false;
        for (String line : lines) {
            Matcher m = p.matcher(line);
            if (m.matches()) {
                defined = true;
            }
        }
        return defined;
    }

}
