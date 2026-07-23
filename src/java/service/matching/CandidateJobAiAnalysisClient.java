package service.matching;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.time.LocalDateTime;
import java.util.List;
import model.AiJobAnalysisResult;
import model.Job;
import model.Skill;
import model.cv.Certificate;
import model.cv.Cv;
import model.cv.Education;
import model.cv.Project;
import model.cv.WorkExperience;
import service.matching.extraction.GeminiAiCvExtractionClient;

public class CandidateJobAiAnalysisClient {

    private static final String OPERATION
            = "CANDIDATE_JOB_ANALYSIS";

    private final Gson gson = new Gson();

    private final GeminiAiCvExtractionClient geminiClient
            = new GeminiAiCvExtractionClient();

    public AiJobAnalysisResult analyze(
            Job job,
            Cv cv,
            List<Skill> jobSkills,
            List<Skill> cvSkills,
            List<WorkExperience> workExperiences,
            List<Project> projects,
            List<Education> educations,
            List<Certificate> certificates) throws Exception {

        if (job == null) {
            throw new IllegalArgumentException(
                    "Job không được để trống."
            );
        }

        if (cv == null) {
            throw new IllegalArgumentException(
                    "CV không được để trống."
            );
        }

        /*
         * Bước 1:
         * Tạo dữ liệu JSON đã được chia theo từng nhóm.
         */
        JsonObject inputData = buildInputData(
                job,
                cv,
                jobSkills,
                cvSkills,
                workExperiences,
                projects,
                educations,
                certificates
        );

        /*
         * Bước 2:
         * Đưa JSON vào prompt phân tích.
         */
        String prompt = buildPrompt(
                gson.toJson(inputData)
        );

        /*
         * Bước 3:
         * Gọi Gemini bằng client đã có sẵn trong project.
         */
        String aiOutput = geminiClient.generateText(
                prompt,
                OPERATION
        );

        System.out.println(
                "========== GEMINI JOB ANALYSIS =========="
        );
        System.out.println("Job ID: " + job.getJobId());
        System.out.println(aiOutput);
        System.out.println(
                "========================================="
        );

        /*
         * Bước 4:
         * Chuyển JSON Gemini thành AiJobAnalysisResult.
         */
        return parseResponse(aiOutput);
    }

    private JsonObject buildInputData(
            Job job,
            Cv cv,
            List<Skill> jobSkills,
            List<Skill> cvSkills,
            List<WorkExperience> workExperiences,
            List<Project> projects,
            List<Education> educations,
            List<Certificate> certificates) {

        JsonObject root = new JsonObject();

        root.add(
                "candidate",
                buildCandidateData(
                        cv,
                        cvSkills,
                        workExperiences,
                        projects,
                        educations,
                        certificates
                )
        );

        root.add(
                "job",
                buildJobData(job, jobSkills)
        );

        return root;
    }

    private JsonObject buildCandidateData(
            Cv cv,
            List<Skill> cvSkills,
            List<WorkExperience> workExperiences,
            List<Project> projects,
            List<Education> educations,
            List<Certificate> certificates) {

        JsonObject candidate = new JsonObject();

        /*
         * Không gửi họ tên, email, điện thoại, ngày sinh
         * vì không cần thiết cho matching.
         */
        candidate.addProperty(
                "expectedJobTitle",
                safeText(cv.getExpectedJobTitle())
        );

        candidate.addProperty(
                "careerObjective",
                safeText(cv.getCareerObjective())
        );

        candidate.add(
                "skills",
                buildSkills(cvSkills)
        );

        candidate.add(
                "workExperiences",
                buildWorkExperiences(workExperiences)
        );

        candidate.add(
                "projects",
                buildProjects(projects)
        );

        candidate.add(
                "educations",
                buildEducations(educations)
        );

        candidate.add(
                "certificates",
                buildCertificates(certificates)
        );

        return candidate;
    }

