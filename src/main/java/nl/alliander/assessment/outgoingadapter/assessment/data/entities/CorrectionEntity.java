package nl.alliander.assessment.outgoingadapter.assessment.data.entities;

import jakarta.persistence.Embeddable;

@Embeddable
public class CorrectionEntity {
    public String correctionComment;
    public int newRisk;

    protected CorrectionEntity() {
        // no args constructor
    }

    public CorrectionEntity(String correctionComment, int newRisk) {
        this.correctionComment = correctionComment;
        this.newRisk = newRisk;

    }
}
