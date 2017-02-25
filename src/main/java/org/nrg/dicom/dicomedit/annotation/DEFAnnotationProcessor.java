package org.nrg.dicom.dicomedit.annotation;

import org.kohsuke.MetaInfServices;
import org.nrg.framework.processors.NrgAbstractAnnotationProcessor;

import javax.annotation.processing.Processor;
import javax.annotation.processing.SupportedAnnotationTypes;
import javax.lang.model.element.TypeElement;
import java.util.*;

@MetaInfServices(Processor.class)
@SupportedAnnotationTypes("org.nrg.dicom.dicomedit.annotation.DicomEditFunction")
public class DEFAnnotationProcessor extends NrgAbstractAnnotationProcessor<DicomEditFunction> {
    @Override
    protected Map<String, String> processAnnotation(final TypeElement element, final DicomEditFunction function) {
        final Map<String, String> properties = new LinkedHashMap<>();
        properties.put(DicomEditFunction.FUNCTION_ID, function.value());
        properties.put(DicomEditFunction.FUNCTION_CLASS, element.getQualifiedName().toString());
        properties.put(DicomEditFunction.FUNCTION_NAME, function.name());
        return properties;
    }

    @Override
    protected String getPropertiesName(final TypeElement element, final DicomEditFunction function) {
//        System.out.println( "Hello from getPropertiesName");
//        return String.format("META-INF/dicom-edit/functions/%s-function.properties", function.name());
        return String.format("META-INF/dicom-edit/%s-function.properties", function.name());
    }
}
