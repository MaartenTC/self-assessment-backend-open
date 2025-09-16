package nl.alliander.assessment.outgoingadapter.assessment.data.entities;

import jakarta.persistence.*;

import java.time.ZonedDateTime;


@Entity
public class MeasurementEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    public String explanation;
    @Embedded
    public FindingEntity finding;
    @Embedded
    public CorrectionEntity correction;
    public ZonedDateTime creationDate;

    protected MeasurementEntity() {
        // no args constructor
    }

    public MeasurementEntity(String explanation, FindingEntity finding, ZonedDateTime creationDate) {
        this.explanation = explanation;
        this.finding = finding;
        this.creationDate = creationDate;
    }

    public MeasurementEntity(String explanation, FindingEntity finding, CorrectionEntity correction, ZonedDateTime creationDate) {
        this.explanation = explanation;
        this.finding = finding;
        this.correction = correction;
        this.creationDate = creationDate;
    }
}
