package org.nrg.dicom.dicomedit.functions;

import org.apache.commons.lang3.StringUtils;
import org.nrg.dicom.dicomedit.TagPathFactory;
import org.nrg.dicom.mizer.objects.DicomObjectI;
import org.nrg.dicom.mizer.tags.TagPath;

import java.util.List;
import java.util.function.BiFunction;

public class Foo2 {

    public interface DicomValueModifier {
        DicomObjectI modify(DicomObjectI dicomObject);
    }

    public interface DicomValueExtractor <R> {
        R extract(DicomObjectI dicomObject);
    }

    public abstract class MappedDicomValueExtractor<T, U, R> implements DicomValueExtractor<R> {
        T key;
        U value;
        BiFunction<T,U,R> mappingFunction;

        public MappedDicomValueExtractor(T key, U value, BiFunction<T,U,R> mappingFunction) {
            this.key = key;
            this.value = value;
            this.mappingFunction = mappingFunction;
        }

        public R extract( DicomObjectI dicomObject) {
            return extract(  key, value, mappingFunction, dicomObject);
        }

        abstract R extract( T key, U value, BiFunction<T,U,R> mappingFunction, DicomObjectI dicomObject);
    }

    public class TagPathMappedDicomValueExtractor extends MappedDicomValueExtractor<String, TagPath, String> {
        public TagPathMappedDicomValueExtractor(String key, TagPath value, BiFunction<String, TagPath, String> mappingFunction) {
            super(key, value, mappingFunction);
        }

        @Override
        String extract(String key, TagPath tp, BiFunction<String, TagPath, String> mappingFunction, DicomObjectI dicomObject) {
            return ( dicomObject.contains( tp))? mappingFunction.apply(key, tp): null;
        }
    }

    public class TagPathListMappedDicomValueExtractor extends MappedDicomValueExtractor<String, List<TagPath>, String> {
        public TagPathListMappedDicomValueExtractor(String key, List<TagPath> tagPathList, BiFunction<String, List<TagPath>, String> mappingFunction) {
            super(key, tagPathList, mappingFunction);
        }

        @Override
        String extract(String key, List<TagPath> tagPathList, BiFunction<String, List<TagPath>, String> mappingFunction, DicomObjectI dicomObject) {
            return  mappingFunction.apply(key, tagPathList);
        }
    }

    public abstract class MappedDicomValueModifier<T,U,R> implements DicomValueModifier {
        T key;
        U value;
        BiFunction<T,U,R> mappingFunction;

        public MappedDicomValueModifier(T key, U value, BiFunction<T,U,R> mappingFunction) {
            this.key = key;
            this.value = value;
            this.mappingFunction = mappingFunction;
        }
        public DicomObjectI modify(DicomObjectI dicomObject) {
            return modify(key, value, mappingFunction, dicomObject);
        }
        abstract DicomObjectI modify( T key, U value, BiFunction<T,U,R> mappingFunction, DicomObjectI dicomObject);
    }


    public class TagPathMappedDicomValueModifier extends MappedDicomValueModifier< String, TagPath, String> {

        public TagPathMappedDicomValueModifier(String key, TagPath tagPath, BiFunction<String, TagPath, String> mappingFunction) {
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

    public class TagPathListMappedDicomValueModifier extends MappedDicomValueModifier< String, List<TagPath>, String> {

        public TagPathListMappedDicomValueModifier(String key, List<TagPath> tagPathList, BiFunction<String, List<TagPath>, String> mappingFunction) {
            super(key, tagPathList, mappingFunction);
        }

        @Override
        public DicomObjectI modify( String key, List<TagPath> tagPathList, BiFunction<String, List<TagPath>, String> mappingFunction, DicomObjectI dicomObject) {
            String mappedValue = mappingFunction.apply(key, tagPathList);
            if(StringUtils.isNotBlank( mappedValue)) {
                dicomObject.putString( tagPathList.getTagsAsArray(), mappedValue);
            }
            return dicomObject;
        }
    }

    public class Applier {
        // (0010,0010
        String key = "foo";
        TagPath tp = TagPathFactory.createDE6Instance("");
        List<TagPath> tagPathList = null;

        DicomObjectI dicomObject = null;
        BiFunction< String, TagPath, String> mappingFunction
                = (key, tp) -> { return dicomObject.getString(tp);};

        public String apply() {
            DicomValueExtractor<String> valueMapper = new TagPathMappedDicomValueExtractor( key, tp, mappingFunction);
            return valueMapper.extract( dicomObject);
        }
        public String apply2() {
            DicomValueExtractor<String> valueMapper = new TagPathListMappedDicomValueExtractor(key, tagPathList, new BiFunction<String, List<TagPath>, String>() {
                @Override
                public String apply(String s, List<TagPath> tagPaths) {
                    return dicomObject.getString(1);
                }
            });
            return valueMapper.extract( dicomObject);
        }
        public void apply3() {
            DicomValueModifier valueMapper = new TagPathMappedDicomValueModifier( key, tp, mappingFunction);
            valueMapper.modify( dicomObject);
        }


    }
}