    private JsonObject buildJobData(
            Job job,
            List<Skill> jobSkills) {

        JsonObject jobData = new JsonObject();

        jobData.addProperty(
                "jobId",
                safeText(job.getJobId())
        );

        jobData.addProperty(
                "title",
                safeText(job.getTitle())
        );

        jobData.addProperty(
                "description",
                safeText(job.getDescription())
        );

        jobData.addProperty(
                "requirements",
                safeText(job.getRequirements())
        );

        jobData.addProperty(
                "experience",
                job.getExperience() == null
                        ? ""
                        : job.getExperience().toString()
        );

        jobData.addProperty(
                "education",
                job.getEducation() == null
                        ? ""
                        : job.getEducation().toString()
        );

        jobData.addProperty(
                "level",
                job.getLevel() == null
                        ? ""
                        : job.getLevel().toString()
        );

        /*
         * Các tiêu chí quan trọng do Recruiter cấu hình.
         */
        jobData.addProperty(
                "technicalImportant",
                job.isTechnicalImportant()
        );

        jobData.addProperty(
                "experienceImportant",
                job.isExperienceImportant()
        );

        jobData.addProperty(
                "projectImportant",
                job.isProjectImportant()
        );

        jobData.addProperty(
                "educationImportant",
                job.isEducationImportant()
        );

        jobData.addProperty(
                "languageImportant",
                job.isLanguageImportant()
        );

        jobData.add(
                "requiredSkills",
                buildSkills(jobSkills)
        );

        return jobData;
    }

    private JsonArray buildSkills(List<Skill> skills) {
        JsonArray result = new JsonArray();

        if (skills == null) {
            return result;
        }

        for (Skill skill : skills) {
            if (skill == null
                    || skill.getName() == null
                    || skill.getName().isBlank()) {
                continue;
            }

            JsonObject skillJson = new JsonObject();

            skillJson.addProperty(
                    "name",
                    skill.getName().trim()
            );

            skillJson.addProperty(
                    "type",
                    safeText(skill.getCategoryType())
            );

            result.add(skillJson);
        }

        return result;
    }

    private JsonArray buildWorkExperiences(
            List<WorkExperience> workExperiences) {

        JsonArray result = new JsonArray();

        if (workExperiences == null) {
            return result;
        }

        for (WorkExperience experience : workExperiences) {
            if (experience == null) {
                continue;
            }

            JsonObject item = new JsonObject();

            item.addProperty(
                    "companyName",
                    safeText(experience.getCompanyName())
            );

            item.addProperty(
                    "position",
                    safeText(experience.getPosition())
            );

            item.addProperty(
                    "description",
                    safeText(experience.getDescription())
            );

            item.addProperty(
                    "startDate",
                    formatDate(experience.getDateStart())
            );

            item.addProperty(
                    "endDate",
                    formatDate(experience.getDateEnd())
            );

            result.add(item);
        }

        return result;
    }

    private JsonArray buildProjects(
            List<Project> projects) {

        JsonArray result = new JsonArray();

        if (projects == null) {
            return result;
        }

        for (Project project : projects) {
            if (project == null) {
                continue;
            }

            JsonObject item = new JsonObject();

            item.addProperty(
                    "projectName",
                    safeText(project.getProjectName())
            );

            item.addProperty(
                    "role",
                    safeText(project.getPosition())
            );

            item.addProperty(
                    "description",
                    safeText(project.getDescription())
            );

            item.addProperty(
                    "startDate",
                    formatDate(project.getDateStart())
            );

            item.addProperty(
                    "endDate",
                    formatDate(project.getDateEnd())
            );

            result.add(item);
        }

        return result;
    }

    private JsonArray buildEducations(
            List<Education> educations) {

        JsonArray result = new JsonArray();

        if (educations == null) {
            return result;
        }

        for (Education education : educations) {
            if (education == null) {
                continue;
            }

            JsonObject item = new JsonObject();

            item.addProperty(
                    "schoolName",
                    safeText(education.getSchoolName())
            );

            item.addProperty(
                    "major",
                    safeText(education.getMajor())
            );

            item.addProperty(
                    "description",
                    safeText(education.getDescription())
            );

            item.addProperty(
                    "startDate",
                    formatDate(education.getDateStart())
            );

            item.addProperty(
                    "endDate",
                    formatDate(education.getDateEnd())
            );

            result.add(item);
        }

        return result;
    }

    private JsonArray buildCertificates(
            List<Certificate> certificates) {

        JsonArray result = new JsonArray();

        if (certificates == null) {
            return result;
        }

        for (Certificate certificate : certificates) {
            if (certificate == null) {
                continue;
            }

            JsonObject item = new JsonObject();

            item.addProperty(
                    "name",
                    safeText(certificate.getName())
            );

            item.addProperty(
                    "issueDate",
                    formatDate(certificate.getIssueDate())
            );

            result.add(item);
        }

        return result;
    }

