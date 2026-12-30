package org.submitready;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Deterministic pre-screening for the PM-USP CSSS pilot.
 *
 * This service evaluates declared facts only. It does not make an official
 * eligibility decision and deliberately distinguishes missing information
 * (REVIEW) from a declared disqualifying fact (FAIL).
 */
@Service
public class CSSSEligibilityService {

    private static final String SCHEME_ID = "PM-USP-CSSS";
    private static final String ACADEMIC_YEAR = "2026-27";

    public Map<String, Object> rules() {
        Map<String, Object> rules = new LinkedHashMap<>();
        rules.put("schemeId", SCHEME_ID);
        rules.put("schemeName", "PM-USP Central Sector Scheme of Scholarship for College and University Students");
        rules.put("academicYear", ACADEMIC_YEAR);
        rules.put("rulePackVersion", "2026-27.1");
        rules.put("lastReviewed", LocalDate.of(2026, 12, 27).toString());
        rules.put("officialPortal", "https://scholarships.gov.in/");
        rules.put("officialFaq", "https://www.education.gov.in/sites/upload_files/mhrd/files/upload_document/FAQs_PM_USP2526.pdf");
        rules.put("sourceNote", "Conditions transcribed from Ministry of Education PM-USP CSSS FAQ (2025-26) and current NSP AY 2026-27 notices. Reconfirm the live scheme notice before applying.");
        rules.put("freshConditions", List.of(
                "Class XII passed in the immediately preceding academic year",
                "Above the 80th percentile in the relevant stream and board list",
                "First year of a regular undergraduate course",
                "Family income not above INR 450000 per year",
                "No other scholarship or fee reimbursement",
                "Diploma and distance/correspondence courses are not eligible",
                "A post-Class-XII drop year makes a fresh applicant ineligible"));
        rules.put("renewalConditions", List.of(
                "Must already be a CSSS beneficiary eligible for renewal",
                "At least 50 percent marks in the previous academic year",
                "At least 75 percent attendance",
                "Must not receive another scholarship"));
        rules.put("importantLimitations", List.of(
                "Top-20-percentile status must be checked against the relevant board's official list; marks alone are not enough.",
                "Institution recognition, course mapping, board allocation and portal checks require official verification.",
                "A readiness result is not a scholarship award or guarantee."));
        return rules;
    }

    public Map<String, Object> assess(JsonNode input) {
        if (input == null || !input.isObject()) {
            return invalidInput("Request body must be a JSON object.");
        }

        String type = input.path("applicationType").asText("").trim().toLowerCase(Locale.ROOT);
        List<Map<String, Object>> checks = new ArrayList<>();

        if ("renewal".equals(type)) {
            addBooleanCheck(checks, "existing-award", "Existing CSSS award",
                    input, "previousCsssAward", true,
                    "Renewal requires an existing CSSS award.");
            addNumberCheck(checks, "marks", "Previous-year marks at least 50%",
                    input, "previousYearPercentage", 50, 100, true,
                    "Published renewal threshold: at least 50%.");
            addNumberCheck(checks, "attendance", "Attendance at least 75%",
                    input, "attendancePercentage", 0, 100, true,
                    "Published renewal threshold: at least 75% attendance.");
            addBooleanCheck(checks, "other-scholarship", "No other scholarship",
                    input, "receivingOtherScholarship", false,
                    "Applicants receiving another scholarship are not eligible for renewal.");
        } else if ("fresh".equals(type)) {
            addBooleanCheck(checks, "class-xii-year",
                    "Class XII passed in immediately preceding academic year",
                    input, "classXiiPassedPreviousAcademicYear", true,
                    "Fresh applicants must have completed Class XII in the preceding academic year.");
            addBooleanCheck(checks, "percentile",
                    "Above 80th percentile in relevant board and stream",
                    input, "above80thPercentileOfficialList", true,
                    "Must be confirmed against the relevant board's official percentile list; marks alone cannot establish it.");
            addFirstYearCourseCheck(checks, input);
            addNumberCheck(checks, "income", "Family income not above INR 4.5 lakh",
                    input, "annualFamilyIncome", 0, Double.MAX_VALUE, false,
                    "Annual family-income ceiling: INR 4,50,000.");
            addBooleanCheck(checks, "other-scholarship",
                    "No other scholarship or fee reimbursement",
                    input, "receivingOtherScholarship", false,
                    "Receiving another scholarship or fee reimbursement is disqualifying.");
            addBooleanCheck(checks, "not-diploma", "Not enrolled in a diploma course",
                    input, "diplomaCourse", false,
                    "Diploma students are not eligible under CSSS.");
            addBooleanCheck(checks, "no-drop-year", "No drop year after Class XII",
                    input, "dropYearAfterClassXii", false,
                    "The Ministry FAQ lists students who took a drop after Class XII as ineligible.");
        } else {
            return invalidInput("applicationType must be either 'fresh' or 'renewal'.");
        }

        long passed = count(checks, "PASS");
        long failed = count(checks, "FAIL");
        long review = count(checks, "REVIEW");

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("schemeId", SCHEME_ID);
        result.put("academicYear", ACADEMIC_YEAR);
        result.put("status", failed > 0 ? "NOT_ELIGIBLE_ON_DECLARED_FACTS"
                : review > 0 ? "NEEDS_MORE_INFORMATION"
                : "PRELIMINARILY_READY_FOR_OFFICIAL_VERIFICATION");
        result.put("passedCount", passed);
        result.put("failedCount", failed);
        result.put("reviewCount", review);
        result.put("totalChecks", checks.size());
        result.put("checks", checks);
        result.put("disclaimer", "This pre-screen is based on applicant declarations and published conditions, not an official eligibility decision. REVIEW means information is missing or invalid; it is not a rejection. NSP and the institute/board remain authoritative.");
        return result;
    }

