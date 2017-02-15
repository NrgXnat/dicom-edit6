package org.nrg.dcm.edit.annotation;

import com.google.common.base.Joiner;
import org.apache.commons.lang3.StringUtils;
import org.kohsuke.MetaInfServices;
import org.nrg.dcm.edit.functions.ScriptFunction;
import org.nrg.framework.annotations.XnatDataModel;
import org.nrg.framework.annotations.XnatPlugin;
import org.nrg.framework.processors.NrgAbstractAnnotationProcessor;

import javax.annotation.processing.Processor;
import javax.annotation.processing.SupportedAnnotationTypes;
import javax.lang.model.element.TypeElement;
import java.util.*;

/**
 * Created by davidmaffitt on 2/10/17.
 */
@MetaInfServices(Processor.class)
@SupportedAnnotationTypes("org.nrg.dcm.edit.annotation.DicomEditFunction")
public class DEFAnnotationProcessor extends NrgAbstractAnnotationProcessor<DicomEditFunction> {
    @Override
    protected Map<String, String> processAnnotation(final TypeElement element, final DicomEditFunction function) {
        final Map<String, String> properties = new LinkedHashMap<>();
        properties.put(DicomEditFunction.FUNCTION_ID, function.value());
        properties.put(DicomEditFunction.FUNCTION_CLASS, element.getQualifiedName().toString());
        properties.put(DicomEditFunction.FUNCTION_NAME, function.name());
//        if (StringUtils.isNotBlank(function.namespace())) {
//            properties.put(XnatPlugin.PLUGIN_NAMESPACE, function.namespace());
//        }
//        if (StringUtils.isNotBlank(function.description())) {
//            properties.put(XnatPlugin.PLUGIN_DESCRIPTION, function.description());
//        }
//
//        final String beanName;
//        if (StringUtils.isNotBlank(function.beanName())) {
//            beanName = function.beanName();
//        } else {
//            beanName = StringUtils.uncapitalize(element.getSimpleName().toString());
//        }
//        properties.put(XnatPlugin.PLUGIN_BEAN_NAME, beanName);

//        final List<String> entityPackages = Arrays.asList(function.entityPackages());
//        if (entityPackages.size() > 0) {
//            properties.put(XnatPlugin.PLUGIN_ENTITY_PACKAGES, Joiner.on(", ").join(entityPackages));
//        }
//
//        final List<XnatDataModel> dataModels = Arrays.asList(function.dataModels());
//        for (final XnatDataModel dataModel : dataModels) {
//            final String elementPrefix = getElementPrefix(dataModel);
//            properties.put(elementPrefix + "secured", Boolean.toString(dataModel.secured()));
//            final String singular = dataModel.singular();
//            if (StringUtils.isNotBlank(singular)) {
//                properties.put(elementPrefix + "singular", singular);
//            }
//            final String plural = dataModel.plural();
//            if (StringUtils.isNotBlank(plural)) {
//                properties.put(elementPrefix + "plural", plural);
//            }
//            final String code = dataModel.code();
//            if (StringUtils.isNotBlank(code)) {
//                properties.put(elementPrefix + "code", code);
//            }
//        }

        return properties;
    }

    @Override
    protected String getPropertiesName(final TypeElement element, final DicomEditFunction function) {
//        System.out.println( "Hello from getPropertiesName");
//        return String.format("META-INF/dicom-edit/functions/%s-function.properties", function.name());
        return String.format("META-INF/dicom-edit/%s-function.properties", function.name());
    }
}
