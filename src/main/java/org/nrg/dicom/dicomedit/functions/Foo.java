package org.nrg.dicom.dicomedit.functions;

import org.apache.commons.lang3.StringUtils;
import org.nrg.dicom.dicomedit.TagPathFactory;
import org.nrg.dicom.mizer.objects.DicomObjectI;
import org.nrg.dicom.mizer.tags.TagPath;

import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;

public class Foo {

    public interface DicomValueMapper {
        DicomObjectI map( DicomObjectI dicomObject);
    }

    public interface DicomMappedValueFactory <R> {
        R map( DicomObjectI dicomObject);
    }

    public abstract class ValueFactory <T, U, R> implements DicomMappedValueFactory<R> {
        T key;
        U value;
        BiFunction<T,U,R> mappingFunction;

        public ValueFactory( T key, U value, BiFunction<T,U,R> mappingFunction) {
            this.key = key;
            this.value = value;
            this.mappingFunction = mappingFunction;
        }

        public R map( DicomObjectI dicomObject) {
            return lookup(  key, value, mappingFunction, dicomObject);
        }

        abstract R lookup( T key, U value, BiFunction<T,U,R> mappingFunction, DicomObjectI dicomObject);
    }

    public class TagPathValueFactory extends ValueFactory <String, TagPath, String>{
        public TagPathValueFactory(String key, TagPath value, BiFunction<String, TagPath, String> mappingFunction) {
            super(key, value, mappingFunction);
        }

        @Override
        String lookup(String key, TagPath tp, BiFunction<String, TagPath, String> mappingFunction, DicomObjectI dicomObject) {
            return ( dicomObject.contains( tp))? mappingFunction.apply(key, tp): null;
        }
    }

    public class TagPathListValueFactory extends ValueFactory <String, List<TagPath>, String>{
        public TagPathListValueFactory(String key, List<TagPath> value, BiFunction<String, List<TagPath>, String> mappingFunction) {
            super(key, value, mappingFunction);
        }

        @Override
        String lookup(String key, List<TagPath> tp, BiFunction<String, List<TagPath>, String> mappingFunction, DicomObjectI dicomObject) {
            return  mappingFunction.apply(key, tp);
        }
    }

    public abstract class ValueMapper <T,U,R> implements DicomValueMapper {
        T key;
        U value;
        BiFunction<T,U,R> mappingFunction;

        public ValueMapper(T key, U value, BiFunction<T,U,R> mappingFunction) {
            this.key = key;
            this.value = value;
            this.mappingFunction = mappingFunction;
        }
        public DicomObjectI map( DicomObjectI dicomObject) {
            return map2(key, value, mappingFunction, dicomObject);
        }
         DicomObjectI map2( T key, U value, BiFunction<T,U,R> mappingFunction,  DicomObjectI dicomObject) {
            return modify( key, value, mappingFunction, dicomObject);
         }
        abstract DicomObjectI modify( T key, U value, BiFunction<T,U,R> mappingFunction, DicomObjectI dicomObject);
    }


    public class TagPathValueMapper extends ValueMapper< String, TagPath, String> {

        public TagPathValueMapper(String key, TagPath tagPath, BiFunction<String, TagPath, String> mappingFunction) {
            super(key, tagPath, mappingFunction);
        }

        public DicomObjectI modify( String key, TagPath tagPath, BiFunction<String, TagPath, String> mappingFunction, DicomObjectI dicomObject) {
            String mappedValue = mappingFunction.apply(key, tagPath);
            if(StringUtils.isNotBlank( mappedValue)) {
                dicomObject.putString( tagPath.getTagsAsArray(), mappedValue);
            }
            return dicomObject;
        }
    }

//    public class TagPathListValueMapper extends ValueMapper< String, List<TagPath>, Map<String,String> {
//
//        public TagPathListValueMapper(String key, List<TagPath> tagPath, BiFunction<String, List<TagPath>, Map<String,String>> mappingFunction) {
//            super(key, tagPath, mappingFunction);
//        }
//
//        public DicomObjectI modify( String key, List<TagPath> tagPath, BiFunction<String, List<TagPath>, Map<String,String>> mappingFunction, DicomObjectI dicomObject) {
//            Map<String>
//            dicomObject.putString( tagPath.getTagsAsArray(), mappingFunction.apply(key, tagPath));
//            return dicomObject;
//        }
//    }

    public class Applier {
        // (0010,0010
        String key = "foo";
        TagPath tp = TagPathFactory.createDE6Instance("");
        List<TagPath> tagPathList = null;

        DicomObjectI dicomObject = null;
        BiFunction< String, TagPath, String> mappingFunction
                = (key, tp) -> { return dicomObject.getString(tp);};

        public String apply() {
            DicomMappedValueFactory<String> valueMapper = new TagPathValueFactory( key, tp, mappingFunction);
            return valueMapper.map( dicomObject);
        }
        public String apply2() {
            DicomMappedValueFactory<String> valueMapper = new TagPathListValueFactory(key, tagPathList, new BiFunction<String, List<TagPath>, String>() {
                @Override
                public String apply(String s, List<TagPath> tagPaths) {
                    return dicomObject.getString(1);
                }
            });
            return valueMapper.map( dicomObject);
        }
        public void apply3() {
            DicomValueMapper valueMapper = new TagPathValueMapper( key, tp, mappingFunction);
            valueMapper.map( dicomObject);
        }


    }
}
