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
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;
import org.apache.commons.cli.help.HelpFormatter;
import org.apache.commons.configuration2.Configuration;
import org.apache.commons.lang3.tuple.Pair;
import org.statefive.clic.ClcException;
import org.statefive.clic.ClcParser;
import org.statefive.clic.GlobalConfiguration;
import org.statefive.clic.OptionsTypeEnum;
import static org.statefive.clic.OptionsTypeEnum.ANY;
import static org.statefive.clic.OptionsTypeEnum.BOTH;
import static org.statefive.clic.OptionsTypeEnum.LONG;
import static org.statefive.clic.OptionsTypeEnum.SHORT;
import org.statefive.clic.valuetype.ValueType;
import org.statefive.clic.valuetype.ValueTypeCreationException;
import org.statefive.clic.valuetype.ValueTypeFactory;

/**
 * Base class for generating <i>command line configuration</i> (CLC) format.
 *
 * <p>
 * If no CLC is supplied, defaults for options type (long) and help will be
 * added to the configuration.
 *
 * @author rich
 *
 * @param <P> Properties implementation.
 */
public abstract class AbstractClcGenerator<P> implements ClcGenerator<P> {

    /**
     * Manifest implementation version.
     *
     * @since 1.1
     */
    private static final String MANIFEST_IMPLEMENTATION_VERSION = "${manifest:Implementation-Version}";

    /**
     * Map of converted property names; the key will be the command line switch
     * conversion of the key value read from the property file (without the
     * leading {@code --}), which in turn will be the value of the given key.
     * The value of the map will be the original property name value.
     *
     * <p>
     * Command line switches will have all characters that are not alphanumeric
     * and not a hyphen converted to hyphens.
     *
     * <p>
     * For example, if a property file has a property named
     * {@code server.primary_address} then the key will be
     * {@code server-primary-address} and the value in the map will be
     * {@code server.primary_address}.
     *
     * @see AbstractPropertiesReader#convertToOptionName(java.lang.String)
     */
    protected final Map<String, String> propertyMappings = new HashMap<>();

    /**
     * Map of long names of options (supplied via the command line without any
     * hyphen prefixes) key to configuration name values (the
     * {@code option.<config-name>} values used in the CLC configuration).
     *
     * @since 1.1
     */
    protected final Map<String, String> optsLongMappings = new HashMap<>();

    /**
     * Map of short names of options (supplied via the command line without any
     * hyphen prefixes) key to configuration name values (the
     * {@code option.<config-name>} values used in the CLC configuration).
     *
     * @since 1.1
     */
    protected final Map<String, String> optsShortMappings = new HashMap<>();

    /**
     * Configuration mappings (if supplied).
     */
    protected final Map<String, String> clcMappings = new HashMap<>();

    /**
     * Map of (original) property names to value types - that is, the names of
     * the properties from the original property file, NOT the option
     * configuration names that properties are mapped to.
     */
    protected final Map<String, ValueType> propertyValueTypes = new HashMap<>();

    /**
     * Pad the configuration with commented lines containing all options that
     * have not been included.
     */
    protected boolean pad;

    /**
     * Insert the default value of the property read from underlying properties;
     * only non-empty string values will be included.
     */
    protected boolean insertDefaults;

    /**
     * Generate global header data for the configuration.
     */
    protected boolean header;

    /**
     * Determine if to automate help output; defaults to {@code true}.
     *
     * @since 1.1
     */
    protected boolean help = true;

    /**
     * Treat the named property as the text to use for the application version,
     * if present; otherwise use the manifest implementation version.
     */
    protected String propertyVersion;

    /**
     * Use the supplied configuration to override values in the properties.
     */
    protected Configuration clcOverrides;

    /**
     * Property name filter to include or exclude properties.
     */
    protected PropertyNameFilter propertyNameFilter;

    /**
     * Options type; defaults to {@link OptionsTypeEnum#LONG} unless overridden.
     */
    protected OptionsTypeEnum optionsType;

    /**
     * Used to determine if to attempt to coerce underlying property values to a
     * {@link ValueType}.
     */
    protected TypeInferralConfig typeInferralConfig = new TypeInferralConfig();

