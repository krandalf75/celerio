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
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.core.io.Resource;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
import org.w3c.dom.Attr;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlElementWrapper;
import java.beans.PropertyDescriptor;
import java.beans.IntrospectionException;
import java.beans.Introspector;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import javax.xml.parsers.ParserConfigurationException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Checks that Celerio's JAXB model preserves the XML contract in the complete schema.
 */
@ContextConfiguration("classpath:applicationContext-celerio.xml")
@RunWith(SpringJUnit4ClassRunner.class)
public class CelerioXsdCompatibilityTest {

    private static final String SCHEMA_RESOURCE = "classpath:celerio.xsd";
    private static final String MATRIX_RESOURCE = "classpath:xsd-compat/binding-matrix.csv";
    private static final String CELERIO_FIXTURE = "classpath:xsd-compat/celerio-complete.xml";
    private static final String CELERIO_ELEMENT_CONFIGURATION_FIXTURE =
            "classpath:xsd-compat/celerio-configuration-elements.xml";
    private static final String METADATA_FIXTURE = "classpath:xsd-compat/metadata-complete.xml";
    private static final String PACK_FIXTURE = "classpath:xsd-compat/celerioPack-complete.xml";
    private static final String COMPLEX_TYPE = "complexType";
    private static final String SIMPLE_TYPE = "simpleType";
    private static final String ENUMERATION = "enumeration";
    private static final String ELEMENT = "element";
    private static final String ATTRIBUTE = "attribute";
    private static final String XML_SCHEMA_NAMESPACE = XMLConstants.W3C_XML_SCHEMA_NS_URI;
    private static final int EXPECTED_MATRIX_ROWS = 720;

    @Autowired
    private ApplicationContext applicationContext;

    @Autowired
    private CelerioLoader celerioLoader;

    @Autowired
    private MetadataLoader metadataLoader;

    @Autowired
    private CelerioPackConfigLoader celerioPackConfigLoader;

    /**
     * Validates every root fixture and verifies that JAXB round-trips every populated XML path.
     *
     * @throws Exception when a fixture cannot be validated, loaded, or serialized
     */
    @Test
    public void preservesCelerioConfigurationAcrossItsLoader() throws IOException, SAXException {
        Schema schema = loadSchema();
        assertRoundTrip(CELERIO_FIXTURE, celerioLoader, schema);
    }

    /**
     * Reads applicationName and rootPackage when supplied as child elements.
     *
     * @throws Exception when validation, unmarshal, or remarshal fails
     */
    @Test
    public void readsConfigurationValuesFromElements() throws Exception {
        Schema schema = loadSchema();
        String source = read(applicationContext.getResource(CELERIO_ELEMENT_CONFIGURATION_FIXTURE));
        validate(schema, source);

        Celerio celerio;
        try (InputStream input = new ByteArrayInputStream(source.getBytes(StandardCharsets.UTF_8))) {
            celerio = celerioLoader.load(input);
        }

        assertEquals("element-app", celerio.getConfiguration().getApplicationName());
        assertEquals("com.example.element", celerio.getConfiguration().getRootPackage());

        String serialized = celerioLoader.toXml(celerio);
        validate(schema, serialized);
        try (InputStream input = new ByteArrayInputStream(serialized.getBytes(StandardCharsets.UTF_8))) {
            Celerio roundTrip = celerioLoader.load(input);
            assertEquals("element-app", roundTrip.getConfiguration().getApplicationName());
            assertEquals("com.example.element", roundTrip.getConfiguration().getRootPackage());
        }
    }

    /**
     * Preserves all metadata fields across the production metadata loader.
     *
     * @throws IOException when the fixture cannot be read
     * @throws SAXException when the fixture violates the schema
     */
    @Test
    public void preservesMetadataAcrossItsLoader() throws IOException, SAXException {
        assertRoundTrip(METADATA_FIXTURE, metadataLoader, loadSchema());
    }

    /**
     * Preserves all pack fields across the production pack loader.
     *
     * @throws IOException when the fixture cannot be read
     * @throws SAXException when the fixture violates the schema
     */
    @Test
    public void preservesPackConfigurationAcrossItsLoader() throws IOException, SAXException {
        assertRoundTrip(PACK_FIXTURE, celerioPackConfigLoader, loadSchema());
    }

