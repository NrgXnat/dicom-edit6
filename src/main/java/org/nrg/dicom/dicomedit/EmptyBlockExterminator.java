/*
 * DicomEdit: DumpVisitor
 * XNAT http://www.xnat.org
 * Copyright (c) 2017, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.dicom.dicomedit;

import org.nrg.dicom.mizer.objects.DicomElementI;
import org.nrg.dicom.mizer.objects.DicomObjectI;
import org.nrg.dicom.mizer.objects.PrivateBlock;
import org.nrg.dicom.mizer.tags.TagPath;

import java.util.*;

public class EmptyBlockExterminator extends DicomObjectTagVisitor {
    private Map<PrivateBlock,List<TagPath>> pvtBlockMap;

    @Override
    public void visit(DicomObjectI dicomObject) {
        pvtBlockMap = new HashMap<>();
        super.visit(dicomObject);
        System.out.println();
        for( PrivateBlock pb: pvtBlockMap.keySet()) {
            if( pvtBlockMap.get(pb).size() == 1) {
                dicomObject.delete( pvtBlockMap.get(pb).get(0).getTagsAsArray());
            }
        }
    }

    public void visitTag(TagPath tagPath, DicomElementI dicomElement, DicomObjectI dicomObject) {
        if( tagPath.isPrivate()) {
            PrivateBlock pb = tagPath.getPrivateBlock().orElse(null);
            if( pb != null) {
                if( pvtBlockMap.containsKey( pb)) {
                    pvtBlockMap.get( pb).add( tagPath);
                } else {
                    List<TagPath> tagPathList = new ArrayList<>();
                    tagPathList.add( tagPath);
                    pvtBlockMap.put( pb, tagPathList);
                }
            }
        }
    }

}
