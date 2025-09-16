package nl.alliander.assessment.outgoingadapter.assessment.data.entities;

import jakarta.persistence.*;
import nl.alliander.assessment.global.enums.ApplicationType;
import nl.alliander.assessment.global.enums.DeploymentType;
import nl.alliander.assessment.global.enums.LifecyclePhase;
import nl.alliander.assessment.global.enums.ProgrammingLanguage;

@Entity
public class ApplicationEntity {
    @Id
    @Column(unique = true, nullable = false)
    public String applicationId;
    @Column(unique = true, nullable = false)
    public String name;
    @Column(nullable = true)
    @Enumerated(EnumType.STRING)
    public ApplicationType type;
    @Column(nullable = true)
    @Enumerated(EnumType.STRING)
    public LifecyclePhase lifecyclePhase;
    @Column(nullable = true)
    public int systemSize;
    @Column(nullable = true)
    @Enumerated(EnumType.STRING)
    public ProgrammingLanguage language;
    @Column(nullable = true)
    @Enumerated(EnumType.STRING)
    public DeploymentType deploymentType;

    public ApplicationEntity(String applicationId, String name, ApplicationType type, LifecyclePhase lifecyclePhase, int systemSize, ProgrammingLanguage language, DeploymentType deploymentType) {
        this.applicationId = applicationId;
        this.name = name;
        this.type = type;
        this.lifecyclePhase = lifecyclePhase;
        this.systemSize = systemSize;
        this.language = language;
        this.deploymentType = deploymentType;
    }

    protected ApplicationEntity() {
        // no args constructor
    }
}
