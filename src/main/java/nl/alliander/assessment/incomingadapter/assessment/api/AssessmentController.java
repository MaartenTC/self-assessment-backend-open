package nl.alliander.assessment.incomingadapter.assessment.api;

import jakarta.validation.Valid;
import nl.alliander.assessment.incomingadapter.assessment.dto.MeasurementDTO;
import nl.alliander.assessment.incomingadapter.incomingacl.translator.DTOTranslator;
import nl.alliander.assessment.incomingadapter.application.dto.ApplicationDTO;
import nl.alliander.assessment.incomingadapter.assessment.dto.AssessmentDTO;
import nl.alliander.assessment.incomingadapter.assessment.dto.UpdateDTO;
import nl.alliander.assessment.incomingadapter.application.security.exceptions.RequestFailedException;
import nl.alliander.assessment.incomingadapter.norm.dto.NormDTO;
import nl.alliander.assessment.incomingadapter.norm.dto.NormsetDTO;
import nl.alliander.assessment.business.service.AssessmentService;
import nl.alliander.assessment.business.service.exception.NotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;


@RestController
@RequestMapping("/assessment")
public class AssessmentController {
    private final AssessmentService assessmentService;
    private final DTOTranslator translator;

    public AssessmentController(AssessmentService assessmentService, DTOTranslator translator) {
        this.assessmentService = assessmentService;
        this.translator = translator;
    }

    @PostMapping
    public ResponseEntity<AssessmentDTO> startAssessment(@Valid @RequestBody ApplicationDTO application) {
        return ResponseEntity.ok(translator.assessmentToDTO(assessmentService.startAssessment(translator.applicationDTOToApplication(application))));
    }

    @GetMapping("/csrf")
    public CsrfToken getCsrfToken(CsrfToken token) {
        return token;
    }

    @GetMapping
    public ResponseEntity<List<AssessmentDTO>> getAssessments() {
        return ResponseEntity.ok(translator.assessmentsToDTO(assessmentService.getAssessments()));
    }

    @GetMapping("/application")
    public ResponseEntity<List<ApplicationDTO>> getApplications() {
        return ResponseEntity.ok(translator.applicationsToDTO(assessmentService.getApplications()));
    }

    @GetMapping("/{applicationId:[A-z0-9-]+$}")
    public ResponseEntity<AssessmentDTO> getAssessmentByApplicationId(@PathVariable String applicationId) {
        return ResponseEntity.ok(translator.assessmentToDTO(assessmentService.getAssessmentByApplicationId(applicationId)));
    }

    @GetMapping("/application/{id:[A-z0-9-]+$}")
    public ResponseEntity<ApplicationDTO> getApplicationById(@PathVariable String id) {
        return ResponseEntity.ok(translator.applicationToDTO(assessmentService.getApplicationById(id)));
    }

    @GetMapping("/normset/{applicationId:[A-z0-9-]+$}")
    public ResponseEntity<NormsetDTO> getNormset(@PathVariable String applicationId) {
        NormsetDTO normset = translator.normsetToDTO(assessmentService.getNormset(applicationId));
        return ResponseEntity.ok(normset);
    }

    @PostMapping("/{applicationId:[A-z0-9-]+$}/norms/risk")
    public ResponseEntity<Map<Integer, Integer>> getLatestRiskByNormsAndApplicationId(@RequestBody List<NormDTO> norms, @PathVariable String applicationId) {
        /**
         * returns a map with the latest risk per normId
         *
         * @param norms : List<NormDTO>
         * @Param applicationId : String
         * @Return map with latest risk per normId : Map<Integer, Integer>
         */
        return ResponseEntity.ok(assessmentService.getRiskByNorms(applicationId, norms.stream().map(translator::normDTOToNorm).toList()));
    }

    @PutMapping
    public ResponseEntity<HttpStatus> updateAssessment(@Valid @RequestBody UpdateDTO updateDTO) {
        assessmentService.updateAssessment(updateDTO.applicationId(), translator.measurementsDTOToMeasurements(updateDTO.measurements()));
        return ResponseEntity.ok(HttpStatus.OK);
    }

    @PatchMapping("/application")
    public ResponseEntity<ApplicationDTO> updateApplicationContext(@Valid @RequestBody ApplicationDTO applicationDTO) {
        return ResponseEntity.ok(translator.applicationToDTO(assessmentService.updateApplicationContext(translator.applicationDTOToApplication(applicationDTO))));
    }

    @GetMapping("/measurement/latest/{applicationId:[A-z0-9-]+$}/{normId:[A-z0-9-]+$}")
    public ResponseEntity<MeasurementDTO> getLatestMeasurement(@PathVariable String applicationId, @PathVariable int normId) {
        return ResponseEntity.ok(translator.measurementToDTO(assessmentService.getLatestMeasurement(applicationId, normId)));
    }

    @ExceptionHandler(Exception.class)
    public ResponseStatusException exceptionHandler(Exception ex) {
        if (ex instanceof NotFoundException nfe) {
            return new ResponseStatusException(HttpStatus.NOT_FOUND, nfe.getMessage());
        }
        return new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "unknown error");
    }

    @ExceptionHandler(RequestFailedException.class)
    public ResponseStatusException exceptionHandler(RequestFailedException ex) {
        return switch (ex.getReason()) {
            case FORBIDDEN -> new ResponseStatusException(HttpStatus.FORBIDDEN, ex.getMessage());
            case NOT_MODIFIED -> new ResponseStatusException(HttpStatus.NOT_MODIFIED, ex.getMessage());
            case NOT_AUTHENTICATED, VALIDATION_FAILED_OR_ENDPOINT_SPAMMED ->
                    new ResponseStatusException(HttpStatus.UNAUTHORIZED, ex.getMessage());
            case UNKNOWN, REQUEST_FAILED, INTERRUPTED, INVALID_RESPONSE ->
                    new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, ex.getMessage());
        };
    }
}