    /**
     * Confirms that the binding matrix accounts for each schema declaration and maps to Java.
     *
     * @throws Exception when schema or model metadata cannot be inspected
     */
    @Test
    public void coversEverySchemaDeclarationAndJavaEnumValue() throws IOException, SAXException,
            IntrospectionException, ClassNotFoundException {
        Resource schemaResource = applicationContext.getResource(SCHEMA_RESOURCE);
        Document schemaDocument = parse(read(schemaResource));
        Map<String, String[]> schemaDetails = new HashMap<>();
        Set<String> declarations = collectSchemaDeclarations(schemaDocument, schemaDetails);
        List<String[]> matrixRows = readMatrix();
        Set<String> matrixDeclarations = new HashSet<>();
        Map<String, String[]> rowsByLocator = new HashMap<>();
        Map<String, Set<String>> enumValuesByType = new HashMap<>();

        assertEquals("Unexpected schema matrix size", EXPECTED_MATRIX_ROWS, matrixRows.size());

        for (String[] row : matrixRows) {
            String kind = row[0];
            String locator = row[1];
            String javaTypeName = row[4];
            String javaProperty = row[5];
            assertFalse("Unresolved Java mapping for " + locator, "UNRESOLVED".equals(javaTypeName));
            matrixDeclarations.add(locator);
            rowsByLocator.put(locator, row);

            Class<?> javaType = Class.forName(javaTypeName);
            if (COMPLEX_TYPE.equals(kind)) {
                assertFalse("Complex type mapped to enum: " + locator, javaType.isEnum());
            } else if (SIMPLE_TYPE.equals(kind)) {
                assertTrue("Simple type is not backed by a Java enum: " + locator, javaType.isEnum());
            } else if (ENUMERATION.equals(kind)) {
                enumValuesByType.computeIfAbsent(javaTypeName, ignored -> new TreeSet<>()).add(row[2]);
            } else if ((ELEMENT.equals(kind) || ATTRIBUTE.equals(kind)) && !javaProperty.isEmpty()) {
                assertBeanPropertyExists(javaType, javaProperty, locator);
                if (ATTRIBUTE.equals(kind)) {
                    assertAttributeBinding(javaType, javaProperty, row[2], locator);
                } else if (javaProperty.endsWith("[]")) {
                    assertWrappedElementBinding(row, rowsByLocator, matrixRows);
                }
            }
            assertSchemaDetailsMatch(row, schemaDetails.get(locator));
        }

        assertEquals("Schema declarations missing from or extra in binding matrix",
                declarations, matrixDeclarations);
        assertEquals("Unexpected number of schema declarations", EXPECTED_MATRIX_ROWS, declarations.size());
        assertEveryEnumValueExistsInJava(enumValuesByType);
    }

    /**
     * Ensures the XSD validator rejects input that is outside the schema contract.
     *
     * @throws Exception when the schema or fixture cannot be read
     */
    @Test
    public void rejectsUnknownAttributesBeforeUnmarshalling() throws Exception {
        String fixture = read(applicationContext.getResource(CELERIO_FIXTURE));
        String invalidFixture = fixture.replaceFirst("<celerio\\b", "<celerio invalidAttribute=\"true\"");
        assertFalse("Could not construct a negative fixture", fixture.equals(invalidFixture));

        try {
            validate(loadSchema(), invalidFixture);
            fail("The schema validator accepted an undeclared attribute");
        } catch (SAXException expected) {
            assertTrue(expected.getMessage().contains("invalidAttribute"));
        }
    }

    private <T> void assertRoundTrip(String resourceName, AbstractJibxLoader<T> loader, Schema schema)
            throws IOException, SAXException {
        String source = read(applicationContext.getResource(resourceName));
        validate(schema, source);

        T value;
        try (InputStream input = new ByteArrayInputStream(source.getBytes(StandardCharsets.UTF_8))) {
            value = loader.load(input);
        }

        String serialized = loader.toXml(value);
        List<String> differences = compareXmlContent(source, serialized);
        try {
            validate(schema, serialized);
        } catch (SAXException exception) {
            differences.add("Serialized XML violates the schema: " + exception.getMessage());
        }
        List<String> displayedDifferences = differences.subList(0, Math.min(10, differences.size()));
        assertTrue("JAXB changed or dropped XML data from " + resourceName + " (" + differences.size()
                + " differences): " + displayedDifferences, differences.isEmpty());
    }