    private String buildPrompt(String inputJson) {
        return """
Bạn là hệ thống phân tích mức độ phù hợp giữa một CV và một công việc.

Dữ liệu CV đã được hệ thống bóc tách thành các nhóm riêng:
- skills
- workExperiences
- projects
- educations
- certificates
- careerObjective

Không được xem dữ liệu này như một đoạn CV thô.
Hãy phân tích riêng từng nhóm và chỉ sử dụng bằng chứng có trong JSON.

YÊU CẦU CHUNG:

1. Không được bịa thêm kỹ năng, kinh nghiệm, dự án, học vấn hoặc chứng chỉ.
2. Không đánh giá dựa trên tên, giới tính, email, số điện thoại hoặc thông tin cá nhân.
3. Mỗi điểm phải nằm trong khoảng 0 đến 100.
4. Không tự tính overallScore. Java sẽ tính điểm tổng.
5. Trả về JSON thuần, không markdown và không giải thích ngoài JSON.

QUY TẮC PHÂN TÍCH KỸ NĂNG:

Phân loại quan hệ giữa kỹ năng của ứng viên và kỹ năng yêu cầu:

- EXACT: giống hoàn toàn hoặc là bí danh tương đương.
- VERY_RELATED: cùng hệ sinh thái hoặc chuyên môn rất gần.
- RELATED: kiến thức có thể chuyển đổi đáng kể.
- SUPPORTING: chỉ hỗ trợ công việc, không thay thế kỹ năng yêu cầu.
- UNRELATED: không có quan hệ đáng kể.

Hệ số tham khảo:

- EXACT = 1.00
- VERY_RELATED = 0.85
- RELATED = 0.60
- SUPPORTING = 0.25
- UNRELATED = 0.00

Ví dụ khi công việc yêu cầu Java:

- Java là EXACT.
- C# có thể là VERY_RELATED.
- C/C++ có thể là RELATED.
- JavaScript có thể là RELATED.
- SQL chỉ là SUPPORTING.
- Photoshop là UNRELATED.

Người có C/C++ hoặc JavaScript phải được đánh giá gần Java hơn
người chỉ có SQL.

Với mỗi kỹ năng yêu cầu:
- Chỉ lấy kỹ năng ứng viên có mức quan hệ cao nhất.
- Không cộng nhiều kỹ năng liên quan để vượt một kỹ năng EXACT.
- Kỹ năng RELATED hoặc SUPPORTING không được coi là đã đáp ứng
  hoàn toàn kỹ năng bắt buộc.
- Nếu ứng viên chỉ có kỹ năng liên quan mà không có EXACT,
  kỹ năng yêu cầu vẫn có thể nằm trong missingSkills.

matchedSkills:
- Chỉ chứa kỹ năng đáp ứng trực tiếp hoặc bí danh tương đương.

relatedSkills:
- Mỗi phần tử phải giải thích ngắn gọn theo dạng:
  "Kỹ năng CV → Kỹ năng yêu cầu (MỨC): lý do".

missingSkills:
- Chứa những kỹ năng yêu cầu chưa được đáp ứng trực tiếp.

PHÂN TÍCH KINH NGHIỆM:

Dựa trên:
- vị trí từng làm
- nhiệm vụ đã thực hiện
- thời gian làm việc
- kết quả được mô tả
- mức độ liên quan với mô tả và yêu cầu công việc

Không được coi số năm là bằng chứng duy nhất.

PHÂN TÍCH DỰ ÁN:

Dựa trên:
- tên và mục đích dự án
- vai trò của ứng viên
- chức năng đã thực hiện
- công nghệ được đề cập
- mức độ liên quan với công việc

PHÂN TÍCH HỌC VẤN:

Dựa trên:
- trường
- chuyên ngành
- nội dung mô tả
- mức độ liên quan với công việc

PHÂN TÍCH CHỨNG CHỈ:

Dựa trên:
- tên chứng chỉ
- thời điểm cấp
- mức độ liên quan với công việc

Nếu không có chứng chỉ, không được bịa chứng chỉ.

strengths:
- Chỉ lấy điểm mạnh có bằng chứng trong CV.

improvements:
- Nêu khoảng trống cụ thể so với công việc.

learningSuggestions:
- Chỉ đề xuất nội dung liên quan trực tiếp đến khoảng trống.

Trả về đúng cấu trúc JSON sau:

{
  "skillScore": 0,
  "experienceScore": 0,
  "projectScore": 0,
  "educationScore": 0,
  "certificateScore": 0,
  "matchedSkills": [],
  "relatedSkills": [],
  "missingSkills": [],
  "relevantExperiences": [],
  "relevantProjects": [],
  "educationFindings": [],
  "certificateFindings": [],
  "strengths": [],
  "improvements": [],
  "learningSuggestions": [],
  "summary": ""
}

DỮ LIỆU ĐẦU VÀO:

""" + inputJson;
    }