    private static void addFirstYearCourseCheck(List<Map<String, Object>> checks, JsonNode input) {
        JsonNode firstYear = input.get("firstYearUndergraduate");
        JsonNode regular = input.get("regularCourse");

        if (!isBoolean(firstYear) || !isBoolean(regular)) {
            add(checks, "first-year", "First year of regular undergraduate study", "REVIEW",
                    "Provide both firstYearUndergraduate and regularCourse as true/false declarations.");
            return;
        }

        boolean passed = firstYear.booleanValue() && regular.booleanValue();
        add(checks, "first-year", "First year of regular undergraduate study",
                passed ? "PASS" : "FAIL",
                "Fresh applicants must be in the first year of a regular undergraduate course.");
    }

    private static void addBooleanCheck(List<Map<String, Object>> checks, String id, String title,
                                        JsonNode input, String field, boolean expected,
                                        String detail) {
        JsonNode value = input.get(field);
        if (!isBoolean(value)) {
            add(checks, id, title, "REVIEW",
                    "Missing or invalid declaration for '" + field + "'. Provide true or false.");
            return;
        }
        add(checks, id, title, value.booleanValue() == expected ? "PASS" : "FAIL", detail);
    }

    private static void addNumberCheck(List<Map<String, Object>> checks, String id, String title,
                                       JsonNode input, String field, double minimum, double maximum,
                                       boolean percentage, String detail) {
        JsonNode value = input.get(field);
        if (value == null || !value.isNumber()) {
            add(checks, id, title, "REVIEW",
                    "Missing or invalid numeric value for '" + field + "'.");
            return;
        }

        double number = value.asDouble();
        if (!Double.isFinite(number) || number < minimum || number > maximum) {
            String range = percentage ? " between 0 and 100" : " greater than or equal to 0";
            add(checks, id, title, "REVIEW",
                    "Value for '" + field + "' must be" + range + ".");
            return;
        }

        boolean passed = percentage
                ? (id.equals("marks") ? number >= 50 : number >= 75)
                : number <= 450000;
        add(checks, id, title, passed ? "PASS" : "FAIL", detail);
    }

    private static boolean isBoolean(JsonNode value) {
        return value != null && value.isBoolean();
    }

    private static long count(List<Map<String, Object>> checks, String status) {
        return checks.stream().filter(check -> status.equals(check.get("status"))).count();
    }

    private static void add(List<Map<String, Object>> checks, String id, String title,
                            String status, String detail) {
        Map<String, Object> check = new LinkedHashMap<>();
        check.put("id", id);
        check.put("title", title);
        check.put("status", status);
        check.put("detail", detail);
        checks.add(check);
    }

    private static Map<String, Object> invalidInput(String message) {
        Map<String, Object> error = new LinkedHashMap<>();
        error.put("status", "INVALID_INPUT");
        error.put("message", message);
        error.put("checks", List.of());
        return error;
    }
}