    private List<String> compareXmlContent(String source, String serialized)
            throws IOException, SAXException {
        Document input = parse(source);
        Document output = parse(serialized);
        Map<String, String> inputValues = collectValues(input.getDocumentElement());
        Map<String, String> outputValues = collectValues(output.getDocumentElement());
        Set<String> inputElements = collectElementPaths(input.getDocumentElement());
        Set<String> outputElements = collectElementPaths(output.getDocumentElement());
        Set<String> missingElements = new TreeSet<>(inputElements);
        List<String> missingValues = new ArrayList<>();
        missingElements.removeAll(outputElements);

        for (Map.Entry<String, String> entry : inputValues.entrySet()) {
            if (!entry.getValue().equals(outputValues.get(entry.getKey()))) {
                missingValues.add(entry.getKey() + "=" + entry.getValue());
            }
        }

        List<String> differences = new ArrayList<>();
        if (!missingElements.isEmpty()) {
            differences.add(describe("dropped elements", missingElements));
        }
        if (!missingValues.isEmpty()) {
            differences.add(describe("dropped or changed values", missingValues));
        }
        return differences;
    }

    private String describe(String label, java.util.Collection<String> paths) {
        List<String> examples = paths.stream().limit(8).toList();
        return label + " (" + paths.size() + "): " + examples;
    }

    private Schema loadSchema() throws IOException, SAXException {
        SchemaFactory factory = SchemaFactory.newInstance(XML_SCHEMA_NAMESPACE);
        try (InputStream input = applicationContext.getResource(SCHEMA_RESOURCE).getInputStream()) {
            return factory.newSchema(new StreamSource(input));
        }
    }

    private void validate(Schema schema, String xml) throws IOException, SAXException {
        schema.newValidator().validate(new StreamSource(new StringReader(xml)));
    }