    private AiJobAnalysisResult parseResponse(
            String output) throws Exception {

        String cleaned
                = GeminiAiCvExtractionClient
                        .cleanJsonOutput(output);

        if (cleaned == null || cleaned.isBlank()) {
            throw new Exception(
                    "Gemini không trả về dữ liệu phân tích."
            );
        }

        final JsonObject root;

        try {
            JsonElement parsed
                    = JsonParser.parseString(cleaned);

            if (!parsed.isJsonObject()) {
                throw new Exception(
                        "Kết quả Gemini phải là JSON object."
                );
            }

            root = parsed.getAsJsonObject();

        } catch (Exception e) {
            throw new Exception(
                    "Không thể đọc JSON do Gemini trả về.",
                    e
            );
        }

        validateRequiredFields(root);

        final AiJobAnalysisResult result;

        try {
            result = gson.fromJson(
                    root,
                    AiJobAnalysisResult.class
            );
        } catch (Exception e) {
            throw new Exception(
                    "Không thể chuyển JSON thành kết quả phân tích.",
                    e
            );
        }

        if (result == null) {
            throw new Exception(
                    "Kết quả phân tích AI bị rỗng."
            );
        }

        /*
         * Chuẩn hóa điểm để luôn nằm từ 0 đến 100.
         */
        result.setSkillScore(
                clamp(result.getSkillScore())
        );

        result.setExperienceScore(
                clamp(result.getExperienceScore())
        );

        result.setProjectScore(
                clamp(result.getProjectScore())
        );

        result.setEducationScore(
                clamp(result.getEducationScore())
        );

        result.setCertificateScore(
                clamp(result.getCertificateScore())
        );

        /*
         * Gọi lại setter để model chuyển null thành list rỗng,
         * nếu AiJobAnalysisResult của bạn có safeList trong setter.
         */
        result.setMatchedSkills(
                result.getMatchedSkills()
        );

        result.setRelatedSkills(
                result.getRelatedSkills()
        );

        result.setMissingSkills(
                result.getMissingSkills()
        );

        result.setRelevantExperiences(
                result.getRelevantExperiences()
        );

        result.setRelevantProjects(
                result.getRelevantProjects()
        );

        result.setEducationFindings(
                result.getEducationFindings()
        );

        result.setCertificateFindings(
                result.getCertificateFindings()
        );

        result.setStrengths(
                result.getStrengths()
        );

        result.setImprovements(
                result.getImprovements()
        );

        result.setLearningSuggestions(
                result.getLearningSuggestions()
        );

        if (result.getSummary() == null) {
            result.setSummary("");
        }

        return result;
    }

    private void validateRequiredFields(
            JsonObject root) throws Exception {

        requireNumber(root, "skillScore");
        requireNumber(root, "experienceScore");
        requireNumber(root, "projectScore");
        requireNumber(root, "educationScore");
        requireNumber(root, "certificateScore");

        requireArray(root, "matchedSkills");
        requireArray(root, "relatedSkills");
        requireArray(root, "missingSkills");
        requireArray(root, "relevantExperiences");
        requireArray(root, "relevantProjects");
        requireArray(root, "educationFindings");
        requireArray(root, "certificateFindings");
        requireArray(root, "strengths");
        requireArray(root, "improvements");
        requireArray(root, "learningSuggestions");

        if (!root.has("summary")
                || root.get("summary").isJsonNull()
                || !root.get("summary").isJsonPrimitive()) {
            throw new Exception(
                    "Gemini response thiếu summary hợp lệ."
            );
        }
    }

    private void requireNumber(
            JsonObject root,
            String fieldName) throws Exception {

        if (!root.has(fieldName)
                || root.get(fieldName).isJsonNull()
                || !root.get(fieldName).isJsonPrimitive()
                || !root.get(fieldName)
                        .getAsJsonPrimitive()
                        .isNumber()) {

            throw new Exception(
                    "Gemini response thiếu điểm hợp lệ: "
                    + fieldName
            );
        }
    }

    private void requireArray(
            JsonObject root,
            String fieldName) throws Exception {

        if (!root.has(fieldName)
                || root.get(fieldName).isJsonNull()
                || !root.get(fieldName).isJsonArray()) {

            throw new Exception(
                    "Gemini response thiếu danh sách hợp lệ: "
                    + fieldName
            );
        }
    }

    private double clamp(double score) {
        return Math.max(
                0,
                Math.min(100, score)
        );
    }

    private String safeText(String value) {
        return value == null
                ? ""
                : value.trim();
    }

    private String formatDate(
            LocalDateTime value) {

        return value == null
                ? ""
                : value.toLocalDate().toString();
    }
}
