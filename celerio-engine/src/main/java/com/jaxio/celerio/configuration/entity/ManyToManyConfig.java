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
import javax.xml.bind.annotation.XmlType;
import javax.xml.bind.annotation.XmlElementWrapper;
import javax.xml.bind.annotation.XmlElement;

import com.jaxio.celerio.configuration.MetaAttribute;
import lombok.AccessLevel;
import lombok.Setter;

import java.util.List;

import static org.apache.commons.lang.StringUtils.isNotBlank;
import static org.springframework.util.StringUtils.hasLength;

/*
 * The ManyToManyConfig allows you to fine tune your @ManyToMany association. The ManyToManyConfig element must be a child of a columnConfig element referencing
 * (i.e foreignkey) the entity that is the target of this @ManyToMany association. The columnConfig necessarily belongs to a 'join entity'.
 */
@Setter
@XmlType(propOrder = {"labels", "cascades", "cacheConfig", "associationAction", "metaAttributes"})
public class ManyToManyConfig implements CascadeGetter, CacheConfigGetter, FetchTypeGetter, OrderByGetter, AssociationActionGetter, LabelGetter {
    @Setter(AccessLevel.NONE)
    private String associationVar;
    private String elementVar;
    private FetchType fetch;
    private String orderBy;
    private Integer displayOrder;
    private String targetEntityName;
    private List<Label> labels;
    private List<Cascade> cascades;
    private CacheConfig cacheConfig;
    private AssociationAction associationAction;
    private List<MetaAttribute> metaAttributes;

    /*
     * The variable name for the collection. It should be plural, for example: 'children'. Please configure also the elementVar as the singular of this var.
     */
    @XmlAttribute(name = "var")
    public String getVar() {
        return associationVar;
    }

    public void setVar(String varName) {
        this.associationVar = varName;
    }

    public boolean hasVar() {
        return hasLength(getVar());
    }

    /*
     * The variable name for an element of the collection. For example, if the variable name for the collection is 'children', the elementVar should be child.
     * This elementVar will be used to generate convenient methods for the collection, such as an adder method addChild(YourType child).
     */
    @XmlAttribute(name = "elementVar")
    public String getElementVar() {
        return elementVar;
    }

    public boolean hasElementVar() {
        return hasLength(elementVar);
    }

    /*
     * The JPA fetch type for this association. Use NONE if you do not want any fetchType to be set.
     */
    @XmlAttribute(name = "fetch")
    public FetchType getFetch() {
        return fetch;
    }

    /**
     * Specifies the ordering of the elements. If not null, the JPA <code>@OrderBy</code> annotation is used.
     * Example: orderBy="birthdate DESC" will generate <code>@OrderBy("birthdate DESC")</code>.
     */
    @XmlAttribute(name = "orderBy")
    public String getOrderBy() {
        return orderBy;
    }

    /*
     * The order of appearance of this many to many in forms, from top to bottom or from left to right. It defaults to alphabetical order.
     */
    @XmlAttribute(name = "displayOrder")
    public Integer getDisplayOrder() {
        return displayOrder;
    }

    /*
     * If the target entity is part of a SINGLE_TABLE inheritance hierarchy, you must set name of the target entity as Celerio cannot guess it.
     */
    @XmlAttribute(name = "targetEntityName")
    public String getTargetEntityName() {
        return targetEntityName;
    }

    public boolean hasTargetEntityName() {
        return isNotBlank(targetEntityName);
    }

    /*
     * The labels for this association.
     */
    @XmlElementWrapper(name = "labels")
    @XmlElement(name = "label")
    public List<Label> getLabels() {
        return labels;
    }

    /*
     * The list of JPA cascade types for the this association.
     */
    @XmlElementWrapper(name = "cascades")
    @XmlElement(name = "cascade")
    public List<Cascade> getCascades() {
        return cascades;
    }

    /*
     * Convenient for hbm2celerio to avoid dead tags.
     */
    public void forceCascadesToNullIfEmpty() {
        if (cascades != null && cascades.isEmpty()) {
            cascades = null;
        }
    }

    /*
     * The 2d level cache configuration for this association.
     */
    public CacheConfig getCacheConfig() {
        return cacheConfig;
    }

    /*
     * Configure which actions should or should not be generated for this association in the front end layer.
     */
    public AssociationAction getAssociationAction() {
        return associationAction;
    }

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
