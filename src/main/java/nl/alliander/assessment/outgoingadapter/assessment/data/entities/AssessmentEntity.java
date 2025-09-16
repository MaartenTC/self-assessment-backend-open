package nl.alliander.assessment.outgoingadapter.assessment.data.entities;

import jakarta.persistence.*;
import lombok.Builder;
import org.hibernate.annotations.Cascade;
import org.hibernate.annotations.CascadeType;

import java.time.ZonedDateTime;
import java.util.List;

@Entity
public class AssessmentEntity {
    @Id
    public String id;
    public ZonedDateTime lastModified;
    public ZonedDateTime creationDate;
    @OneToOne
    @MapsId
    @Cascade(CascadeType.ALL)
    public ApplicationEntity application;
    @OneToMany
    @Cascade(CascadeType.ALL)
    public List<MeasurementEntity> measurements;

    protected AssessmentEntity() {
        // no args constructor
    }

    @Builder
    public AssessmentEntity(ApplicationEntity application, ZonedDateTime creationDate, ZonedDateTime lastModified, List<MeasurementEntity> measurements) {
        this.lastModified = lastModified;
        this.creationDate = creationDate;
        this.measurements = measurements;
        this.application = application;
    }
}
