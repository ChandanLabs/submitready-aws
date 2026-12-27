package org.submitready;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.*;

@Service
public class CSSSEligibilityService {
 public Map<String,Object> rules() {
  Map<String,Object> r=new LinkedHashMap<>();
  r.put("schemeId","PM-USP-CSSS"); r.put("schemeName","PM-USP Central Sector Scheme of Scholarship for College and University Students");
  r.put("academicYear","2026-27"); r.put("rulePackVersion","2026-27.1"); r.put("lastReviewed",LocalDate.of(2026,12,27).toString());
  r.put("officialPortal","https://scholarships.gov.in/");
  r.put("officialFaq","https://www.education.gov.in/sites/upload_files/mhrd/files/upload_document/FAQs_PM_USP2526.pdf");
  r.put("sourceNote","Conditions transcribed from Ministry of Education PM-USP CSSS FAQ (2025-26) and current NSP AY 2026-27 notices. Reconfirm the live scheme notice before applying.");
  r.put("freshConditions",List.of("Class XII passed in the immediately preceding academic year","Above the 80th percentile in the relevant stream and board list","First year of a regular undergraduate course","Family income not above INR 450000 per year","No other scholarship or fee reimbursement","Diploma and distance/correspondence courses are not eligible","A post-Class-XII drop year makes a fresh applicant ineligible"));
  r.put("renewalConditions",List.of("Must already be a CSSS beneficiary eligible for renewal","At least 50 percent marks in the previous academic year","At least 75 percent attendance","Must not receive another scholarship"));
  r.put("importantLimitations",List.of("Top-20-percentile status must be checked against the relevant board's official list; marks alone are not enough.","Institution recognition, course mapping, board allocation and portal checks require official verification.","A readiness result is not a scholarship award or guarantee of selection."));
  return r;
 }
 public Map<String,Object> assess(JsonNode input) {
  String type=input.path("applicationType").asText("fresh").toLowerCase(Locale.ROOT);
  List<Map<String,Object>> checks=new ArrayList<>();
  if("renewal".equals(type)) {
   add(checks,"existing-award","Existing CSSS award",bool(input,"previousCsssAward"),"Renewal requires an existing CSSS award.");
   add(checks,"marks","Previous-year marks at least 50%",hasNumber(input,"previousYearPercentage")&&num(input,"previousYearPercentage")>=50,"Published renewal threshold: at least 50%.");
   add(checks,"attendance","Attendance at least 75%",hasNumber(input,"attendancePercentage")&&num(input,"attendancePercentage")>=75,"Published renewal threshold: at least 75% attendance.");
   add(checks,"other-scholarship","No other scholarship",!bool(input,"receivingOtherScholarship"),"Applicants receiving another scholarship are not eligible for renewal.");
  } else if("fresh".equals(type)) {
   add(checks,"class-xii-year","Class XII passed in immediately preceding academic year",bool(input,"classXiiPassedPreviousAcademicYear"),"Fresh applicants must have completed Class XII in the preceding academic year.");
   add(checks,"percentile","Above 80th percentile in relevant board and stream",bool(input,"above80thPercentileOfficialList"),"Must be confirmed against the relevant board's official percentile list; marks alone cannot establish it.");
   add(checks,"first-year","First year of regular undergraduate study",bool(input,"firstYearUndergraduate")&&bool(input,"regularCourse"),"Fresh applicants must be in the first year of a regular undergraduate course.");
   add(checks,"income","Family income not above INR 4.5 lakh",hasNumber(input,"annualFamilyIncome")&&num(input,"annualFamilyIncome")<=450000,"Annual family-income ceiling: INR 4,50,000.");
   add(checks,"other-scholarship","No other scholarship or fee reimbursement",!bool(input,"receivingOtherScholarship"),"Receiving another scholarship or fee reimbursement is disqualifying.");
   add(checks,"not-diploma","Not enrolled in a diploma course",!bool(input,"diplomaCourse"),"Diploma students are not eligible under CSSS.");
   add(checks,"no-drop-year","No drop year after Class XII",!bool(input,"dropYearAfterClassXii"),"The Ministry FAQ lists students who took a drop after Class XII as ineligible.");
  } else { Map<String,Object> e=new LinkedHashMap<>(); e.put("status","INVALID_INPUT"); e.put("message","applicationType must be fresh or renewal."); e.put("checks",List.of()); return e; }
  long failed=checks.stream().filter(c->"FAIL".equals(c.get("status"))).count();
  Map<String,Object> result=new LinkedHashMap<>();
  result.put("schemeId","PM-USP-CSSS"); result.put("academicYear","2026-27");
  result.put("status",failed>0?"NOT_ELIGIBLE_ON_DECLARED_FACTS":"PRELIMINARILY_READY_FOR_OFFICIAL_VERIFICATION");
  result.put("passedCount",checks.stream().filter(c->"PASS".equals(c.get("status"))).count());
  result.put("failedCount",failed); result.put("totalChecks",checks.size()); result.put("checks",checks);
  result.put("disclaimer","This pre-screen is based on applicant declarations and published conditions, not an official eligibility decision. NSP and the institute/board remain authoritative.");
  return result;
 }
 private static void add(List<Map<String,Object>> out,String id,String title,boolean pass,String detail){Map<String,Object> c=new LinkedHashMap<>();c.put("id",id);c.put("title",title);c.put("status",pass?"PASS":"FAIL");c.put("detail",detail);out.add(c);}
 private static boolean bool(JsonNode n,String k){return n.path(k).asBoolean(false);}
 private static boolean hasNumber(JsonNode n,String k){return n.has(k)&&n.get(k).isNumber();}
 private static double num(JsonNode n,String k){return n.path(k).asDouble();}
}
