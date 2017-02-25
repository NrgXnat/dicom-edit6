package org.nrg.dicom.dicomedit.annotation;

import java.lang.annotation.*;

/**
 * Created by davidmaffitt on 2/10/17.
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)  // why need this, why not just compile time?
@Inherited
public @interface DicomEditFunction {
    String FUNCTION_CLASS             = "class";
    String FUNCTION_ID                = "id";
    String FUNCTION_NAMESPACE         = "namespace";
    String FUNCTION_NAME              = "name";
    String FUNCTION_DESCRIPTION       = "description";

    /**
     * In combination with the {@link #namespace()} value, indicates the unique ID for this plugin.
     *
     * @return The ID for the plugin.
     */
    String value();

    /**
     * In combination with the {@link #value()} value, indicates the unique ID for this plugin.
     *
     * @return The namespace for the plugin.
     */
    String namespace() default "";

    /**
     * The readable name for this plugin.
     *
     * @return The name of the plugin.
     */
    String name();

    /**
     * A description for this plugin.
     *
     * @return The plugin description.
     */
    String description() default "";

}
