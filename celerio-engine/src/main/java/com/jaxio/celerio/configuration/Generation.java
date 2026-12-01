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

package com.jaxio.celerio.configuration;

import javax.xml.bind.annotation.XmlAttribute;

import lombok.Data;

@Data
public class Generation {
    private String modelBasePrefix = "Base";
    private boolean useMavenCelerioPlugin = true;
    private String version;

    @XmlAttribute(name = "modelBasePrefix")
    public String getModelBasePrefix() {
        return modelBasePrefix;
    }

    public void setModelBasePrefix(String modelBasePrefix) {
        this.modelBasePrefix = modelBasePrefix;
    }

    public void setUseMavenCelerioPlugin(boolean useMavenCelerioPlugin) {
        this.useMavenCelerioPlugin = useMavenCelerioPlugin;
    }

    @XmlAttribute(name = "useMavenCelerioPlugin")
    public boolean isUseMavenCelerioPlugin() {
        return useMavenCelerioPlugin;
    }    @XmlAttribute(name = "version")
    public String getVersion() {
        return version;
    }


}