    private String read(Resource resource) throws IOException {
        try (InputStream input = resource.getInputStream()) {
            return new String(input.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private Document parse(String xml) throws IOException, SAXException {
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setNamespaceAware(true);
            factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            try (StringReader reader = new StringReader(xml)) {
                return factory.newDocumentBuilder().parse(new InputSource(reader));
            }
        } catch (ParserConfigurationException exception) {
            throw new IllegalStateException("Could not create an XML parser", exception);
        }
    }

    private List<String[]> readMatrix() throws IOException {
        List<String[]> rows = new ArrayList<>();
        try (InputStream input = applicationContext.getResource(MATRIX_RESOURCE).getInputStream()) {
            String content = new String(input.readAllBytes(), StandardCharsets.UTF_8);
            String[] lines = content.split("\\R");
            for (int index = 1; index < lines.length; index++) {
                if (!lines[index].isEmpty()) {
                    rows.add(lines[index].split(",", -1));
                }
            }
        }
        return rows;
    }

    private Set<String> collectSchemaDeclarations(Document document, Map<String, String[]> details) {
        Set<String> declarations = new TreeSet<>();
        Element schema = document.getDocumentElement();

        for (Element type : directChildren(schema, COMPLEX_TYPE)) {
            String typeName = type.getAttribute("name");
            declarations.add("COMPLEX:" + typeName);
            collectTypeDeclarations(type, typeName, "", declarations, details);
        }
        for (Element type : directChildren(schema, SIMPLE_TYPE)) {
            String typeName = type.getAttribute("name");
            declarations.add("SIMPLE:" + typeName);
            for (Element enumeration : descendants(type, ENUMERATION)) {
                declarations.add("ENUM:" + typeName + "/" + enumeration.getAttribute("value"));
            }
        }
        for (Element root : directChildren(schema, ELEMENT)) {
            String locator = "ELEMENT:/" + root.getAttribute("name");
            declarations.add(locator);
            details.put(locator, elementDetails(root));
        }
        return declarations;
    }

    private void collectTypeDeclarations(Element type, String owner, String prefix, Set<String> declarations,
                                         Map<String, String[]> details) {
        for (Element attribute : directChildren(type, ATTRIBUTE)) {
            String path = prefix.isEmpty() ? "@" : prefix + "/@";
            String locator = "ATTRIBUTE:" + owner + "/" + path + attribute.getAttribute("name");
            declarations.add(locator);
            details.put(locator, new String[]{"", "", attribute.hasAttribute("use") ? attribute.getAttribute("use") : "optional",
                    attribute.getAttribute("default"), attribute.getAttribute("fixed")});
        }
        for (Element compositor : directChildren(type, "sequence", "all", "choice")) {
            for (Element element : directChildren(compositor, ELEMENT)) {
                String path = prefix.isEmpty() ? element.getAttribute("name")
                        : prefix + "/" + element.getAttribute("name");
                String locator = "ELEMENT:" + owner + "/" + path;
                declarations.add(locator);
                details.put(locator, elementDetails(element));
                List<Element> inlineTypes = directChildren(element, COMPLEX_TYPE);
                if (!inlineTypes.isEmpty()) {
                    collectTypeDeclarations(inlineTypes.get(0), owner, path, declarations, details);
                }
            }
        }
    }

    private String[] elementDetails(Element element) {
        return new String[]{element.hasAttribute("minOccurs") ? element.getAttribute("minOccurs") : "1",
                element.hasAttribute("maxOccurs") ? element.getAttribute("maxOccurs") : "1", "",
                element.getAttribute("default"), element.getAttribute("fixed")};
    }

    private void assertSchemaDetailsMatch(String[] row, String[] schemaDetails) {
        if (schemaDetails == null) {
            return;
        }
        for (int detailIndex = 0; detailIndex < schemaDetails.length; detailIndex++) {
            assertEquals("XSD cardinality/default metadata differs for " + row[1],
                    schemaDetails[detailIndex], row[10 + detailIndex]);
        }
    }

    private void assertAttributeBinding(Class<?> beanType, String propertyName, String xmlName, String locator)
            throws IntrospectionException {
        XmlAttribute binding = null;
        for (PropertyDescriptor descriptor : Introspector.getBeanInfo(beanType).getPropertyDescriptors()) {
            if (descriptor.getName().equals(propertyName) && descriptor.getReadMethod() != null) {
                binding = descriptor.getReadMethod().getAnnotation(XmlAttribute.class);
                break;
            }
        }
        if (binding == null) {
            for (Class<?> type = beanType; type != null && binding == null; type = type.getSuperclass()) {
                try {
                    binding = type.getDeclaredField(propertyName).getAnnotation(XmlAttribute.class);
                } catch (NoSuchFieldException ignored) {
                    // Continue through the superclass hierarchy.
                }
            }
        }
        assertTrue("Missing @XmlAttribute for " + locator, binding != null);
        String mappedName = "##default".equals(binding.name()) ? propertyName : binding.name();
        assertEquals("Wrong XML attribute name for " + locator, xmlName, mappedName);
    }

    private void assertWrappedElementBinding(String[] itemRow, Map<String, String[]> rowsByLocator,
                                             List<String[]> matrixRows) throws IntrospectionException {
        String itemLocator = itemRow[1];
        String parentLocator = itemLocator.substring(0, itemLocator.lastIndexOf('/'));
        String[] wrapperRow = rowsByLocator.get(parentLocator);
        if (wrapperRow == null) {
            wrapperRow = matrixRows.stream().filter(row -> parentLocator.equals(row[1])).findFirst().orElse(null);
        }
        assertTrue("Missing wrapper declaration for " + itemLocator, wrapperRow != null);
        Class<?> beanType;
        try {
            beanType = Class.forName(itemRow[4]);
        } catch (ClassNotFoundException exception) {
            throw new IllegalStateException("Unknown Java type for " + itemLocator, exception);
        }
        String propertyName = wrapperRow[5];
        PropertyDescriptor descriptor = null;
        for (PropertyDescriptor candidate : Introspector.getBeanInfo(beanType).getPropertyDescriptors()) {
            if (candidate.getName().equals(propertyName)) {
                descriptor = candidate;
                break;
            }
        }
        assertTrue("Missing Java property for " + parentLocator, descriptor != null && descriptor.getReadMethod() != null);
        XmlElementWrapper wrapper = descriptor.getReadMethod().getAnnotation(XmlElementWrapper.class);
        XmlElement item = descriptor.getReadMethod().getAnnotation(XmlElement.class);
        if (wrapper == null || item == null) {
            try {
                java.lang.reflect.Field field = beanType.getDeclaredField(propertyName);
                if (wrapper == null) {
                    wrapper = field.getAnnotation(XmlElementWrapper.class);
                }
                if (item == null) {
                    item = field.getAnnotation(XmlElement.class);
                }
            } catch (NoSuchFieldException ignored) {
                // The field need not be declared on the concrete type when JAXB binds a getter.
            }
        }
        assertTrue("Missing @XmlElementWrapper for " + parentLocator, wrapper != null);
        assertTrue("Missing @XmlElement item mapping for " + itemLocator, item != null);
        assertEquals("Wrong wrapper name for " + parentLocator, wrapperRow[2], wrapper.name());
        assertEquals("Wrong item name for " + itemLocator, itemRow[2], item.name());
    }

    private List<Element> descendants(Element parent, String localName) {
        List<Element> result = new ArrayList<>();
        org.w3c.dom.NodeList children = parent.getElementsByTagNameNS(XML_SCHEMA_NAMESPACE, localName);
        for (int index = 0; index < children.getLength(); index++) {
            result.add((Element) children.item(index));
        }
        return result;
    }

    private List<Element> directChildren(Element parent, String... localNames) {
        List<Element> result = new ArrayList<>();
        for (Node node = parent.getFirstChild(); node != null; node = node.getNextSibling()) {
            if (node instanceof Element element && Arrays.asList(localNames).contains(element.getLocalName())) {
                result.add(element);
            }
        }
        return result;
    }

    private Map<String, String> collectValues(Element root) {
        Map<String, String> values = new TreeMap<>();
        collectValues(root, "", values);
        return values;
    }

    private void collectValues(Element element, String parentPath, Map<String, String> values) {
        String elementPath = elementPath(element, parentPath);
        NamedNodeMap attributes = element.getAttributes();
        for (int index = 0; index < attributes.getLength(); index++) {
            Attr attribute = (Attr) attributes.item(index);
            if (!XMLConstants.XMLNS_ATTRIBUTE_NS_URI.equals(attribute.getNamespaceURI())) {
                values.put(elementPath + "/@" + attribute.getName(), attribute.getValue());
            }
        }

        boolean hasElementChildren = false;
        for (Node node = element.getFirstChild(); node != null; node = node.getNextSibling()) {
            if (node instanceof Element) {
                hasElementChildren = true;
                break;
            }
        }
        if (!hasElementChildren && element.getTextContent() != null && !element.getTextContent().isBlank()) {
            values.put(elementPath + "/text()", element.getTextContent().trim());
        }

        Map<String, Integer> siblingIndexes = new HashMap<>();
        for (Node node = element.getFirstChild(); node != null; node = node.getNextSibling()) {
            if (node instanceof Element child) {
                String name = qualifiedName(child);
                int siblingIndex = siblingIndexes.merge(name, 1, Integer::sum);
                collectValues(child, elementPath + "/" + name + "[" + siblingIndex + "]", values);
            }
        }
    }

    private Set<String> collectElementPaths(Element root) {
        Set<String> paths = new TreeSet<>();
        collectElementPaths(root, "", paths);
        return paths;
    }

    private void collectElementPaths(Element element, String parentPath, Set<String> paths) {
        String path = elementPath(element, parentPath);
        paths.add(path);
        Map<String, Integer> siblingIndexes = new HashMap<>();
        for (Node node = element.getFirstChild(); node != null; node = node.getNextSibling()) {
            if (node instanceof Element child) {
                String name = qualifiedName(child);
                int siblingIndex = siblingIndexes.merge(name, 1, Integer::sum);
                collectElementPaths(child, path + "/" + name + "[" + siblingIndex + "]", paths);
            }
        }
    }

    private String elementPath(Element element, String parentPath) {
        String name = qualifiedName(element);
        if (!parentPath.isEmpty()) {
            return parentPath;
        }
        return "/" + name + "[1]";
    }

    private String qualifiedName(Element element) {
        return "{" + element.getNamespaceURI() + "}" + element.getLocalName();
    }

    private void assertBeanPropertyExists(Class<?> beanType, String propertyPath, String locator)
            throws IntrospectionException {
        String propertyName = propertyPath.split("[\\[/]", 2)[0];
        boolean hasReadableProperty = false;
        for (PropertyDescriptor descriptor : Introspector.getBeanInfo(beanType).getPropertyDescriptors()) {
            if (descriptor.getName().equals(propertyName) && descriptor.getReadMethod() != null) {
                hasReadableProperty = true;
                break;
            }
        }
        assertTrue("Missing Java property " + beanType.getName() + "." + propertyName + " for " + locator,
                hasReadableProperty || hasField(beanType, propertyName));
    }

    private boolean hasField(Class<?> beanType, String propertyName) {
        for (Class<?> type = beanType; type != null; type = type.getSuperclass()) {
            try {
                type.getDeclaredField(propertyName);
                return true;
            } catch (NoSuchFieldException ignored) {
                // Continue through the superclass hierarchy.
            }
        }
        return false;
    }

    private void assertEveryEnumValueExistsInJava(Map<String, Set<String>> expectedValuesByType)
            throws ClassNotFoundException {
        for (Map.Entry<String, Set<String>> entry : expectedValuesByType.entrySet()) {
            Class<?> enumType = Class.forName(entry.getKey());
            Set<String> actualValues = new TreeSet<>();
            for (Object value : enumType.getEnumConstants()) {
                actualValues.add(((Enum<?>) value).name());
            }
            assertEquals("XSD enum values do not match " + enumType.getName(),
                    entry.getValue(), actualValues);
        }
    }
}
