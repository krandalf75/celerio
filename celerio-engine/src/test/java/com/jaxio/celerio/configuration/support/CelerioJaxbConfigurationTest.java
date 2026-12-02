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

package com.jaxio.celerio.configuration.support;

import com.jaxio.celerio.configuration.Celerio;
import com.jaxio.celerio.Config;
import com.jaxio.celerio.configuration.database.Metadata;
import com.jaxio.celerio.configuration.database.JdbcType;
import com.jaxio.celerio.configuration.entity.ColumnConfig;
import com.jaxio.celerio.configuration.entity.EntityConfig;
import com.jaxio.celerio.factory.EntityFactory;
import com.jaxio.celerio.model.Attribute;
import com.jaxio.celerio.model.Entity;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.core.io.Resource;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import java.io.IOException;
import java.io.InputStream;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

/**
 * Reproduces the JAXB binding failure for entity and column configuration.
 */
@ContextConfiguration("classpath:applicationContext-celerio.xml")
@RunWith(SpringJUnit4ClassRunner.class)
public class CelerioJaxbConfigurationTest {

    private static final String COMPLETE_FIXTURE = "classpath:xsd-compat/celerio-complete.xml";
    private static final String SAMPLE_VALUE = "sample";

    @Autowired
    private ApplicationContext applicationContext;

    @Autowired
    private CelerioLoader celerioLoader;

    @Autowired
    private MetadataLoader metadataLoader;

    @Autowired
    private Config config;

    @Autowired
    private EntityFactory entityFactory;

    /**
     * Loads entity and column attributes and reconstructs the column lookup index.
     *
     * @throws IOException when the fixture cannot be read
     */
    @Test
    public void loadsEntityConfigAndRebuildsColumnLookup() throws IOException {
        Resource fixture = applicationContext.getResource(COMPLETE_FIXTURE);
        Celerio celerio;
        try (InputStream input = fixture.getInputStream()) {
            celerio = celerioLoader.load(input);
        }

        assertEquals(SAMPLE_VALUE, celerio.getConfiguration().getApplicationName());
        assertEquals(SAMPLE_VALUE, celerio.getConfiguration().getRootPackage());
        EntityConfig entityConfig = celerio.getEntityConfigs().get(0);
        assertEquals(SAMPLE_VALUE, entityConfig.getLabel());
        assertEquals(1, entityConfig.getColumnConfigs().size());

        ColumnConfig columnConfig = entityConfig.getColumnConfigs().get(0);
        assertEquals(SAMPLE_VALUE, columnConfig.getColumnName());
        assertEquals(SAMPLE_VALUE, columnConfig.getLabel());
        assertEquals(Boolean.TRUE, columnConfig.getSearchResult());
        assertEquals(Boolean.TRUE, columnConfig.getBusinessKey());
        assertEquals(Boolean.TRUE, columnConfig.getSelectLabel());
        assertNotNull(entityConfig.getColumnConfigByColumnName("SAMPLE"));
        assertEquals(SAMPLE_VALUE, entityConfig.getColumnConfigByColumnName(SAMPLE_VALUE).getLabel());
    }

    /**
     * Verifies that values loaded from XML influence the model built by EntityFactory.
     *
     * @throws IOException when a fixture cannot be read
     */
    @Test
    public void entityFactoryAppliesLoadedColumnConfiguration() throws IOException {
        Celerio celerio;
        Metadata metadata;
        try (InputStream input = applicationContext.getResource(COMPLETE_FIXTURE).getInputStream()) {
            celerio = celerioLoader.load(input);
        }
        try (InputStream input = applicationContext.getResource("classpath:xsd-compat/metadata-complete.xml")
                .getInputStream()) {
            metadata = metadataLoader.load(input);
        }

        config.setCelerio(celerio);
        metadata.getTables().get(0).getColumns().get(0).setType(JdbcType.INTEGER);
        config.setMetadata(metadata);
        EntityConfig entityConfig = celerio.getEntityConfigs().get(0);
        ColumnConfig columnConfig = entityConfig.getColumnConfigs().get(0);
        columnConfig.setIgnore(Boolean.FALSE);
        columnConfig.setType(JdbcType.INTEGER);
        columnConfig.setVersion(Boolean.FALSE);
        Entity entity = entityFactory.buildEntity(entityConfig);
        Attribute attribute = entity.getAttributes().getList().get(0);

        assertEquals(SAMPLE_VALUE, entity.getLabelName());
        assertEquals(SAMPLE_VALUE, attribute.getColumnConfig().getLabel());
        assertEquals(Boolean.TRUE, attribute.getColumnConfig().getBusinessKey());
        assertEquals(Boolean.TRUE, attribute.getColumnConfig().getSearchResult());
        assertEquals(SAMPLE_VALUE, attribute.getColumnConfig().getManyToOneConfig().getTargetEntityName());
        assertEquals(attribute, entity.printerAttributes().get(0));
    }
}