    /**
     * {@inheritDoc}
     *
     * @since 1.1
     */
    @Override
    public void setPad(boolean pad) {
        this.pad = pad;
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.1
     */
    @Override
    public void setInsertDefault(boolean insertDefaults) {
        this.insertDefaults = insertDefaults;
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.1
     */
    @Override
    public void setHeader(boolean header) {
        this.header = header;
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.1
     */
    @Override
    public void setHelp(boolean help) {
        this.help = help;
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.1
     */
    @Override
    public void setPropertyVersion(String propertyVersion) {
        this.propertyVersion = propertyVersion;
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.1
     */
    @Override
    public void setClcOverrides(Configuration clcOverrides) {
        this.clcOverrides = clcOverrides;
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.1
     */
    @Override
    public void setPropertyNameFilter(PropertyNameFilter propertyNameFilter) {
        this.propertyNameFilter = propertyNameFilter;
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.1
     */
    @Override
    public void setTypeInferralConfig(TypeInferralConfig typeInferralConfig) {
        this.typeInferralConfig = typeInferralConfig;
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.1
     */
    @Override
    public Map<String, String> getPropertyMappings() {
        return propertyMappings;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Map<String, String> getClcMappings() {
        return clcMappings;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Map<String, ValueType> getPropertyValueTypes() {
        return propertyValueTypes;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getCliOptionName(String configName) {
        String cliOption = (String) this.optsShortMappings.get(configName);
        if (cliOption == null) {
            cliOption = (String) this.optsLongMappings.get(configName);
        }
        return cliOption;
    }

    /**
     * Generate a command line configuration from the given properties.
     *
     * <p>
     * The configuration can be used to override default values of both the
     * default generated global and option configurations.
     *
     * @param properties non-{@code null}, non-empty map of property keys to
     * property values.
     *
     * @param config non-{@code null} command line configuration overrides, used
     * to override default generated values; may be empty.
     *
     * @param propertyFilter filter to appy to either include or exclude given
     * properties from being generated for command line help; may be
     * {@code null}, in which case all properties will be included.
     *
     * @param clcGlobalHeader {@code true} to generate global/top-level CLC
     * (command line configuration) header (including) help data as well as the
     * options configuration; {@code false} to generate only the options
     * configuration.
     *
     * @param typeInferralConfig type inference configuration to use; may be
     * {@code null}.
     *
     * @param pad if {@code true} generate comment-prefixed (hash) entries for
     * all options that have not been used when generating each configuration
     * block.
     *
     * @param insertDefaults Generate a {@link ClcParser#DEFAULT} value based on
     * the read-in property value within the configuration.
     *
     * @return non-{@code null} command line configuration format.
     *
     * @throws ClcException see {@link #generateConfiguration()
     *
     * @deprecated use
     * {@link #generateConfiguration(java.util.Map, java.util.Map)}; deprecated
     * since 1.1.
     */
    protected String generateConfiguration(Map<String, Object> properties,
            Map<String, String> config, PropertyNameFilter propertyFilter,
            boolean clcGlobalHeader, TypeInferralConfig typeInferralConfig,
            boolean pad, boolean insertDefaults) throws ClcException {
        this.propertyNameFilter = propertyFilter;
        this.header = clcGlobalHeader;
        if (typeInferralConfig != null) {
            this.typeInferralConfig = typeInferralConfig;
        }
        this.pad = pad;
        this.insertDefaults = insertDefaults;
        return this.generateConfiguration(properties, config);
    }

    /**
     * Generate a command line configuration from the given properties.
     *
     * <p>
     * The configuration can be used to override default values of both the
     * default generated global and option configurations.
     *
     * @param properties non-{@code null}, non-empty map of property keys to
     * property values.
     *
     * @param clcOverrides command line configuration overrides, used to
     * override default generated values; may be {@code null}.
     *
     * @return non-{@code null} command line configuration format.
     *
     * @throws ClcException if:
     *
     * <p>
     * <ul>
     * <li>if unary-as-false switches are used and the property default value
     * for {@code boolean} values is {@code true} - unary switches must always
     * have the value {@code false};</li>
     * <li>a default value is supplied in the overrides CLC when
     * {@code insertDefaults} is {@code false};</li>
     * <li>the global help option {@link ClcParser#OPTS} has been overridden but
     * not found against the global option value;</li>
     * <li>No properties were found (either because there were no properties or
     * because a filter caused no properties to be accepted; or</li>
     * <li>The filter is non-{@code null} and contains an invalid regular
     * expression pattern.</li>
     * </ul>
     *
     * @since 1.1
     */
    protected String generateConfiguration(Map<String, Object> properties,
            Map<String, String> clcOverrides) throws ClcException {
        if (clcOverrides != null) {
            for (String clcKey : clcOverrides.keySet()) {
                clcMappings.put(clcKey, clcOverrides.get(clcKey));
            }
        }
        StringBuilder sb = new StringBuilder();
        if (header) {
            sb.append("# Global options").append(System.lineSeparator());
            sb.append(generateGlobalConfiguration(clcOverrides, properties));
        }
        // keep track of number of generated options:
        int includes = 0;
        // now generate the configuration that will be used to show command line
        // switches and the descriptions for each:
        for (String propertyName : properties.keySet()) {
            String valueStr = properties.get(propertyName).toString();
            Object value = properties.get(propertyName);
            if (!include(propertyNameFilter, propertyName)) {
                continue;
            }
            includes++;
            String optionName = AbstractPropertiesReader.convertToOptionName(propertyName);
            Pair<String, String> opts = getCliOptionNames(clcOverrides, optionName);
            propertyMappings.put(optionName, propertyName);
            if (opts.getLeft() != null) {
                optsShortMappings.put(opts.getLeft(), optionName);
            }
            if (opts.getRight() != null) {
                optsLongMappings.put(opts.getRight(), optionName);
            }
            ValueType valueType = getPropertyValueType(propertyName, value);
            if (typeInferralConfig != null && typeInferralConfig.isInferTypes()) {
                // if valueType == null -> add string property value type?
                // else:
                propertyValueTypes.put(optionName, valueType);

            }
            // if there's a value type, use the type renderer for the value:
            if (valueType != null) {
                valueStr = valueType.render(properties.get(propertyName));
            }
            processOpts(sb, clcOverrides, optionName);
            processDescription(sb, clcOverrides, optionName, propertyName, valueStr);
            processHasArg(sb, clcOverrides, optionName, valueStr);
            String optionHasArg = createOptionName(optionName, ClcParser.HAS_ARG);
            String hasArg = clcOverrides.get(optionHasArg);
            if (ClcParser.TRUE.equals(hasArg.toLowerCase())) {
                processArgName(sb, clcOverrides, optionName);
                processType(sb, clcOverrides, optionName);
                processProperties(sb, clcOverrides, optionName);
                String keyDefault = createOptionName(optionName, ClcParser.DEFAULT);
                if (!insertDefaults) {
                    if (clcOverrides.containsKey(keyDefault)) {
                        throw new ClcException("Configuration cannot"
                                + " contain a 'default' value.");
                    }
                } else if (!clcOverrides.containsKey(keyDefault) && !"".equals(valueStr)) {
                    String optsKey = createOptionName(optionName, ClcParser.DEFAULT);
                    sb.append(optsKey)
                            .append(ClcParser.SPACE)
                            .append(ClcParser.ASSIGNMENT)
                            .append(ClcParser.SPACE)
                            .append(valueStr)
                            .append(System.lineSeparator());
                    clcOverrides.put(optsKey, valueStr);
                }
            }
            if (pad) {
                padConfiguration(sb, clcOverrides, optionName);
            }
            sb.append(System.lineSeparator());
        }
        sb.append(generateArgsConfigurations(clcOverrides));
        if (includes == 0) {
            throw new ClcException("Configuration not generated -"
                    + " bad filter or no properties?");
        }
        return sb.toString();
    }

    /**
     * Generate global default help and (optionally) version configuration,
     * unless overridden by the specified configuration. Supplying the empty map
     * of configuration values will generate defaults for all global help
     * options. By default, all options will be considered to be
     * {@link OptionsTypeEnum#LONG} but can be overridden using properties to be
     * {@link OptionsTypeEnum#BOTH} or {@link OptionsTypeEnum#ANY}.
     *
     * @param config non-{@code null} configuration to override any default help
     * options; may be empty.
     *
     * @param properties properties if property version information is required
     * (via {@link #setPropertyVersion(java.lang.String)} and the manifest entry
     * {@code Implementation-Version} is not present, use the the specified
     * version property present in the properties; {@code null} if property
     * versioning is not required (or is using the implementation version).
     *
     * @return non-{@code null} command line configuration output data for the
     * help and versioning data.
     *
     * @throws ClcException if any help properties are not present or are
     * invalid.
     *
     * @since 1.1
     */
    String generateGlobalConfiguration(Map<String, String> config,
            Map<String, Object> properties) throws ClcException {
        StringBuilder sb = new StringBuilder();
        processOptionsType(sb, config);
        String helpOptionName = GlobalConfiguration.GLOBAL_HELP_OPTION_LONG_DEFAULT;
        if (this.help) {
            String helpOptionNameOverride = processHelpCommandOptionName(sb, config);
            if (helpOptionNameOverride != null) {
                helpOptionName = helpOptionNameOverride;
            }
            processHelpCommandName(sb, config);
            processHelpCommandHeader(sb, config);
            processHelpCommandFooter(sb, config);
            processHelpSwitchOpts(sb, config);
            processHelpFormatterDeprecated(sb, config);
            processHelpAutoUsage(sb, config);
            processHelpFormatColumnSpacing(sb, config);
            processHelpFormatLeftPad(sb, config);
            processHelpFormatWidth(sb, config);
            processHelpFormatWidthFromEnv(sb, config);
            processHelpSortOptions(sb, config);
        }
        if (propertyVersion != null) {
            // needs to be added in before any non-global options are generated:
            clcMappings.put(GlobalConfiguration.GLOBAL_VERSION_OPTION_LONG_DEFAULT,
                    propertyVersion);
            addGlobalPropertyVersionInformation(sb, propertyVersion, properties, config);
            processVersionSwitchOpts(sb, config);
        }
        // coment to separate global and standard options
        sb.append(System.lineSeparator())
                .append("# Options configuration:")
                .append(System.lineSeparator());
        if (this.help) {
            processHelpOptionOpts(sb, config, helpOptionName);
            processHelpOptionDescription(sb, config, helpOptionName);
            processHelpKeyIgnoreCliArgs(sb, config, helpOptionName);
        }
        if (this.propertyVersion != null) {
            processVersionOptionOpts(sb, config, propertyVersion);
            processVersionOptionDescription(sb, config, propertyVersion);
            processVersionKeyIgnoreCliArgs(sb, config, propertyVersion);
        }
        return sb.append(System.lineSeparator()).toString();
    }

    /**
     * Take all argument configurations beginning with {@link ClcParser#ARGS}
     * and return the results where each entry is separated by a newline. The
     * entries must be valid argument configuration definitions.
     *
     * @param config non-{@code null} configuration.
     *
     * @return Non-empty string of argument configurations, if present; the
     * empty string otherwise.
     */
    String generateArgsConfigurations(Map<String, String> config) {
        StringBuilder sb = new StringBuilder();
        for (String key : config.keySet()) {
            if (key.startsWith(ClcParser.ARGS)) {
                sb.append(key)
                        .append(ClcParser.SPACE)
                        .append(ClcParser.ASSIGNMENT)
                        .append(ClcParser.SPACE)
                        .append(config.get(key))
                        .append(System.lineSeparator());
            }
        }
        return sb.toString();
    }

    /**
     * Apply the given filter to determine if the given key should be accepted.
     *
     * @param propertyFilter filter to apply; may be {@code null} (in chich case
     * the key will be accepted.
     *
     * @param key non-{@code null} property key to check.
     *
     * @return {@code true} if an include filter has been applied and the key
     * matches the filter expression (or the include list is empty), or an
     * exclude filter is being used and doesn't match the expression;
     * {@code false} otherwise.
     *
     * @throws ClcException if there are regular expression patterns that have
     * invalid syntax.
     */
    private boolean include(PropertyNameFilter propertyFilter, String key)
            throws ClcException {
        Boolean include = null;
        if (propertyFilter != null) {
            if (propertyFilter.isFitlerable()) {
                if (propertyFilter.isInclude()) {
                    include = false;
                    for (String regex : propertyFilter.getIncludes()) {
                        if (matches(regex, key)) {
                            include = true;
                            break;
                        }
                    }
                } else {
                    include = true;
                    for (String regex : propertyFilter.getExcludes()) {
                        if (matches(regex, key)) {
                            include = false;
                            break;
                        }
                    }
                }
            }
        }
        if (include == null) {
            // nothing was actually set, so include all:
            include = true;
        }
        return include;
    }

    /**
     * Determine if the given value matches the specified regular expression.
     *
     * @param regex non-{@code null} regular expression.
     *
     * @param value non-{@code null} value.
     *
     * @return {@code true} if the value matches; {@code false} otherwise.
     *
     * @throws ClcException if the pattern cannot be compiled.
     */
    private boolean matches(String regex, String value) throws ClcException {
        boolean matches = false;
        try {
            Pattern p = Pattern.compile(regex);
            Matcher m = p.matcher(value);
            matches = m.matches();
        } catch (PatternSyntaxException ex) {
            throw new ClcException("Bad regular expression: "
                    + regex, ex);
        }
        return matches;
    }

    /**
     * Generate a {@link ClcParser#OPTS} value for the specified option
     * configuration name; if there is no user-defined value present in the
     * supplied configuration map, a default value will be added to the given
     * builder; otherwise the user-defined option will be used.
     *
     * @param sb non-{@code null} builder to append to.
     *
     * @param config non-{@code null} configuration to check; may be empty.
     *
     * @param configName non-{@code null} option configuration name.
     */
    private void processOpts(StringBuilder sb, Map<String, String> config,
            String configName) {
        String keyOpts = createOptionName(configName, ClcParser.OPTS);
        if (!config.containsKey(keyOpts)) {
            sb.append(keyOpts)
                    .append(ClcParser.SPACE)
                    .append(ClcParser.ASSIGNMENT)
                    .append(ClcParser.SPACE)
                    .append(configName)
                    .append(System.lineSeparator());
        } else {
            sb.append(keyOpts)
                    .append(ClcParser.SPACE)
                    .append(ClcParser.ASSIGNMENT)
                    .append(ClcParser.SPACE)
                    .append(config.get(keyOpts))
                    .append(System.lineSeparator());
        }
    }

    /**
     * Get the option names (short, long or both) used on the command line for
     * the given option configuration name. If no
     * {@link GlobalConfiguration#GLOBAL_OPTIONS_OPTS_TYPE} and no corresponding
     * {@link ClcParser#OPTS} configuration defined, the option name value will
     * be used; otherwise, the value will be taken from the defined options
     * value, according to the following rules:
     *
     * <ul>
     * <li>For {@link OptionsTypeEnum#BOTH}, the value will consist of a pair of
     * options separated by the separator of the form {@code <short>/<long>}
     * where {@code <short>} will be a single character and {@code <long>} is a
     * long option value;</li>
     * <li>For {@link OptionsTypeEnum#SHORT}, the value will consist of a single
     * character only;</li>
     * <li>For {@link OptionsTypeEnum#LONG}, the value will consist of a long
     * option only; and</li>
     * <li>For {@link OptionsTypeEnum#ANY}, options can contain a mix of short,
     * long, or short and long options.</li>
     * </ul>
     *
     * @param config non-{@code null} configuration to check; may be empty.
     *
     * @param configName non-{@code null} option configuration name.
     *
     * @return non-{@code null} pair of values; the left-side will be the short
     * option (if present), the right side will be the long option (if present).
     *
     * @since 1.1
     *
     * @throws ClcException if {@link OptionsTypeEnum#BOTH} is defined but
     * doesn't contain the separator character, or for any defined short-based
     * options the option is length greater than one.
     */
    private Pair<String, String> getCliOptionNames(Map<String, String> config,
            String configName) throws ClcException {
        Pair<String, String> optNames = null;
        String keyOpts = createOptionName(configName, ClcParser.OPTS);
        if (config.containsKey(keyOpts)
                && config.containsKey(GlobalConfiguration.GLOBAL_OPTIONS_OPTS_TYPE)) {
            String optionType = config.get(GlobalConfiguration.GLOBAL_OPTIONS_OPTS_TYPE);
            OptionsTypeEnum optionsTypeEnum = OptionsTypeEnum.valueOf(optionType);
            String options = config.get(keyOpts).trim();
            switch (optionsTypeEnum) {
                case BOTH:
                    if (!options.contains(ClcParser.OPTION_SEPARATOR)) {
                        throw new ClcException("Option type "
                                + OptionsTypeEnum.BOTH.getType()
                                + " requires separator character "
                                + ClcParser.OPTION_SEPARATOR + "for defined options.");
                    }
                    break;
                case SHORT:
                    if (options.contains(ClcParser.OPTION_SEPARATOR)) {
                        throw new ClcException("Option type "
                                + OptionsTypeEnum.SHORT.getType()
                                + " cannot contain a separator");
                    }
                    if (options.trim().length() > 1) {
                        throw new ClcException("Option type "
                                + OptionsTypeEnum.SHORT.getType()
                                + " options cannot be more than one charracter in length");
                    }
                    break;
                case LONG:
                    if (options.contains(ClcParser.OPTION_SEPARATOR)) {
                        throw new ClcException("Option type "
                                + OptionsTypeEnum.LONG.getType()
                                + " cannot contain a separator");
                    }
                    break;
                case ANY:
                    // nothing to do, parsing options will check they're fine
                    break;
            }
            optNames = ClcParser.parseShortLongOptions(options, null);
        } else {
            // treat as a long option - the default for properties-based command
            // lines:
            optNames = ClcParser.parseShortLongOptions(configName,
                    null);
        }
        return optNames;
    }

    /**
     * Generate a {@link ClcParser#HAS_ARG} value for the specified option
     * configuration name; if there is no user-defined value present in the
     * supplied configuration map, {@link ClcParser#TRUE}; otherwise the
     * user-defined option will be used.
     *
     * <p>
     * Properties are <i>always</i> considered to have an argument by their very
     * definition; however, this can be overridden by specifying that the type
     * inference configuration treat {@code false} property values as unary
     * switches.
     *
     * @param sb non-{@code null} builder to append to.
     *
     * @param clcOverrides non-{@code null} configuration to check; may be
     * empty.
     *
     * @param value non-{@code null} property value.
     *
     * @param configName non-{@code null} option configuration name.
     *
     * @throws CLCException if any user-defined configuration with
     * {@link ClcParser#HAS_ARG} is set to {@code false} and the type inference
     * configuration does not have false-as-unary-switches set. If
     * false-as-unary-switches is not set, <i>all</i> properties are treated as
     * requiring arguments.
     */
    private void processHasArg(StringBuilder sb, Map<String, String> clcOverrides,
            String configName, String value) throws ClcException {
        String optionHasArg = createOptionName(configName, ClcParser.HAS_ARG);
        if (!clcOverrides.containsKey(optionHasArg)) {
            // properties always have 'hasArg' as true, since by definition a
            // property always comes in the form x=y, even if y is the empty
            // string:
            String hasArg = ClcParser.TRUE;
            // ... unless they've requested 'false' as unary switches
            // AND the property value itself is 'false':
            boolean unary = typeInferralConfig != null
                    && typeInferralConfig.isFalseAsUnarySwitch();
            if (unary && ClcParser.FALSE.equals(value.toLowerCase())) {
                hasArg = ClcParser.FALSE;
            }
            sb.append(createOptionName(configName, ClcParser.HAS_ARG))
                    .append(ClcParser.SPACE)
                    .append(ClcParser.ASSIGNMENT)
                    .append(ClcParser.SPACE)
                    .append(hasArg)
                    .append(System.lineSeparator());
            clcOverrides.put(optionHasArg, hasArg);
        } else {
            // it's a unary switch; value can only be 'false':
            String hasArgValue = clcOverrides.get(optionHasArg).toLowerCase();
            if (!ClcParser.TRUE.equals(hasArgValue)) {
                throw new ClcException("Configuration "
                        + optionHasArg + " can only be 'true', use type inference"
                        + " to override false ss unary switches.");
            } else {
                sb.append(createOptionName(configName, ClcParser.HAS_ARG))
                        .append(" = true")
                        .append(System.lineSeparator());
                clcOverrides.put(optionHasArg, ClcParser.TRUE);
            }
        }
    }

    /**
     * Generate a {@link ClcParser#ARG_NAME} value for the specified
     * configuration name; if they key is present the user-defined option will
     * be used.
     *
     * @param sb non-{@code null} builder to append to.
     *
     * @param config non-{@code null} configuration to check; may be empty.
     *
     * @param configName non-{@code null} option configuration name.
     */
    private void processArgName(StringBuilder sb, Map<String, String> config,
            String configName) {
        String optionArgName = ClcParser.OPTION + "." + configName
                + "." + ClcParser.ARG_NAME;
        if (config.containsKey(optionArgName)) {
            sb.append(createOptionName(configName, ClcParser.ARG_NAME))
                    .append(ClcParser.SPACE)
                    .append(ClcParser.ASSIGNMENT)
                    .append(ClcParser.SPACE)
                    .append(config.get(optionArgName))
                    .append(System.lineSeparator());
        }
    }

    /**
     * Generate a {@link ClcParser#DESCRIPTION} value for the specified option
     * configuration name; if there is no user-defined value present in the
     * supplied configuration map, a default value will be added to the given
     * builder; otherwise the user-defined option will be used.
     *
     * @param sb non-{@code null} builder to append to.
     *
     * @param config non-{@code null} configuration to check; may be empty.
     *
     * @param configName non-{@code null} option configuration name.
     */
    private void processDescription(StringBuilder sb,
            Map<String, String> config, String configName, String key, String value) {
        String optionDescription = createOptionName(configName, ClcParser.DESCRIPTION);
        if (!config.containsKey(optionDescription)) {
            sb.append(createOptionName(configName, ClcParser.DESCRIPTION))
                    .append(" = Overrides property '")
                    .append(key)
                    .append("', default value '")
                    .append(value)
                    .append("'")
                    .append(System.lineSeparator());
        } else {
            sb.append(createOptionName(configName, ClcParser.DESCRIPTION))
                    .append(ClcParser.SPACE)
                    .append(ClcParser.ASSIGNMENT)
                    .append(ClcParser.SPACE)
                    .append(config.get(optionDescription))
                    .append(System.lineSeparator());
        }
    }

    /**
     * Generate a {@link ClcParser#TYPE} value for the specified option
     * configuration name. One of two methods will be used to determine if such
     * a value will be defined:
     *
     * <ul>
     * <li>if there is a user-defined value present in the supplied
     * configuration map of the form {@code option.<command-key>.type=<type>},
     * then that value will be used; or
     * </li>
     * <li>
     * if there is an associated property value type already assigned to the
     * given option configuration name, that value is used. This can happen in
     * any number of ways depending on the implementation - for example a
     * regular expression could be applied to a property value to determine what
     * its type is, or an implementation may already have parsed types such that
     * the API can map that to an underlying equivalent {@link ValueType}.
     * </li>
     * </ul>
     *
     * @param sb non-{@code null} builder to append to.
     *
     * @param config non-{@code null} configuration to check; may be empty.
     *
     * @param configName non-{@code null} option configuration name.
     *
     * @throws ValueTypeCreationException if a value type is used that is not
     * registered.
     */
    private void processType(StringBuilder sb, Map<String, String> config,
            String configName) throws ValueTypeCreationException {
        // determine if a value type has been assigned to the property, e,g.
        // an int or float:
        String optionType = createOptionName(configName, ClcParser.TYPE);
        if (config.containsKey(optionType)) {
            // user defined; however, the key type must be a valid API key type:
            sb.append(optionType)
                    .append(ClcParser.SPACE)
                    .append(ClcParser.ASSIGNMENT)
                    .append(ClcParser.SPACE)
                    .append(config.get(optionType))
                    .append(System.lineSeparator());
            ValueType valueType = ValueTypeFactory.getInstance().create(config.get(optionType));
            propertyValueTypes.put(configName, valueType);
        } else {
            // check property types
            if (propertyValueTypes.containsKey(configName)) {
                // underlying value has been determined to be a valid type - find
                // out what it is:
                ValueType valueType = (ValueType) propertyValueTypes.get(configName);
                String valueTypeName = null;
                if (valueType != null) {
                    valueTypeName = valueType.getValueTypeName();
                }
                if (valueTypeName != null) {
                    sb.append(optionType)
                            .append(ClcParser.SPACE)
                            .append(ClcParser.ASSIGNMENT)
                            .append(ClcParser.SPACE)
                            .append(valueTypeName)
                            .append(System.lineSeparator());
                    config.put(optionType, config.get(optionType));
                }
            }
        }
    }

    /**
     * Generate a {@link ClcParser#PROPERTIES} value for the specified option
     * configuration name if it exists.
     *
     * @param sb non-{@code null} builder to append to.
     *
     * @param config non-{@code null} configuration to check; may be empty.
     *
     * @param configName non-{@code null} option configuration name.
     */
    private void processProperties(StringBuilder sb,
            Map<String, String> config, String configName) {
        // determine if there are any value type properties for the given
        // property:
        String optionProperties = createOptionName(configName,
                ClcParser.PROPERTIES);
        if (config.containsKey(optionProperties)) {
            sb.append(optionProperties)
                    .append(ClcParser.SPACE)
                    .append(ClcParser.ASSIGNMENT)
                    .append(ClcParser.SPACE)
                    .append(config.get(optionProperties))
                    .append(System.lineSeparator());
        }
    }

    /**
     * Check to see if {@link ClcParser#TYPE} is set; if not set will be set to
     * {@link OptionsTypeEnum#LONG}.
     *
     * @param sb non-{@code null} builder to append to.
     *
     * @param config non-{@code null} configuration to check; may be empty.
     *
     * @throws ClcException if option type is set and is not valid according to
     * the enumeration.
     *
     * @since 1.1
     */
    private void processOptionsType(StringBuilder sb,
            Map<String, String> config) throws ClcException {
        if (config.containsKey(GlobalConfiguration.GLOBAL_OPTIONS_OPTS_TYPE)) {
            String optionType = config.get(GlobalConfiguration.GLOBAL_OPTIONS_OPTS_TYPE);
            try {
                optionsType = OptionsTypeEnum.valueOf(optionType);
                OptionsTypeEnum optionsTypeEnum = OptionsTypeEnum.valueOf(optionType);
                sb.append(GlobalConfiguration.GLOBAL_OPTIONS_OPTS_TYPE)
                        .append(ClcParser.SPACE)
                        .append(ClcParser.ASSIGNMENT)
                        .append(ClcParser.SPACE)
                        .append(optionsTypeEnum.getType())
                        .append(System.lineSeparator());
            } catch (IllegalArgumentException ex) {
                throw new ClcException("Invalid option type: " + optionType);
            }
        } else {
            optionsType = LONG;
            sb.append(GlobalConfiguration.GLOBAL_OPTIONS_OPTS_TYPE)
                    .append(ClcParser.SPACE)
                    .append(ClcParser.ASSIGNMENT)
                    .append(ClcParser.SPACE)
                    .append(optionsType.getType())
                    .append(System.lineSeparator());
        }
    }

    /**
     * Generate a {@link GlobalConfiguration#GLOBAL_HELP_COMMAND_NAME} value; if
     * there is no user-defined value present in the supplied configuration map,
     * a default value will be added to the given builder, otherwise the
     * user-defined option will be used.
     *
     * @param sb non-{@code null} builder to append to.
     *
     * @param config non-{@code null} configuration to check; may be empty.
     */
    private void processHelpCommandName(StringBuilder sb,
            Map<String, String> config) {
        if (!config.containsKey(GlobalConfiguration.GLOBAL_HELP_COMMAND_USAGE)) {
            // add default
            sb.append(GlobalConfiguration.GLOBAL_HELP_COMMAND_USAGE)
                    .append(ClcParser.SPACE)
                    .append(ClcParser.ASSIGNMENT)
                    .append(ClcParser.SPACE)
                    .append("Default generated property help.")
                    .append(System.lineSeparator());
            clcMappings.put(GlobalConfiguration.GLOBAL_HELP_COMMAND_USAGE,
                    "Default generated property help.");
        } else {
            // user defined
            sb.append(GlobalConfiguration.GLOBAL_HELP_COMMAND_USAGE)
                    .append(ClcParser.SPACE)
                    .append(ClcParser.ASSIGNMENT)
                    .append(ClcParser.SPACE)
                    .append(config.get(GlobalConfiguration.GLOBAL_HELP_COMMAND_USAGE))
                    .append(System.lineSeparator());
        }
    }

    /**
     * Generate a {@link GlobalConfiguration#GLOBAL_HELP_COMMAND_HEADER} value;
     * if there is no user-defined value present in the supplied configuration
     * map, a default value will be added to the given builder; otherwise the
     * user-defined option will be used.
     *
     * @param sb non-{@code null} builder to append to.
     *
     * @param config non-{@code null} configuration to check; may be empty.
     */
    private void processHelpCommandHeader(StringBuilder sb,
            Map<String, String> config) {
        if (!config.containsKey(GlobalConfiguration.GLOBAL_HELP_COMMAND_HEADER)) {
            // add default
            sb.append(GlobalConfiguration.GLOBAL_HELP_COMMAND_HEADER)
                    .append(ClcParser.SPACE)
                    .append(ClcParser.ASSIGNMENT)
                    .append(ClcParser.SPACE)
                    .append("Auto-generated content.")
                    .append(System.lineSeparator());
            clcMappings.put(GlobalConfiguration.GLOBAL_HELP_COMMAND_HEADER,
                    "Auto-generated content.");
        } else {
            // user defined
            sb.append(GlobalConfiguration.GLOBAL_HELP_COMMAND_HEADER)
                    .append(ClcParser.SPACE)
                    .append(ClcParser.ASSIGNMENT)
                    .append(ClcParser.SPACE)
                    .append(config.get(GlobalConfiguration.GLOBAL_HELP_COMMAND_HEADER))
                    .append(System.lineSeparator());
        }
    }

    /**
     * Generate a {@link GlobalConfiguration#GLOBAL_HELP_COMMAND_FOOTER} value;
     * if there is no user-defined value present in the supplied configuration
     * map, a default value will be added to the given builder; otherwise the
     * user-defined option will be used.
     *
     * @param sb non-{@code null} builder to append to.
     *
     * @param config non-{@code null} configuration to check; may be empty.
     */
    private void processHelpCommandFooter(StringBuilder sb,
            Map<String, String> config) {
        if (!config.containsKey(GlobalConfiguration.GLOBAL_HELP_COMMAND_FOOTER)) {
            // add default
            sb.append(GlobalConfiguration.GLOBAL_HELP_COMMAND_FOOTER)
                    .append(ClcParser.SPACE)
                    .append(ClcParser.ASSIGNMENT)
                    .append(ClcParser.SPACE)
                    .append("End of auto-generated content.")
                    .append(System.lineSeparator());
            clcMappings.put(GlobalConfiguration.GLOBAL_HELP_COMMAND_FOOTER,
                    "End of auto-generated content.");
        } else {
            // user defined
            sb.append(GlobalConfiguration.GLOBAL_HELP_COMMAND_FOOTER)
                    .append(ClcParser.SPACE)
                    .append(ClcParser.ASSIGNMENT)
                    .append(ClcParser.SPACE)
                    .append(config.get(GlobalConfiguration.GLOBAL_HELP_COMMAND_FOOTER))
                    .append(System.lineSeparator());
        }
    }

    /**
     * Generate a {@link GlobalConfiguration#GLOBAL_HELP_SWITCH_OPTS} value; if
     * there is no user-defined value present in the supplied configuration map,
     * a default value will be added to the given builder; otherwise the
     * user-defined option will be used.
     *
     * <p>
     * If a default value is generated the value will be generated from the
     * options type. Thus, for options type {@link OptionsTypeEnum#BOTH} and
     * {@link OptionsTypeEnum#ANY} a short and long option will be used, for
     * {@link OptionsTypeEnum#SHORT} a short option will be used and for
     * {@link OptionsTypeEnum#LONG} a long option will be used. If no options
     * type was overridden, the default will be {@link OptionsTypeEnum#LONG}.
     *
     * @param sb non-{@code null} builder to append to.
     *
     * @param config non-{@code null} configuration to check; may be empty.
     */
    private void processHelpSwitchOpts(StringBuilder sb,
            Map<String, String> config) {
        if (!config.containsKey(GlobalConfiguration.GLOBAL_HELP_SWITCH_OPTS)) {
            // add defaults, depending on options type:
            switch (optionsType) {
                case SHORT:
                    sb.append(GlobalConfiguration.GLOBAL_HELP_SWITCH_OPTS)
                            .append(ClcParser.SPACE)
                            .append(ClcParser.ASSIGNMENT)
                            .append(ClcParser.SPACE)
                            .append(GlobalConfiguration.GLOBAL_HELP_OPTION_SHORT_DEFAULT);
                    clcMappings.put(GlobalConfiguration.GLOBAL_HELP_SWITCH_OPTS,
                            GlobalConfiguration.GLOBAL_HELP_OPTION_SHORT_DEFAULT);
                    break;
                case LONG:
                    sb.append(GlobalConfiguration.GLOBAL_HELP_SWITCH_OPTS)
                            .append(ClcParser.SPACE)
                            .append(ClcParser.ASSIGNMENT)
                            .append(ClcParser.SPACE)
                            .append(GlobalConfiguration.GLOBAL_HELP_OPTION_LONG_DEFAULT);
                    clcMappings.put(GlobalConfiguration.GLOBAL_HELP_SWITCH_OPTS,
                            GlobalConfiguration.GLOBAL_HELP_OPTION_LONG_DEFAULT);
                    break;
                case BOTH:
                case ANY:
                    String options = GlobalConfiguration.GLOBAL_HELP_OPTION_SHORT_DEFAULT
                            + ClcParser.OPTION_SEPARATOR
                            + GlobalConfiguration.GLOBAL_HELP_OPTION_LONG_DEFAULT;
                    sb.append(GlobalConfiguration.GLOBAL_HELP_SWITCH_OPTS)
                            .append(ClcParser.SPACE)
                            .append(ClcParser.ASSIGNMENT)
                            .append(ClcParser.SPACE)
                            .append(options);
                    clcMappings.put(GlobalConfiguration.GLOBAL_HELP_SWITCH_OPTS,
                            options);
                    break;

            }
        } else {
            // user-defined:
            String helpOpts = config.get(GlobalConfiguration.GLOBAL_HELP_SWITCH_OPTS);
            clcMappings.put(GlobalConfiguration.GLOBAL_HELP_SWITCH_OPTS,
                    helpOpts);
            sb.append(GlobalConfiguration.GLOBAL_HELP_SWITCH_OPTS)
                    .append(ClcParser.SPACE)
                    .append(ClcParser.ASSIGNMENT)
                    .append(ClcParser.SPACE)
                    .append(helpOpts);
        }
        sb.append(System.lineSeparator());
    }

    /**
     * Generate a {@link GlobalConfiguration#GLOBAL_HELP_DEPRECATED} value; if
     * there is no user-defined value present in the supplied configuration map,
     * then deprecated help usage will be set to {@code true}; otherwise the
     * user-defined option will be used.
     *
     * @param sb non-{@code null} builder to append to.
     *
     * @param config non-{@code null} configuration to check; may be empty.
     * 
     * @since 1.1
     */
    private void processHelpFormatterDeprecated(StringBuilder sb,
            Map<String, String> config) {
        if (!config.containsKey(GlobalConfiguration.GLOBAL_HELP_DEPRECATED)) {
            // add default
            sb.append(GlobalConfiguration.GLOBAL_HELP_DEPRECATED)
                    .append(ClcParser.SPACE)
                    .append(ClcParser.ASSIGNMENT)
                    .append(ClcParser.SPACE)
                    .append(ClcParser.TRUE)
                    .append(System.lineSeparator());
            clcMappings.put(GlobalConfiguration.GLOBAL_HELP_DEPRECATED,
                    ClcParser.TRUE);
        } else {
            // user defined
            sb.append(GlobalConfiguration.GLOBAL_HELP_DEPRECATED)
                    .append(ClcParser.SPACE)
                    .append(ClcParser.ASSIGNMENT)
                    .append(ClcParser.SPACE)
                    .append(config.get(GlobalConfiguration.GLOBAL_HELP_DEPRECATED))
                    .append(System.lineSeparator());
        }
    }

    /**
     * Generate a {@link GlobalConfiguration#GLOBAL_HELP_AUTO_USAGE} value; if
     * there is no user-defined value present in the supplied configuration map,
     * a default value will be added to the given builder; otherwise the
     * user-defined option will be used.
     *
     * @param sb non-{@code null} builder to append to.
     *
     * @param config non-{@code null} configuration to check; may be empty.
     */
    private void processHelpAutoUsage(StringBuilder sb,
            Map<String, String> config) {
        if (!config.containsKey(GlobalConfiguration.GLOBAL_HELP_AUTO_USAGE)) {
            // add default
            sb.append(GlobalConfiguration.GLOBAL_HELP_AUTO_USAGE)
                    .append(ClcParser.SPACE)
                    .append(ClcParser.ASSIGNMENT)
                    .append(ClcParser.SPACE)
                    .append(ClcParser.FALSE)
                    .append(System.lineSeparator());
            clcMappings.put(GlobalConfiguration.GLOBAL_HELP_AUTO_USAGE,
                    ClcParser.FALSE);
        } else {
            // user defined
            sb.append(GlobalConfiguration.GLOBAL_HELP_AUTO_USAGE)
                    .append(ClcParser.SPACE)
                    .append(ClcParser.ASSIGNMENT)
                    .append(ClcParser.SPACE)
                    .append(config.get(GlobalConfiguration.GLOBAL_HELP_AUTO_USAGE))
                    .append(System.lineSeparator());
        }
    }

    /**
     * Generate a {@link GlobalConfiguration#GLOBAL_HELP_FORMAT_COLUMN_SPACING}
     * value; if there is no user-defined value present in the supplied
     * configuration map, a default value will be added to the given builder;
     * otherwise the user-defined option will be used.
     *
     * @param sb non-{@code null} builder to append to.
     *
     * @param config non-{@code null} configuration to check; may be empty.
     */
    private void processHelpFormatColumnSpacing(StringBuilder sb,
            Map<String, String> config) {
        if (!config.containsKey(GlobalConfiguration.GLOBAL_HELP_FORMAT_COLUMN_SPACING)) {
            // add default
            sb.append(GlobalConfiguration.GLOBAL_HELP_FORMAT_COLUMN_SPACING)
                    .append(ClcParser.SPACE)
                    .append(ClcParser.ASSIGNMENT)
                    .append(ClcParser.SPACE)
                    .append(HelpFormatter.DEFAULT_COLUMN_SPACING)
                    .append(System.lineSeparator());
            clcMappings.put(GlobalConfiguration.GLOBAL_HELP_FORMAT_COLUMN_SPACING,
                    Integer.toString(HelpFormatter.DEFAULT_COLUMN_SPACING));
        } else {
            // user defined
            sb.append(GlobalConfiguration.GLOBAL_HELP_FORMAT_COLUMN_SPACING)
                    .append(ClcParser.SPACE)
                    .append(ClcParser.ASSIGNMENT)
                    .append(ClcParser.SPACE)
                    .append(config.get(GlobalConfiguration.GLOBAL_HELP_FORMAT_COLUMN_SPACING))
                    .append(System.lineSeparator());
        }
    }

    /**
     * Generate a {@link GlobalConfiguration#GLOBAL_HELP_FORMAT_LEFT_PAD} value;
     * if there is no user-defined value present in the supplied configuration
     * map, a default value will be added to the given builder; otherwise the
     * user-defined option will be used.
     *
     * @param sb non-{@code null} builder to append to.
     *
     * @param config non-{@code null} configuration to check; may be empty.
     */
    private void processHelpFormatLeftPad(StringBuilder sb,
            Map<String, String> config) {
        if (!config.containsKey(GlobalConfiguration.GLOBAL_HELP_FORMAT_LEFT_PAD)) {
            // add default
            sb.append(GlobalConfiguration.GLOBAL_HELP_FORMAT_LEFT_PAD)
                    .append(ClcParser.SPACE)
                    .append(ClcParser.ASSIGNMENT)
                    .append(ClcParser.SPACE)
                    .append(HelpFormatter.DEFAULT_LEFT_PAD)
                    .append(System.lineSeparator());
            clcMappings.put(GlobalConfiguration.GLOBAL_HELP_FORMAT_LEFT_PAD,
                    Integer.toString(HelpFormatter.DEFAULT_LEFT_PAD));
        } else {
            // user defined
            sb.append(GlobalConfiguration.GLOBAL_HELP_FORMAT_LEFT_PAD)
                    .append(ClcParser.SPACE)
                    .append(ClcParser.ASSIGNMENT)
                    .append(ClcParser.SPACE)
                    .append(config.get(GlobalConfiguration.GLOBAL_HELP_FORMAT_LEFT_PAD))
                    .append(System.lineSeparator());
        }
    }

    /**
     * Generate a {@link GlobalConfiguration#GLOBAL_HELP_FORMAT_WIDTH} value; if
     * there is no user-defined value present in the supplied configuration map,
     * a default value will be added to the given builder; otherwise the
     * user-defined option will be used.
     *
     * @param sb non-{@code null} builder to append to.
     *
     * @param config non-{@code null} configuration to check; may be empty.
     */
    private void processHelpFormatWidth(StringBuilder sb,
            Map<String, String> config) {
        if (!config.containsKey(GlobalConfiguration.GLOBAL_HELP_FORMAT_WIDTH)) {
            // add default
            sb.append(GlobalConfiguration.GLOBAL_HELP_FORMAT_WIDTH)
                    .append(ClcParser.SPACE)
                    .append(ClcParser.ASSIGNMENT)
                    .append(ClcParser.SPACE)
                    .append(HelpFormatter.DEFAULT_WIDTH)
                    .append(System.lineSeparator());
            clcMappings.put(GlobalConfiguration.GLOBAL_HELP_FORMAT_WIDTH,
                    Integer.toString(HelpFormatter.DEFAULT_WIDTH));
        } else {
            // user defined
            sb.append(GlobalConfiguration.GLOBAL_HELP_FORMAT_WIDTH)
                    .append(ClcParser.SPACE)
                    .append(ClcParser.ASSIGNMENT)
                    .append(ClcParser.SPACE)
                    .append(config.get(GlobalConfiguration.GLOBAL_HELP_FORMAT_WIDTH))
                    .append(System.lineSeparator());
        }
    }

    /**
     * Generate a {@link GlobalConfiguration#GLOBAL_HELP_FORMAT_WIDTH_FROM_ENV}
     * value; if there is no user-defined value present in the supplied
     * configuration map, a default value will be added to the given builder;
     * otherwise the user-defined option will be used.
     *
     * @param sb non-{@code null} builder to append to.
     *
     * @param config non-{@code null} configuration to check; may be empty.
     */
    private void processHelpFormatWidthFromEnv(StringBuilder sb,
            Map<String, String> config) {
        if (!config.containsKey(GlobalConfiguration.GLOBAL_HELP_FORMAT_WIDTH_FROM_ENV)) {
            // add default
            sb.append(GlobalConfiguration.GLOBAL_HELP_FORMAT_WIDTH_FROM_ENV)
                    .append(ClcParser.SPACE)
                    .append(ClcParser.ASSIGNMENT)
                    .append(ClcParser.SPACE)
                    .append(ClcParser.FALSE)
                    .append(System.lineSeparator());
            clcMappings.put(GlobalConfiguration.GLOBAL_HELP_FORMAT_WIDTH_FROM_ENV,
                    ClcParser.FALSE);
        } else {
            // user defined
            sb.append(GlobalConfiguration.GLOBAL_HELP_FORMAT_WIDTH_FROM_ENV)
                    .append(ClcParser.SPACE)
                    .append(ClcParser.ASSIGNMENT)
                    .append(ClcParser.SPACE)
                    .append(config.get(GlobalConfiguration.GLOBAL_HELP_FORMAT_WIDTH_FROM_ENV))
                    .append(System.lineSeparator());
        }
    }

    /**
     * Generate a {@link GlobalConfiguration#GLOBAL_HELP_FORMAT_SORT_OPTIONS}
     * value; if there is no user-defined value present in the supplied
     * configuration map, a default value will be added to the given builder;
     * otherwise the user-defined option will be used.
     *
     * @param sb non-{@code null} builder to append to.
     *
     * @param config non-{@code null} configuration to check; may be empty.
     */
    private void processHelpSortOptions(StringBuilder sb,
            Map<String, String> config) {
        if (!config.containsKey(GlobalConfiguration.GLOBAL_HELP_FORMAT_SORT_OPTIONS)) {
            // add default
            sb.append(GlobalConfiguration.GLOBAL_HELP_FORMAT_SORT_OPTIONS)
                    .append(ClcParser.SPACE)
                    .append(ClcParser.ASSIGNMENT)
                    .append(ClcParser.SPACE)
                    .append(ClcParser.FALSE)
                    .append(System.lineSeparator());
            clcMappings.put(GlobalConfiguration.GLOBAL_HELP_FORMAT_SORT_OPTIONS,
                    ClcParser.FALSE);
        } else {
            // user defined
            sb.append(GlobalConfiguration.GLOBAL_HELP_FORMAT_SORT_OPTIONS)
                    .append(ClcParser.SPACE)
                    .append(ClcParser.ASSIGNMENT)
                    .append(ClcParser.SPACE)
                    .append(config.get(GlobalConfiguration.GLOBAL_HELP_FORMAT_SORT_OPTIONS))
                    .append(System.lineSeparator());
        }
    }

    /**
     * Generate a {@link GlobalConfiguration#GLOBAL_VERSION_SWITCH_OPTS} value;
     * if there is no user-defined value present in the supplied configuration
     * map, a default value will be added to the given builder; otherwise the
     * user-defined option will be used.
     *
     * <p>
     * If a default value is generated the value will be generated from the
     * options type. Thus, for options type {@link OptionsTypeEnum#BOTH} and
     * {@link OptionsTypeEnum#ANY} a short and long option will be used, for
     * {@link OptionsTypeEnum#SHORT} a short option will be used and for
     * {@link OptionsTypeEnum#LONG} a long option will be used. If no options
     * type was overridden, the default will be {@link OptionsTypeEnum#LONG}.
     *
     * @param sb non-{@code null} builder to append to.
     *
     * @param config non-{@code null} configuration to check; may be empty.
     *
     * @throws ClcException if
     * {@link GlobalConfiguration#GLOBAL_VERSION_SWITCH_OPTS} is overridden but
     * the long-form version does not match the user-defined overridden version
     * name.
     *
     * @since 1.1
     */
    private void processVersionSwitchOpts(StringBuilder sb,
            Map<String, String> config) throws ClcException {
        if (!config.containsKey(GlobalConfiguration.GLOBAL_VERSION_SWITCH_OPTS)) {
            // add defaults, depending on options type:
            switch (optionsType) {
                case SHORT:
                    sb.append(GlobalConfiguration.GLOBAL_VERSION_SWITCH_OPTS)
                            .append(ClcParser.SPACE)
                            .append(ClcParser.ASSIGNMENT)
                            .append(ClcParser.SPACE)
                            .append(GlobalConfiguration.GLOBAL_VERSION_OPTION_SHORT_DEFAULT);
                    clcMappings.put(GlobalConfiguration.GLOBAL_VERSION_SWITCH_OPTS,
                            GlobalConfiguration.GLOBAL_VERSION_OPTION_SHORT_DEFAULT);
                    break;
                case LONG:
                    sb.append(GlobalConfiguration.GLOBAL_VERSION_SWITCH_OPTS)
                            .append(ClcParser.SPACE)
                            .append(ClcParser.ASSIGNMENT)
                            .append(ClcParser.SPACE)
                            .append(GlobalConfiguration.GLOBAL_VERSION_OPTION_LONG_DEFAULT);
                    clcMappings.put(GlobalConfiguration.GLOBAL_VERSION_SWITCH_OPTS,
                            GlobalConfiguration.GLOBAL_VERSION_OPTION_LONG_DEFAULT);
                    break;
                case BOTH:
                case ANY:
                    String options = GlobalConfiguration.GLOBAL_VERSION_OPTION_SHORT_DEFAULT
                            + ClcParser.OPTION_SEPARATOR
                            + GlobalConfiguration.GLOBAL_VERSION_OPTION_LONG_DEFAULT;
                    sb.append(GlobalConfiguration.GLOBAL_VERSION_SWITCH_OPTS)
                            .append(ClcParser.SPACE)
                            .append(ClcParser.ASSIGNMENT)
                            .append(ClcParser.SPACE)
                            .append(options);
                    clcMappings.put(GlobalConfiguration.GLOBAL_VERSION_SWITCH_OPTS,
                            options);
                    break;

            }
        } else {
            String versionOpts = config.get(GlobalConfiguration.GLOBAL_VERSION_SWITCH_OPTS);
            Pair<String, String> opts = ClcParser.parseShortLongOptions(versionOpts, null);
            if (opts.getRight() != null && !propertyVersion.equals(opts.getRight())) {
                throw new ClcException("Long option '" + opts.getRight()
                        + "' is not the same as property-defined version '"
                        + propertyVersion + "'; only the short options can be overridden"
                        + " (if present).");
            }
            clcMappings.put(GlobalConfiguration.GLOBAL_VERSION_SWITCH_OPTS,
                    versionOpts);
            sb.append(GlobalConfiguration.GLOBAL_VERSION_SWITCH_OPTS)
                    .append(ClcParser.SPACE)
                    .append(ClcParser.ASSIGNMENT)
                    .append(ClcParser.SPACE)
                    .append(versionOpts)
                    .append(System.lineSeparator());

        }
        sb.append(System.lineSeparator());
    }

    /**
     * Add in version information in the form of globally defined version,
     * taking the version either from the given properties, or, if not present,
     * using the {@link #MANIFEST_IMPLEMENTATION_VERSION}.
     *
     * @param sb non-{@code null} string builder to append generated output to.
     *
     * @param propertyVersion version property name to take the value of the
     * version from; may be {@code null}.
     *
     * @param properties non-{@code null} properties to check; may be empty.
     *
     * @param config non-{@code null} configuration to check; if
     * {@link GlobalConfiguration#GLOBAL_VERSION_OPTION_NAME} is present, the
     * switch options will be used to override the default generated options.
     *
     * @throws ClcException if a user defined global option name does not match
     * the defined version name.
     *
     * @since 1.1
     */
    private void addGlobalPropertyVersionInformation(StringBuilder sb,
            String propertyVersion, Map<String, Object> properties,
            Map<String, String> config) throws ClcException {
        String value = null;
        if (properties.get(propertyVersion) != null) {
            value = properties.get(propertyVersion).toString();
        } else {
            value = MANIFEST_IMPLEMENTATION_VERSION;
        }
        if (config.containsKey(GlobalConfiguration.GLOBAL_VERSION_OPTION_NAME)) {
            String globalVersionName = config.get(
                    GlobalConfiguration.GLOBAL_VERSION_OPTION_NAME);
            if (!propertyVersion.equals(globalVersionName)) {
                throw new ClcException("Cannot override "
                        + GlobalConfiguration.GLOBAL_VERSION_OPTION_NAME
                        + ", it is defined already by the property '"
                        + propertyVersion + "'");
            }
        }
        sb.append(GlobalConfiguration.GLOBAL_VERSION_OPTION_NAME)
                .append(ClcParser.SPACE)
                .append(ClcParser.ASSIGNMENT)
                .append(ClcParser.SPACE)
                .append(this.propertyVersion)
                .append(System.lineSeparator());
        sb.append(GlobalConfiguration.GLOBAL_VERSION_OPTION_TEXT)
                .append(ClcParser.SPACE)
                .append(ClcParser.ASSIGNMENT)
                .append(ClcParser.SPACE)
                .append(value)
                .append(System.lineSeparator());
        //finally, remove the properties:
        if (properties.containsKey(propertyVersion)) {
            properties.remove(propertyVersion);
        }
    }

    /**
     * Generate a {@link GlobalConfiguration#GLOBAL_HELP_CONFIG_NAME} value; if
     * there is no user-defined value present in the supplied configuration map,
     * a default value will be added to the given builder; otherwise the
     * user-defined option will be used.
     *
     * @param sb non-{@code null} builder to append to.
     *
     * @param config non-{@code null} configuration to check; may be empty.
     *
     * @return help option name override; {@code null} when there is no user
     * defined value.
     */
    private String processHelpCommandOptionName(StringBuilder sb,
            Map<String, String> config) {
        String helpOptionNameOverride = null;
        if (!config.containsKey(GlobalConfiguration.GLOBAL_HELP_CONFIG_NAME)) {
            // add default
            sb.append(GlobalConfiguration.GLOBAL_HELP_CONFIG_NAME)
                    .append(ClcParser.SPACE)
                    .append(ClcParser.ASSIGNMENT)
                    .append(ClcParser.SPACE)
                    .append(GlobalConfiguration.GLOBAL_HELP_OPTION_LONG_DEFAULT)
                    .append(System.lineSeparator());
            clcMappings.put(GlobalConfiguration.GLOBAL_HELP_CONFIG_NAME,
                    GlobalConfiguration.GLOBAL_HELP_OPTION_LONG_DEFAULT);
        } else {
            // user defined
            sb.append(GlobalConfiguration.GLOBAL_HELP_CONFIG_NAME)
                    .append(ClcParser.SPACE)
                    .append(ClcParser.ASSIGNMENT)
                    .append(ClcParser.SPACE)
                    .append(config.get(GlobalConfiguration.GLOBAL_HELP_CONFIG_NAME))
                    .append(System.lineSeparator());
            helpOptionNameOverride = config.get(GlobalConfiguration.GLOBAL_HELP_CONFIG_NAME);
        }
        return helpOptionNameOverride;
    }

    /**
     * Generate a help {@link ClcParser#OPTS} value; if there is no user-defined
     * value present in the supplied configuration map, a default value will be
     * added to the given builder; otherwise the user-defined option will be
     * used.
     *
     * @param sb non-{@code null} builder to append to.
     *
     * @param config non-{@code null} configuration to check; may be empty.
     *
     * @param helpOptionKey non-{@code null} help option key.
     *
     * @throws ClcException if the default help option key has been changed and
     * there is no defined {@link ClcParser#OPTS} value for the same key.
     */
    private void processHelpOptionOpts(StringBuilder sb,
            Map<String, String> config, String helpOptionKey) throws ClcException {
        String optsKey = createOptionName(helpOptionKey, ClcParser.OPTS);
        if (!config.containsKey(optsKey)
                && GlobalConfiguration.GLOBAL_HELP_OPTION_LONG_DEFAULT.equals(
                        helpOptionKey)) {
            // add default
            sb.append(ClcParser.OPTION)
                    .append(ClcParser.PERIOD)
                    .append(helpOptionKey)
                    .append(ClcParser.PERIOD)
                    .append(ClcParser.OPTS)
                    .append(ClcParser.SPACE)
                    .append(ClcParser.ASSIGNMENT)
                    .append(ClcParser.SPACE)
                    .append(clcMappings.get(GlobalConfiguration.GLOBAL_HELP_SWITCH_OPTS))
                    .append(System.lineSeparator());
        } else if (config.containsKey(optsKey)) {
            // user defined
            String helpOptsValue = config.get(optsKey);
            sb.append(optsKey)
                    .append(ClcParser.SPACE)
                    .append(ClcParser.ASSIGNMENT)
                    .append(ClcParser.SPACE)
                    .append(helpOptsValue)
                    .append(System.lineSeparator());
        } else {
            // no such definition, throw error:
            throw new ClcException("No definition for option."
                    + helpOptionKey + ClcParser.PERIOD + ClcParser.OPTS);
        }
    }

    /**
     * Generate a help {@link ClcParser#DESCRIPTION} value; if there is no
     * user-defined value present in the supplied configuration map, a default
     * value will be added to the given builder; otherwise the user-defined
     * option will be used.
     *
     * @param sb non-{@code null} builder to append to.
     *
     * @param config non-{@code null} configuration to check; may be empty.
     *
     * @param helpOptionKey non-{@code null} help option key.
     *
     * @throws ClcException if there is no help description present.
     */
    private void processHelpOptionDescription(StringBuilder sb,
            Map<String, String> config, String helpOptionKey) throws ClcException {
        String descriptionKey = createOptionName(helpOptionKey, ClcParser.DESCRIPTION);
        if (!config.containsKey(descriptionKey)
                && GlobalConfiguration.GLOBAL_HELP_OPTION_LONG_DEFAULT.equals(helpOptionKey)) {
            // add default
            sb.append(descriptionKey)
                    .append(ClcParser.SPACE)
                    .append(ClcParser.ASSIGNMENT)
                    .append(ClcParser.SPACE)
                    .append(GlobalConfiguration.DEFAULT_HELP_DESCRIPTION)
                    .append(System.lineSeparator());

        } else if (config.containsKey(descriptionKey)) {
            // user defined
            sb.append(descriptionKey)
                    .append(ClcParser.SPACE)
                    .append(ClcParser.ASSIGNMENT)
                    .append(ClcParser.SPACE)
                    .append(config.get(descriptionKey))
                    .append(System.lineSeparator());
        } else {
            // no such definition, throw error:
            throw new ClcException("No definition for option."
                    + helpOptionKey + "." + ClcParser.DESCRIPTION);
        }
    }

    /**
     * Generate a help {@link ClcParser#IGNORE_CLI_ARGS} value; if there is no
     * user-defined value present in the supplied configuration map, a default
     * value will be added to the given builder; otherwise the user-defined
     * option will be used.
     *
     * @param sb non-{@code null} builder to append to.
     *
     * @param config non-{@code null} configuration to check; may be empty.
     *
     * @param helpOptionName non-{@code null} help option configuration name.
     */
    private void processHelpKeyIgnoreCliArgs(StringBuilder sb,
            Map<String, String> config, String helpOptionName) {
        String optsKey = createOptionName(helpOptionName,
                ClcParser.IGNORE_CLI_ARGS);
        if (!config.containsKey(optsKey)) {
            // add default
            sb.append(optsKey)
                    .append(" = true")
                    .append(System.lineSeparator());
        } else {
            // user defined
            sb.append(optsKey)
                    .append(ClcParser.SPACE)
                    .append(ClcParser.ASSIGNMENT)
                    .append(ClcParser.SPACE)
                    .append(config.get(optsKey))
                    .append(System.lineSeparator());
        }
    }

    /**
     * Generate a help {@link ClcParser#OPTS} value; if there is a user-defined
     * value present in the supplied configuration map an exception will be
     * thrown.
     *
     * @param sb non-{@code null} builder to append to.
     *
     * @param config non-{@code null} configuration to check; may be empty.
     *
     * @param propertyOptionKey non-{@code null} help option key.
     *
     * @throws ClcException if the version options key has been specified (the
     * API will add this on behalf of the user).
     *
     * @since 1.1
     */
    private void processVersionOptionOpts(StringBuilder sb,
            Map<String, String> config, String propertyOptionKey) throws ClcException {
        String optsKey = createOptionName(propertyOptionKey, ClcParser.OPTS);
        if (!config.containsKey(optsKey)) {
            // add default
            sb.append(ClcParser.OPTION)
                    .append(ClcParser.PERIOD)
                    .append(propertyOptionKey)
                    .append(ClcParser.PERIOD)
                    .append(ClcParser.OPTS)
                    .append(ClcParser.SPACE)
                    .append(ClcParser.ASSIGNMENT)
                    .append(ClcParser.SPACE)
                    .append(clcMappings.get(
                            GlobalConfiguration.GLOBAL_VERSION_SWITCH_OPTS))
                    .append(System.lineSeparator());
        } else {
            // user defined; cannot do this, the API handles all version-based
            // options
            throw new ClcException("Cannot override '" + optsKey + "'; override '"
                    + GlobalConfiguration.GLOBAL_VERSION_SWITCH_OPTS + "' instead.");
        }
    }

    /**
     * Generate a version {@link ClcParser#DESCRIPTION} value; if there is no
     * user-defined value present in the supplied configuration map, a default
     * value will be added to the given builder; otherwise the user-defined
     * option will be used.
     *
     * @param sb non-{@code null} builder to append to.
     *
     * @param config non-{@code null} configuration to check; may be empty.
     *
     * @param propertyOptionKey non-{@code null} help option key.
     *
     * @since 1.1
     */
    private void processVersionOptionDescription(StringBuilder sb,
            Map<String, String> config, String propertyOptionKey) throws ClcException {
        String optsKey = createOptionName(propertyOptionKey, ClcParser.DESCRIPTION);
        if (!config.containsKey(optsKey)) {
            // add default
            sb.append(optsKey)
                    .append(ClcParser.SPACE)
                    .append(ClcParser.ASSIGNMENT)
                    .append(ClcParser.SPACE)
                    .append(GlobalConfiguration.DEFAULT_VERSION_DESCRIPTION)
                    .append(System.lineSeparator());

        } else {
            // user defined
            sb.append(optsKey)
                    .append(ClcParser.SPACE)
                    .append(ClcParser.ASSIGNMENT)
                    .append(ClcParser.SPACE)
                    .append(config.get(optsKey))
                    .append(System.lineSeparator());
        }
    }

    /**
     * Generate a version {@link ClcParser#IGNORE_CLI_ARGS} value; if there is
     * no user-defined value present in the supplied configuration map, a
     * default value will be added to the given builder; otherwise the
     * user-defined option will be used.
     *
     * @param sb non-{@code null} builder to append to.
     *
     * @param config non-{@code null} configuration to check; may be empty.
     *
     * @param propertyOptionKey non-{@code null} version option configuration
     * name.
     *
     * @since 1.1
     */
    private void processVersionKeyIgnoreCliArgs(StringBuilder sb,
            Map<String, String> config, String propertyOptionKey) {
        String optsKey = createOptionName(propertyOptionKey,
                ClcParser.IGNORE_CLI_ARGS);
        if (!config.containsKey(optsKey)) {
            // add default
            sb.append(optsKey)
                    .append(" = true")
                    .append(System.lineSeparator());
        } else {
            // user defined
            sb.append(optsKey)
                    .append(ClcParser.SPACE)
                    .append(ClcParser.ASSIGNMENT)
                    .append(ClcParser.SPACE)
                    .append(config.get(optsKey))
                    .append(System.lineSeparator());
        }
    }

    /**
     * Add comment-prefixed entries for all configurations that have
     * <i>not</i> been defined for a given option.
     *
     * @param sb non-{@code null} builder to append to.
     *
     * @param config non-{@code null} configuration to check; may be empty.
     *
     * @param configName non-{@code null} option configuration name.
     */
    private void padConfiguration(StringBuilder sb, Map<String, String> config,
            String configName) {
        boolean unary = true;
        String optionHasArg = createOptionName(configName, ClcParser.HAS_ARG);
        if (config.containsKey(optionHasArg)) {
            String hasArgValue = config.get(optionHasArg);
            if (ClcParser.TRUE.equals(hasArgValue)) {
                unary = false;
            }
        }
        String optsKey = createOptionName(configName, ClcParser.IGNORE_CLI_ARGS);
        if (!config.containsKey(optsKey)) {
            sb.append("# ")
                    .append(createOptionName(configName,
                            ClcParser.IGNORE_CLI_ARGS))
                    .append(" = false")
                    .append(System.lineSeparator());
        }
        if (!unary) {
            optsKey = createOptionName(configName, ClcParser.ARG_NAME);
            if (!config.containsKey(optsKey)) {
                sb.append("# ")
                        .append(createOptionName(configName,
                                ClcParser.ARG_NAME))
                        .append(" = arg")
                        .append(System.lineSeparator());
            }
            optsKey = createOptionName(configName, ClcParser.TYPE);
            if (!config.containsKey(optsKey)) {
                sb.append("# ")
                        .append(createOptionName(configName,
                                ClcParser.TYPE))
                        .append(" = type")
                        .append(System.lineSeparator());
            }
            optsKey = createOptionName(configName, ClcParser.PROPERTIES);
            if (!config.containsKey(optsKey)) {
                sb.append("# ")
                        .append(createOptionName(configName,
                                ClcParser.PROPERTIES))
                        .append(" = p1 = x, p2 = y, p3 = z")
                        .append(System.lineSeparator());
            }
            optsKey = createOptionName(configName, ClcParser.DEFAULT);
            if (!config.containsKey(optsKey)) {
                sb.append("# ")
                        .append(createOptionName(configName,
                                ClcParser.DEFAULT))
                        .append(" = x")
                        .append(System.lineSeparator());
            }
        }
    }

    /**
     * Create an option-prefixed command line configuration name for the
     * specified suffix.
     *
     * @param configName non-{@code null} option configuration name.
     *
     * @param suffix non-{@code null} valid command line configuration suffix.
     *
     * @return non-{@code null} string of the form
     * {@code option.<commandName>.<suffix>}
     */
    private String createOptionName(String configName, String suffix) {
        return ClcParser.OPTION + ClcParser.PERIOD + configName + ClcParser.PERIOD + suffix;
    }

}
