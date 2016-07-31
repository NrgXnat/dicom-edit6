package edu.wustl.mir.nrg;

/**
 * Created by drm on 5/25/16.
 */
public class Value_PrivateTag extends Value {

    private String group;
    private String pvtCreatorID;
    private String element;

    public Value_PrivateTag(String group, String pvtCreatorID, String element) {
        this.group = group;
        this.pvtCreatorID = pvtCreatorID;
        this.element = element;
    }

    public String getGroup() {
        return group;
    }

    public void setGroup(String group) {
        this.group = group;
    }

    public String getPvtCreatorID() {
        return pvtCreatorID;
    }

    public void setPvtCreatorID(String pvtCreatorID) {
        this.pvtCreatorID = pvtCreatorID;
    }

    public String getElement() {
        return element;
    }

    public void setElement(String element) {
        this.element = element;
    }

    @Override
    public String toString() {
        return group + "[" + pvtCreatorID + "]" + element;
    }

    @Override
    public String asString() {
        return toString();
    }
}
