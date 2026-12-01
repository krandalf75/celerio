/*
 * Copyright 2015 JAXIO http://www.jaxio.com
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

package com.jaxio.celerio.configuration.entity;

import javax.xml.bind.annotation.XmlAttribute;

import com.google.common.base.Predicate;
import com.jaxio.celerio.configuration.MetaAttribute;
import com.jaxio.celerio.configuration.database.JdbcType;
import com.jaxio.celerio.util.MappedType;
import lombok.Getter;
import lombok.Setter;

import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlElementWrapper;
import javax.xml.bind.annotation.XmlTransient;
import javax.xml.bind.annotation.XmlType;

import java.util.List;

import static com.google.common.collect.Lists.newArrayList;
import static com.jaxio.celerio.configuration.Util.nonNull;
import static com.jaxio.celerio.configuration.database.support.SqlUtil.escapeSql;
import static java.lang.Boolean.TRUE;
import static org.apache.commons.lang.StringUtils.isNotBlank;

@Setter
@XmlType(propOrder = {"labels", "usages", "enumConfig", "safeHtml", "generatedValue", "genericGenerator", "indexedField", "customAnnotations", "metaAttributes", "manyToOneConfig", "oneToManyConfig", "oneToOneConfig", "inverseOneToOneConfig", "manyToManyConfig"})
public class ColumnConfig {
    private static final String GUAVA_PREDICATE_SONAR_RULE = "java:S4738";

    protected List<Label> labels;
    protected List<String> usages = newArrayList();
    protected EnumConfig enumConfig = new EnumConfig();
    protected String sharedEnumName;
    protected SafeHtml safeHtml;
    protected GeneratedValue generatedValue;
    protected GenericGenerator genericGenerator;
    protected IndexedField indexedField;
    protected List<CustomAnnotation> customAnnotations = newArrayList();
    @Getter
    protected ManyToOneConfig manyToOneConfig;
    @Getter
    protected OneToManyConfig oneToManyConfig;
    @Getter
    protected OneToOneConfig oneToOneConfig;
    @Getter
    protected OneToOneConfig inverseOneToOneConfig;
    @Getter
    protected ManyToManyConfig manyToManyConfig;
    // db metadata
    protected Boolean ignore;
    /** The JDBC type of the database column. */
    protected JdbcType type;
    protected MappedType mappedType;
    protected Boolean lazy;
    protected String fieldName;
    protected String tableName;
    protected String columnName;
    protected Integer size;
    protected Integer min;
    protected Integer max;
    protected Integer ordinalPosition;
    protected Integer displayOrder;
    protected Integer formFieldOrder;
    protected Integer searchFieldOrder;
    protected Integer searchResultOrder;
    protected String typeConverter;
    protected String comment;
    protected Integer decimalDigits;
    protected String defaultValue;
    // functional
    protected Boolean businessKey;
    protected Boolean asTransient;
    protected Boolean messageKey;
    protected Boolean html;
    private String label;
    // relations
    protected Boolean inverse;
    protected AssociationDirection associationDirection;
    protected Boolean enableOneToVirtualOne;
    // front
    protected Boolean autoIncrement;
    protected Boolean nullable;
    protected Boolean formField;
    protected Boolean searchField;
    protected Boolean searchResult;
    protected Boolean selectLabel;
    protected Boolean unique;
    protected Boolean version;
    protected Boolean visible;
    @XmlAttribute(name = "password")
    protected Boolean password;
    // relation
    protected String targetTableName;
    protected String targetColumnName;

    protected List<MetaAttribute> metaAttributes;


    /*
     * The labels for this attribute. They appear in the entity properties file located under 'src/main/resources/localization/domain'.
     */
    @XmlElementWrapper(name = "labels")
    @XmlElement(name = "label")
    public List<Label> getLabels() {
        return labels;
    }

    /*
     * For future uses
     */
    @XmlElementWrapper(name = "usages")
    @XmlElement(name = "usage")
    public List<String> getUsages() {
        return usages;
    }

    public void setUsages(List<String> usages) {
        this.usages = nonNull(usages);
    }

    /*
     * Convenient for hbm2celerio to avoid dead tags.
     */
    public void forceUsagesToNullIfEmpty() {
        if (usages != null && usages.isEmpty()) {
            usages = null;
        }
    }

    /*
     * Specify the enum config to map this column to a Java enum. If this enum is used by other columns, you must declare instead a shared enum and reference it
     * using the sharedEnumName attribute.
     */
    public EnumConfig getEnumConfig() {
        return enumConfig;
    }

    public void setEnumConfig(EnumConfig e) {
        this.enumConfig = e;
    }

    public boolean hasEnum() {
        return hasEnumConfig() || hasSharedEnum();
    }

    public boolean hasSharedEnum() {
        return getSharedEnumName() != null;
    }

    public boolean hasEnumConfig() {
        return enumConfig != null && enumConfig.hasEnum();
    }

    /*
     * References a shared enum name by its name. You cannot have both an enum configuration, and a shared enum name.
     */
    @XmlAttribute(name = "sharedEnumName")
    public String getSharedEnumName() {
        return sharedEnumName;
    }

    /*
     * When this element is present, the SafeHtml annotation is added on this field.
     */
    public SafeHtml getSafeHtml() {
        return safeHtml;
    }

    public boolean hasSafeHtml() {
        return safeHtml != null;
    }

    /*
     * The base label for this column. You may either set it here or in a nested labels/label.
     */
    @XmlAttribute(name = "label")
    public String getLabel() {
        return label;
    }

    /*
     * When the column represents a single primary key, you can configure the GeneratedValue JPA annotation here.
     */
    public GeneratedValue getGeneratedValue() {
        return generatedValue;
    }

    public boolean hasGeneratedValue() {
        return generatedValue != null;
    }

    /*
     * When the column represents a single primary key, you can configure the GenericGenerator JPA annotation here.
     */
    public GenericGenerator getGenericGenerator() {
        return genericGenerator;
    }

    public boolean hasGenericGenerator() {
        return genericGenerator != null;
    }

    /*
     * Configure the Hibernate search Field annotation. If present, the field is annotated, if absent it is not.
     */
    public IndexedField getIndexedField() {
        return indexedField;
    }

    public boolean hasIndexedField() {
        return indexedField != null;
    }

    /*
     * List of custom annotations to apply on this property.
     */
    @XmlElementWrapper(name = "customAnnotations")
    @XmlElement(name = "customAnnotation")
    public List<CustomAnnotation> getCustomAnnotations() {
        return customAnnotations;
    }

    public void setCustomAnnotations(List<CustomAnnotation> customAnnotations) {
        this.customAnnotations = nonNull(customAnnotations);
    }

    /*
     * Convenient for hbm2celerio to avoid dead tags.
     */
    public void forceCustomAnnotationsToNullIfEmpty() {
        if (customAnnotations != null && customAnnotations.isEmpty()) {
            customAnnotations = null;
        }
    }

    /*
     * If set to true, the column will be ignored. Make sure you do not ignore not null columns.
     */
    @XmlAttribute(name = "ignore")
    public Boolean getIgnore() {
        return ignore;
    }

    public boolean hasTrueIgnore() {
        return getIgnore() == Boolean.TRUE;
    }

    /*
     * Override the default JdbcType.
     */
    @XmlAttribute(name = "type")
    public JdbcType getType() {
        return type;
    }

    /*
     * Force the Java mapped type for this column instead of relying on Celerio's conventions.
     */
    @XmlAttribute(name = "mappedType")
    public MappedType getMappedType() {
        return mappedType;
    }

    /**
     * Should the mapped property be lazy loaded ? If yes, the annotation <code>@Basic(fetch = FetchType.LAZY)</code> is used. Defaults to 'true' for CLOB, BLOB
     * or BYTES mapped types.
     */
    @XmlAttribute(name = "lazy")
    public Boolean getLazy() {
        return lazy;
    }

    public boolean hasLazy() {
        return lazy != null;
    }

    /**
     * The Java field name defaults to a name derived from the column,
     * such as {@code firstName} for {@code first_name}.
     */
    @XmlAttribute(name = "fieldName")
    public String getFieldName() {
        return fieldName;
    }

    /*
     * Allows you to use JPA secondary table if you set a table name that is different from the entity table name. Default to the entity table name.
     */
    @XmlAttribute(name = "tableName")
    public String getTableName() {
        return tableName;
    }

    public boolean hasTableName() {
        return isNotBlank(tableName);
    }

    public String getTableNameEscaped() {
        return escapeSql(getTableName());
    }

    /*
     * The mandatory column name.
     */
    @XmlAttribute(name = "columnName")
    public String getColumnName() {
        return columnName;
    }

    public boolean hasColumnName() {
        return isNotBlank(columnName);
    }

    /*
     * Override the column size defined in the Metadata. Defaults to the size found when reversing the database schema.
     */
    @XmlAttribute(name = "size")
    public Integer getSize() {
        return size;
    }

    public boolean hasMin() {
        return getMin() != null;
    }

    /*
     * Minimum length for String or else. When present it is used in the @Size validation annotation. No default value.
     */
    @XmlAttribute(name = "min")
    public Integer getMin() {
        return min;
    }

    public boolean hasMax() {
        return getMax() != null;
    }

    /*
     * Maximum value for this attribute. No default value.
     */
    @XmlAttribute(name = "max")
    public Integer getMax() {
        return max;
    }

    /*
     * Override the column ordinal position defined in the Metadata. Defaults to the ordinal position found when reversing the database schema.
     */
    @XmlAttribute(name = "ordinalPosition")
    public Integer getOrdinalPosition() {
        return ordinalPosition;
    }

    /*
     * The order of appearance of this column in forms, from top to bottom and in search results, from left to right. It defaults to the ordinal position.
     */
    @XmlAttribute(name = "displayOrder")
    public Integer getDisplayOrder() {
        return displayOrder;
    }

    /*
     * The order of appearance of this column in edit forms, from top to bottom, from left to right.
     * It defaults to the display order, or in last resort to the ordinal position.
     */
    @XmlAttribute(name = "formFieldOrder")
    public Integer getFormFieldOrder() {
        return formFieldOrder;
    }

    /*
     * The order of appearance of this column in search forms, from top to bottom, from left to right.
     * It defaults to the display order, or in last resort to the ordinal position.
     */
    @XmlAttribute(name = "searchFieldOrder")
    public Integer getSearchFieldOrder() {
        return searchFieldOrder;
    }

    /*
     * The order of appearance of this column in tables (search results or one to many), from left to right.
     * It defaults to the display order, or in last resort to the ordinal position.
     */
    @XmlAttribute(name = "searchResultOrder")
    public Integer getSearchResultOrder() {
        return searchResultOrder;
    }

    /*
     * Sets the 'type' attribute passed to the 'org.hibernate.annotations.Type' annotation. By default, no Type annotation is used.
     */
    @XmlAttribute(name = "typeConverter")
    public String getTypeConverter() {
        return typeConverter;
    }

    /*
     * Indicates if this property is part of the entity business key. You may set it on several properties at the same time if your business key involves more
     * than one column. If set to true, the property will be used in equals/hashCode methods. As soon as you declare this attribute on a property, convention no
     * longer applies for the entity.
     */
    @XmlAttribute(name = "businessKey")
    public Boolean getBusinessKey() {
        return businessKey;
    }

    public boolean hasTrueBusinessKey() {
        return TRUE == businessKey;
    }

    /*
     * Allows you to override the getter in a sub-class that extends the base entity. <br>
     * If set to true, all the annotations for the corresponding getter will be commented and a @Transient annotation will be set.
     */
    @XmlAttribute(name = "asTransient")
    public Boolean getAsTransient() {
        return asTransient;
    }

    public boolean isTransient() {
        return Boolean.TRUE.equals(asTransient);
    }

    /*
     * Override the comment defined in the Metadata. The comment that will be inserted as JavaDoc in the corresponding getter method. Defaults to the comment
     * found when reversing the database schema.
     */
    @XmlAttribute(name = "comment")
    public String getComment() {
        return comment;
    }

    public boolean hasComment() {
        return isNotBlank(comment);
    }

    /*
     * Override the column decimal digits defined in the Metadata. Defaults to the decimal digits found when reversing the database schema.
     */
    @XmlAttribute(name = "decimalDigits")
    public Integer getDecimalDigits() {
        return decimalDigits;
    }

    /*
     * Override the default value defined in the Metadata. Defaults to the default value found when reversing the database schema.
     */
    @XmlAttribute(name = "defaultValue")
    public String getDefaultValue() {
        return defaultValue;
    }

    public boolean hasDefaultValue() {
        return getDefaultValue() != null;
    }

    /*
     * Indicates whether the possible values held by this column are used as keys to resolve the associated localized values.
     */
    @XmlAttribute(name = "messageKey")
    public Boolean getMessageKey() {
        return messageKey;
    }

    /*
     * Does this column contain html? When true, some special escaping on the front is performed.
     */
    @XmlAttribute(name = "html")
    public Boolean getHtml() {
        return html;
    }

    public boolean hasHtml() {
        return html != null;
    }

    /*
     * If this column represents a foreign key that points to the target of a ManyToMany association it can be set to true to change the default inverse side of
     * the ManyToMany association. By convention, the column with the highest ordinal position refers to the inverse side.
     */
    @XmlAttribute(name = "inverse")
    public Boolean getInverse() {
        return inverse;
    }

    /*
     * If this column represents an importedKey, should it be bidirectionnal or unidirectionnal
     */
    @XmlAttribute(name = "associationDirection")
    public AssociationDirection getAssociationDirection() {
        return associationDirection;
    }

    /*
     * If this column represents an importedKey, and the column is unique, should the one to one be handled via a collection ?
     */
    @XmlAttribute(name = "enableOneToVirtualOne")
    public Boolean getEnableOneToVirtualOne() {
        return enableOneToVirtualOne;
    }

    /*
     * Override the autoIncrement value defined in the Metadata. You should use it only in case your driver is unable to determine whether the primary key is
     * auto incremented or not.
     */
    @XmlAttribute(name = "autoIncrement")
    public Boolean getAutoIncrement() {
        return autoIncrement;
    }

    /*
     * Override the nullable value defined in the Metadata. Defaults to the nullable value found when reversing the database schema.
     */
    @XmlAttribute(name = "nullable")
    public Boolean getNullable() {
        return nullable;
    }

    /*
     * Should this column appear in edit form? By default, most columns appear in the edit form. Note that this configuration is taken into account only if at
     * least one of the entity's columnConfig formField attribute (could be this one) is set to true.
     */
    @XmlAttribute(name = "formField")
    public Boolean getFormField() {
        return formField;
    }

    public boolean hasTrueFormField() {
        return formField == TRUE;
    }

    /*
     * Should this column appear in search form?
     */
    @XmlAttribute(name = "searchField")
    public Boolean getSearchField() {
        return searchField;
    }

    public boolean hasTrueSearchField() {
        return searchField == TRUE;
    }

    /*
     * Should this column appear in search results?
     */
    @XmlAttribute(name = "searchResult")
    public Boolean getSearchResult() {
        return searchResult;
    }

    public boolean hasTrueSearchResult() {
        return searchResult == TRUE;
    }

    /*
     * Should this column be part of the label representation
     */
    @XmlAttribute(name = "selectLabel")
    public Boolean getSelectLabel() {
        return selectLabel;
    }

    /*
     * Override the uniqueness defined in the indexes from the metadata.
     */
    @XmlAttribute(name = "unique")
    public Boolean getUnique() {
        return unique;
    }

    /*
     * Should this column be visible to the users ?
     */
    @XmlAttribute(name = "visible")
    public Boolean getVisible() {
        return visible;
    }

    /*
     * Should this column be used to provide optimistic locking? If true, this column will be mapped with a @Version annotation providing the mapped type is
     * compatible with @Version expected type. Defaults to true if the fieldName is "version" and if the mapped type is compatible with @Version.
     */
    @XmlAttribute(name = "version")
    public Boolean getVersion() {
        return version;
    }

    /*
     * If you use a legacy database schema that does not declare foreign keys, you can manually set the target table name. If you do, you may also need to set
     * the targetColumnName. This attribute is not taken into account if a foreign key is already declared in your schema.
     */
    @XmlAttribute(name = "targetTableName")
    public String getTargetTableName() {
        return targetTableName;
    }

    public boolean hasTargetTableName() {
        return isNotBlank(targetTableName);
    }

    /*
     * Once you have set the targetTableName, you can adjust the targetColumnName if it is different from the primaryKey column. Defaults to the
     * targetTableName's primary key column.
     */
    @XmlAttribute(name = "targetColumnName")
    public String getTargetColumnName() {
        return targetColumnName;
    }

    public boolean hasTargetColumnName() {
        return isNotBlank(targetColumnName);
    }

    public boolean useConfigForIdGenerator() {
        return hasGeneratedValue() || hasGenericGenerator();
    }

    public boolean hasTargetEntityName() {
        int confCounter = 0;

        if (getManyToOneConfig() != null) {
            confCounter++;
        }

        if (getOneToOneConfig() != null) {
            confCounter++;
        }

        if (getManyToManyConfig() != null) {
            confCounter++;
        }

        if (confCounter > 1) {
            throw new IllegalStateException("You cannot have more than one association config on columnConfig " + getColumnName());
        }

        return (getManyToOneConfig() != null && getManyToOneConfig().hasTargetEntityName()) ||
                (getOneToOneConfig() != null && getOneToOneConfig().hasTargetEntityName()) ||
                (getManyToManyConfig() != null && getManyToManyConfig().hasTargetEntityName());
    }

    public String lookupTargetEntityName() {
        if (getManyToOneConfig() != null && getOneToOneConfig() != null) {
            throw new IllegalStateException("You cannot have a manyToOneConfig and a oneToOneConfig at the same time on columnConfig " + getColumnName());
        } else if (getManyToOneConfig() != null) {
            return getManyToOneConfig().getTargetEntityName();
        } else if (getOneToOneConfig() != null) {
            return getOneToOneConfig().getTargetEntityName();
        } else if (getManyToManyConfig() != null) {
            return getManyToManyConfig().getTargetEntityName();
        } else {
            return null;
        }
    }

    /*
     * Should this column be considered as storing a password ? This will impact input types attribute on the web tier.
     */
    @XmlTransient
    public Boolean getPassword() {
        return password;
    }

    @XmlTransient
    public Boolean isPassword() {
        return TRUE == getPassword();
    }

    @SuppressWarnings(GUAVA_PREDICATE_SONAR_RULE) // Template packs use these Guava predicate types.
    public static Predicate<ColumnConfig> SEARCH_RESULT = ColumnConfig::hasTrueSearchResult;

    @SuppressWarnings(GUAVA_PREDICATE_SONAR_RULE) // Template packs use these Guava predicate types.
    public static Predicate<ColumnConfig> SEARCH_FIELD = ColumnConfig::hasTrueSearchField;

    @SuppressWarnings(GUAVA_PREDICATE_SONAR_RULE) // Template packs use these Guava predicate types.
    public static Predicate<ColumnConfig> FORM_FIELD = ColumnConfig::hasTrueFormField;


    /**
     * Meta attributes are free form key value pairs.
     */
    @XmlElementWrapper(name = "metaAttributes")
    @XmlElement(name = "metaAttribute")
    public List<MetaAttribute> getMetaAttributes() {
        return metaAttributes;
    }

    public boolean hasMetaAttributes() {
        return metaAttributes != null && !metaAttributes.isEmpty();
    }
}
