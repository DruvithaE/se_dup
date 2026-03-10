package org.apache.roller.weblogger.pojos;

import java.util.Date;
import org.apache.roller.util.UUIDGenerator;

/**
 * Base permission class for Roller.
 */
public abstract class ObjectPermission extends RollerPermission {

    protected String  id = UUIDGenerator.generateUUID();
    protected String  userName;
    protected String  objectType;
    protected String  objectId;
    protected boolean pending = false;
    protected Date    dateCreated = new Date();
    protected String  actions;

    /**
     * Protected constructor to prevent uncontrolled instantiation
     * outside the permission hierarchy.
     */
    protected ObjectPermission() {
        super("");
    }

    /**
     * Protected constructor for subclasses within the permission framework.
     */
    protected ObjectPermission(String name) {
        super(name);
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    @Override
    public void setActions(String actions) {
        this.actions = actions;
    }

    @Override
    public String getActions() {
        return actions;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String username) {
        this.userName = username;
    }

    public String getObjectId() {
        return objectId;
    }

    public void setObjectId(String objectId) {
        this.objectId = objectId;
    }

    public Date getDateCreated() {
        return dateCreated;
    }

    public void setDateCreated(Date dateCreated) {
        this.dateCreated = dateCreated;
    }

    public boolean isPending() {
        return pending;
    }

    public void setPending(boolean pending) {
        this.pending = pending;
    }
}
