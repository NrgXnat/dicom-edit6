/*
 * dicom-edit4: org.nrg.dcm.mizer.TestMizerConfig
 * XNAT http://www.xnat.org
 * Copyright (c) 2017, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.dicom.dicomedit.mizer;

import org.nrg.dicom.dicomedit.DE6ScriptFactory;
import org.nrg.dicom.dicomedit.ScriptApplicatorFactory;
import org.nrg.dicom.dicomedit.scriptpreprocessor.ScriptPreProcessorInclude;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

@Configuration
@ComponentScan({"org.nrg.dicom.dicomedit.mizer", "org.nrg.dicom.mizer.service.impl"})
public class TestMizerConfig {

    @Bean
    public DE6ScriptFactory scriptFactory() {
        DE6ScriptFactory factory = new DE6ScriptFactory();
        factory.appendProcessor( new ScriptPreProcessorInclude());
        return factory;
    }

    @Bean
    public ScriptApplicatorFactory scriptApplicatorFactory(DE6ScriptFactory scriptFactory) {
        return new ScriptApplicatorFactory(scriptFactory);
    }

}
