package org.apache.roller.weblogger.pojos;

import java.io.Serializable;
import java.sql.Timestamp;

/**
 * Represents publication-related metadata of a weblog entry.
 * Fixes Missing Abstraction design smell.
 */
public class PublicationMetadata implements Serializable {

    private Timestamp pubTime;
    private Timestamp updateTime;
    private WeblogEntry.PubStatus status;

    public PublicationMetadata(
            Timestamp pubTime,
            Timestamp updateTime,
            WeblogEntry.PubStatus status) {

        this.pubTime = pubTime;
        this.updateTime = updateTime;
        this.status = status;
    }

    public Timestamp getPubTime() {
        return pubTime;
    }

    public Timestamp getUpdateTime() {
        return updateTime;
    }

    public WeblogEntry.PubStatus getStatus() {
        return status;
    }
}
