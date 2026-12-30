package org.submitready;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class CSSSEligibilityServiceTest {

    private final CSSSEligibilityService service = new CSSSEligibilityService();
    private final ObjectMapper mapper = new ObjectMapper();

    @Test
    void completeFreshApplicantCanReachPreliminaryReadyState() throws Exception {
        JsonNode input = mapper.readTree("""
                {
                  "applicationType":"fresh",
                  "classXiiPassedPreviousAcademicYear":true,
                  "above80thPercentileOfficialList":true,
                  "firstYearUndergraduate":true,
                  "regularCourse":true,
                  "annualFamilyIncome":300000,
                  "receivingOtherScholarship":false,
                  "diplomaCourse":false,
                  "dropYearAfterClassXii":false
                }
                """);

        Map<String, Object> result = service.assess(input);

        assertEquals("PRELIMINARILY_READY_FOR_OFFICIAL_VERIFICATION", result.get("status"));
        assertEquals(7L, result.get("passedCount"));
        assertEquals(0L, result.get("failedCount"));
        assertEquals(0L, result.get("reviewCount"));
        assertEquals(7, result.get("totalChecks"));
    }

    @Test
    void missingDeclarationsAreReviewNotAutomaticRejection() throws Exception {
        JsonNode input = mapper.readTree("""
                {"applicationType":"fresh"}
                """);

        Map<String, Object> result = service.assess(input);

        assertEquals("NEEDS_MORE_INFORMATION", result.get("status"));
        assertEquals(0L, result.get("failedCount"));
        assertEquals(7L, result.get("reviewCount"));
        assertTrue(checks(result).stream().allMatch(check -> "REVIEW".equals(check.get("status"))));
    }

    @Test
    void declaredDisqualifyingFactProducesFailure() throws Exception {
        JsonNode input = mapper.readTree("""
                {
                  "applicationType":"fresh",
                  "classXiiPassedPreviousAcademicYear":true,
                  "above80thPercentileOfficialList":true,
                  "firstYearUndergraduate":true,
                  "regularCourse":true,
                  "annualFamilyIncome":500000,
                  "receivingOtherScholarship":false,
                  "diplomaCourse":false,
                  "dropYearAfterClassXii":false
                }
                """);

        Map<String, Object> result = service.assess(input);

        assertEquals("NOT_ELIGIBLE_ON_DECLARED_FACTS", result.get("status"));
        assertEquals(1L, result.get("failedCount"));
        assertEquals("FAIL", findCheck(result, "income").get("status"));
    }

    @Test
    void outOfRangePercentageNeedsReview() throws Exception {
        JsonNode input = mapper.readTree("""
                {
                  "applicationType":"renewal",
                  "previousCsssAward":true,
                  "previousYearPercentage":140,
                  "attendancePercentage":80,
                  "receivingOtherScholarship":false
                }
                """);

        Map<String, Object> result = service.assess(input);

        assertEquals("NEEDS_MORE_INFORMATION", result.get("status"));
        assertEquals("REVIEW", findCheck(result, "marks").get("status"));
        assertEquals(1L, result.get("reviewCount"));
    }

    @Test
    void renewalThresholdsAreEvaluatedIndependently() throws Exception {
        JsonNode input = mapper.readTree("""
                {
                  "applicationType":"renewal",
                  "previousCsssAward":true,
                  "previousYearPercentage":50,
                  "attendancePercentage":74.99,
                  "receivingOtherScholarship":false
                }
                """);

        Map<String, Object> result = service.assess(input);

        assertEquals("NOT_ELIGIBLE_ON_DECLARED_FACTS", result.get("status"));
        assertEquals("PASS", findCheck(result, "marks").get("status"));
        assertEquals("FAIL", findCheck(result, "attendance").get("status"));
    }

    @Test
    void unsupportedApplicationTypeReturnsStructuredError() throws Exception {
        JsonNode input = mapper.readTree("""
                {"applicationType":"transfer"}
                """);

        Map<String, Object> result = service.assess(input);

        assertEquals("INVALID_INPUT", result.get("status"));
        assertTrue(result.containsKey("message"));
        assertTrue(checks(result).isEmpty());
    }

    @SuppressWarnings("unchecked")
    private static List<Map<String, Object>> checks(Map<String, Object> result) {
        return (List<Map<String, Object>>) result.get("checks");
    }

    private static Map<String, Object> findCheck(Map<String, Object> result, String id) {
        return checks(result).stream()
                .filter(check -> id.equals(check.get("id")))
                .findFirst()
                .orElseThrow();
    }
}
