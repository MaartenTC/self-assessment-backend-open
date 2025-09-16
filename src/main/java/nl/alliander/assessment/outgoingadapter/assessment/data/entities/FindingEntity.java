package nl.alliander.assessment.outgoingadapter.assessment.data.entities;

import jakarta.persistence.Embeddable;

@Embeddable
public class FindingEntity {
    public int findingId;
    public String text;
    public int risk;
    public int normId;

    protected FindingEntity() {
        // no args constructor
    }

    public FindingEntity(int findingId, String text, int risk, int normId) {
        this.findingId = findingId;
        this.text = text;
        this.risk = risk;
        this.normId = normId;
    }
}
