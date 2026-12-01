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

package com.jaxio.celerio.configuration.database;

import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlElementWrapper;
import javax.xml.bind.annotation.XmlTransient;
import javax.xml.bind.annotation.XmlType;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

import static com.google.common.collect.Lists.newArrayList;
import static com.jaxio.celerio.configuration.Util.nonNull;
import static org.springframework.util.StringUtils.hasLength;

@XmlType(propOrder = {"tableNamePatterns", "tableTypes"})
public class JdbcConnectivity {
    @Setter
    private String driver;
    @Setter
    private String driverGroupId;
    @Setter
    private String driverArtifactId;
    @Setter
    private String driverArtifactIdVersion;
    @Setter
    private String hibernateDialect;
    @Setter
    private String sqlDelimiter;

    @Setter
    private String password;
    @Setter
    private String url;
    @Setter
    private String user;
    @Setter
    private String schemaName;
    @Setter
    private List<String> tableNamePatterns = newArrayList();
    @Setter
    private boolean oracleRetrieveRemarks;
    @Setter
    private boolean oracleRetrieveSynonyms;
    @Setter
    private Boolean reverseIndexes = true;
    @Setter
    private Boolean reverseOnlyUniqueIndexes = true;
    @Setter
    private String catalog;
    private List<TableType> tableTypes = newArrayList();

    @Getter(onMethod_ = @XmlTransient)
    @Setter
    private String jdbcReverseTypes;

    public JdbcConnectivity() {
    }

    public JdbcConnectivity(TableType tableType) {
        add(tableType);
    }

    /*
     * Jdbc driver name<br>
     * Example: org.h2.Driver
     */
    @XmlAttribute(name = "driver")
    public String getDriver() {
        return driver;
    }

    /*
     * Jdbc driver group id<br>
     * Example:
     */
    @XmlAttribute(name = "driverGroupId")
    public String getDriverGroupId() {
        return driverGroupId;
    }

    /*
     * Jdbc driver artifact id<br>
     * Example:
     */
    @XmlAttribute(name = "driverArtifactId")
    public String getDriverArtifactId() {
        return driverArtifactId;
    }

    /*
     * Jdbc driver artifact id version<br>
     * Example:
     */
    @XmlAttribute(name = "driverArtifactIdVersion")
    public String getDriverArtifactIdVersion() {
        return driverArtifactIdVersion;
    }

    /*
     * Jdbc hibernate dialect<br>
     * Example:
     */
    @XmlAttribute(name = "hibernateDialect")
    public String getHibernateDialect() {
        return hibernateDialect;
    }

    /*
     * SQL delimiter<br>
     * Example: ; or /
     */
    @XmlAttribute(name = "sqlDelimiter")
    public String getSqlDelimiter() {
        return sqlDelimiter;
    }


    /*
     * Jdbc url connection<br>
     * Example: Jdbc:h2:~/mydatabase
     */
    @XmlAttribute(name = "url")
    public String getUrl() {
        return url;
    }

    /*
     * Jdbc user<br>
     * Example: myuser
     */
    @XmlAttribute(name = "user")
    public String getUser() {
        return user;
    }

    /*
     * Jdbc password<br>
     * Example: mypassword
     */
    @XmlAttribute(name = "password")
    public String getPassword() {
        return password;
    }

    @XmlAttribute(name = "schemaName")
    public String getSchemaName() {
        return schemaName;
    }

    /*
     * you can restrict table extraction using a pattern<br>
     * Example: PROJECT_%
     */
    @XmlElementWrapper(name = "tableNamePatterns")
    @XmlElement(name = "tableNamePattern")
    public List<String> getTableNamePatterns() {
        return tableNamePatterns;
    }

    /*
     * Table types to retrieve
     */
    @XmlElementWrapper(name = "tableTypes")
    @XmlElement(name = "tableType")
    public List<TableType> getTableTypes() {
        return tableTypes;
    }

    /*
     * Should Celerio retrieve remarks on oracle, beware this is a very time consuming operation
     */
    @XmlAttribute(name = "oracleRetrieveRemarks")
    public boolean isOracleRetrieveRemarks() {
        return oracleRetrieveRemarks;
    }

    /*
     * Should Celerio retrieve synonyms on oracle
     */
    @XmlAttribute(name = "oracleRetrieveSynonyms")
    public boolean isOracleRetrieveSynonyms() {
        return oracleRetrieveSynonyms;
    }

    /**
     * When false, no indexes is reversed at all.
     * @return
     */
    @XmlAttribute(name = "reverseIndexes")
    public Boolean getReverseIndexes() {
        return reverseIndexes;
    }

    public boolean shouldReverseIndexes() {
        // we assume null is by default TRUE.        
        return reverseIndexes == null || reverseIndexes;
    }

    /*
     * when true, reverse only indexes for unique values; when false, reverse indexes regardless of whether unique or not.
     */
    @XmlAttribute(name = "reverseOnlyUniqueIndexes")
    public Boolean getReverseOnlyUniqueIndexes() {
        return reverseOnlyUniqueIndexes;
    }

    public boolean shouldReverseOnlyUniqueIndexes() {
        // we assume null is by default TRUE.
        return shouldReverseIndexes() && (reverseOnlyUniqueIndexes == null || reverseOnlyUniqueIndexes);
    }

    /*
     * Catalog name; must match the catalog name as it is stored in the database.<br>
     * "" retrieves those without a catalog<br>
     * empty means that the catalog name should not be used to narrow the search
     */
    @XmlAttribute(name = "catalog")
    public String getCatalog() {
        return catalog;
    }

    public void setTableTypes(List<TableType> tableTypes) {
        this.tableTypes = nonNull(tableTypes);
    }

    public void add(TableType tableType) {
        tableTypes.add(tableType);
    }

    public boolean invalid() {
        // password can be empty
        return isBlank(driver, url, user);
    }

    public boolean isValid() {
        return !invalid();
    }

    private boolean isBlank(String... args) {
        for (String arg : args) {
            if (!hasLength(arg)) {
                return true;
            }
        }
        return false;
    }

    public WellKnownDatabase getWellKownDatabase() {
        return WellKnownDatabase.fromJdbcUrl(getUrl());
    }

    public boolean isWellKownDatabase() {
        return getWellKownDatabase() != null;
    }

}
