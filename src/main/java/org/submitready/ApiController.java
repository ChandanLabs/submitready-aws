package org.submitready;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import java.io.IOException;
import java.util.Map;

@RestController
@CrossOrigin(origins = "https://chandanlabs.github.io")
@RequestMapping("/api")
public class ApiController {
    private final ValidationService validationService;
    private final CSSSEligibilityService csssEligibilityService;
    private final DocumentExtractionService documentExtractionService;
    private final ObjectMapper objectMapper;

    public ApiController(ValidationService validationService, CSSSEligibilityService csssEligibilityService,
                         DocumentExtractionService documentExtractionService, ObjectMapper objectMapper) {
        this.validationService = validationService;
        this.csssEligibilityService = csssEligibilityService;
        this.documentExtractionService = documentExtractionService;
        this.objectMapper = objectMapper;
    }

    @GetMapping("/health")
    public Map<String, String> health() { return Map.of("status", "ok"); }

    @PostMapping("/validate")
    public Map<String, Object> validate(@RequestBody JsonNode packet) {
        return validationService.validate(packet);
    }

    @GetMapping("/schemes/csss/rules")
    public Map<String, Object> csssRules() { return csssEligibilityService.rules(); }

    @PostMapping("/schemes/csss/assess")
    public Map<String, Object> assessCsss(@RequestBody JsonNode applicant) {
        return csssEligibilityService.assess(applicant);
    }

    @PostMapping(value = "/documents/extract", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Map<String, Object> extractDocument(@RequestPart("file") MultipartFile file) throws IOException {
        return documentExtractionService.extract(file);
    }

    @GetMapping("/demo/{kind}")
    public JsonNode demo(@PathVariable String kind) throws IOException {
        if (!kind.equals("broken") && !kind.equals("fixed")) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Demo packet not found");
        }
        String filename = "demo/application-" + kind + ".json";
        return objectMapper.readTree(new ClassPathResource(filename).getInputStream());
    }
}