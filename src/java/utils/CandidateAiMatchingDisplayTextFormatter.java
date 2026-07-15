package utils;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import model.CvMatchResult;
import model.Job;
import model.RelatedSkillMatch;

/**
 * Builds candidate-facing presentation text from the shared matching result.
 * This class reads scores and existing evidence but never changes scoring.
 */
public final class CandidateAiMatchingDisplayTextFormatter {

    private static final double HIGH_RATIO = 0.85;
    private static final double PARTIAL_RATIO = 0.60;
    private static final double LOW_PROJECT_RATIO = 0.40;
    private static final double DIRECT_PROJECT_STRENGTH_RATIO = 0.60;

    private CandidateAiMatchingDisplayTextFormatter() {
    }

    public static List<String> formatRelatedSkillItems(CvMatchResult result) {
        List<String> items = new ArrayList<>();
        if (result == null || result.getRelatedSkills() == null) {
            return items;
        }
        for (RelatedSkillMatch relation : result.getRelatedSkills()) {
            if (relation == null || clean(relation.getRequiredSkill()) == null
                    || clean(relation.getCandidateSkill()) == null) {
                continue;
            }
            items.add(buildCandidateRelatedSkillText(relation));
        }
        return items;
    }

    public static List<String> formatStrengthItems(CvMatchResult result,
            List<String> matchedTechnicalSkills,
            List<String> matchedLanguageSkills) {
        List<String> strengths = new ArrayList<>();
        double technicalRatio = rawRatio(result, "technical");
        double experienceRatio = rawRatio(result, "experience");
        double projectRatio = rawRatio(result, "project");
        double educationRatio = rawRatio(result, "education");
        double languageRatio = rawRatio(result, "language");

        if (isActive(result, "technical") && technicalRatio >= HIGH_RATIO) {
            strengths.add(buildTechnicalStrength(matchedTechnicalSkills,
                    "CV của bạn đã thể hiện phần lớn kỹ năng kỹ thuật quan trọng của vị trí"));
        } else if (isActive(result, "technical")
                && technicalRatio >= PARTIAL_RATIO) {
            strengths.add(buildTechnicalStrength(matchedTechnicalSkills,
                    "CV của bạn đã thể hiện một phần nền tảng kỹ thuật phù hợp với vị trí"));
        }

        if (isActive(result, "experience")
                && experienceRatio >= HIGH_RATIO) {
            strengths.add("Kinh nghiệm được trình bày trong CV đáp ứng tốt yêu cầu kinh nghiệm của vị trí.");
        } else if (isActive(result, "experience")
                && experienceRatio >= PARTIAL_RATIO) {
            strengths.add("Kinh nghiệm trong CV có liên quan đến vị trí, dù mức độ đáp ứng chưa đầy đủ.");
        }

        String projectEvidence = findEvidenceLine(
                result == null ? null : result.getStrengths(), "Project ");
        if (isActive(result, "project")
                && isQualifiedProjectStrength(projectEvidence, projectRatio,
                extractTechnicalMissingSkills(result))) {
            strengths.add(projectSubject(result)
                    + " cung cấp bằng chứng thực hành liên quan trực tiếp đến yêu cầu kỹ thuật của vị trí.");
        }

        if (isActive(result, "education")
                && educationRatio >= HIGH_RATIO) {
            String educationEvidence = findEvidenceLine(
                    result == null ? null : result.getStrengths(), "Học vấn ");
            strengths.add(educationEvidence == null
                    ? "Học vấn trong CV đáp ứng tốt yêu cầu nền tảng chuyên môn của vị trí."
                    : educationEvidence);
        } else if (isActive(result, "education")
                && educationRatio >= PARTIAL_RATIO) {
            strengths.add("Học vấn trong CV cung cấp một phần nền tảng chuyên môn liên quan đến vị trí.");
        }

        if (isActive(result, "language") && languageRatio >= HIGH_RATIO
                && hasItems(matchedLanguageSkills)) {
            strengths.add("Khả năng ngôn ngữ trong CV đáp ứng đầy đủ các yêu cầu ngôn ngữ của tin tuyển dụng.");
        } else if (isActive(result, "language")
                && languageRatio >= PARTIAL_RATIO
                && hasItems(matchedLanguageSkills)) {
            strengths.add("Khả năng ngôn ngữ trong CV đáp ứng một phần yêu cầu của tin tuyển dụng.");
        }

        if (strengths.isEmpty()) {
            strengths.add("CV của bạn đã cung cấp một số thông tin nền tảng, nhưng chưa có tiêu chí nào đạt mức bằng chứng nổi bật so với yêu cầu của vị trí.");
        }
        return strengths;
    }

    public static List<String> formatImprovementItems(CvMatchResult result,
            List<String> missingTechnicalSkills,
            List<String> missingLanguageSkills) {
        List<String> improvements = new ArrayList<>();
        double technicalRatio = rawRatio(result, "technical");
        double experienceRatio = rawRatio(result, "experience");
        double projectRatio = rawRatio(result, "project");
        double educationRatio = rawRatio(result, "education");
        double languageRatio = rawRatio(result, "language");

        if (isActive(result, "technical")
                && missingTechnicalSkills != null
                && missingTechnicalSkills.size() == 1) {
            String missingSkill = clean(missingTechnicalSkills.get(0));
            if (missingSkill != null) {
                improvements.add("Khoảng trống kỹ thuật chính hiện tại là "
                        + missingSkill + ". CV chưa thể hiện bằng chứng sử dụng yêu cầu này; nếu bạn đã sử dụng, hãy bổ sung project, chức năng hoặc vai trò cụ thể vào CV.");
            }
        } else if (isActive(result, "technical")
                && hasItems(missingTechnicalSkills)) {
            improvements.add(buildGroupedTechnicalGap(missingTechnicalSkills));
        } else if (isActive(result, "technical")
                && technicalRatio < PARTIAL_RATIO) {
            improvements.add("Bằng chứng kỹ thuật trong CV còn hạn chế dù không có kỹ năng nào bị xác định là thiếu hoàn toàn. Bạn nên mô tả rõ hơn cách áp dụng công nghệ trong từng project hoặc kinh nghiệm thực tế.");
        }

        boolean experienceZeroExplained = isActive(result, "experience")
                && experienceRatio == 0.0;
        if (experienceZeroExplained) {
            if (result.isExperienceImportant()) {
                improvements.add("Kinh nghiệm là tiêu chí quan trọng của tin tuyển dụng. CV chưa thể hiện kinh nghiệm làm việc, vì vậy tiêu chí này không nhận điểm.");
            } else {
                improvements.add("Tin tuyển dụng không đánh dấu kinh nghiệm là tiêu chí quan trọng. CV chưa thể hiện kinh nghiệm làm việc, nhưng tiêu chí này chỉ ảnh hưởng ở mức ưu tiên.");
            }
        }

        String projectEvidence = findEvidenceLine(
                result == null ? null : result.getStrengths(), "Project ");
        boolean projectZeroExplained = isActive(result, "project")
                && projectRatio == 0.0;
        if (projectZeroExplained) {
            improvements.add(result.isProjectImportant()
                    ? "Kinh nghiệm dự án là tiêu chí quan trọng của tin tuyển dụng. CV chưa cung cấp bằng chứng dự án đáp ứng yêu cầu, vì vậy tiêu chí này không nhận điểm."
                    : "Tin tuyển dụng không đánh dấu kinh nghiệm dự án là tiêu chí quan trọng. CV chưa cung cấp bằng chứng dự án đáp ứng yêu cầu, nhưng tiêu chí này chỉ ảnh hưởng ở mức ưu tiên.");
        } else if (isActive(result, "project") && projectEvidence != null
                && !isQualifiedProjectStrength(
                projectEvidence, projectRatio, missingTechnicalSkills)) {
            improvements.add(buildCandidateProjectAssessment(
                    projectEvidence, missingTechnicalSkills));
        } else if (isActive(result, "project")
                && projectRatio < LOW_PROJECT_RATIO) {
            improvements.add("Các project trong CV chưa thể hiện rõ mức độ liên quan trực tiếp với yêu cầu kỹ thuật của vị trí. Bạn nên bổ sung project phù hợp hoặc làm rõ vai trò, công nghệ và kết quả trong project hiện có.");
        } else if (isActive(result, "project")
                && projectRatio < PARTIAL_RATIO) {
            improvements.add("Các project trong CV có liên quan một phần đến định hướng kỹ thuật của vị trí, nhưng phần mô tả chưa làm rõ đầy đủ công nghệ hoặc framework, vai trò cá nhân và kết quả đạt được.");
        } else if (isActive(result, "project") && projectRatio < 0.80) {
            String missingSkill = missingTechnicalSkills != null
                    && missingTechnicalSkills.size() == 1
                    ? clean(missingTechnicalSkills.get(0)) : null;
            if (missingSkill != null) {
                improvements.add(projectSubject(result)
                        + " có liên quan rõ đến định hướng kỹ thuật của vị trí, nhưng chưa thể hiện kinh nghiệm với "
                        + missingSkill
                        + " và chưa làm rõ đầy đủ vai trò cá nhân, framework sử dụng và kết quả đạt được.");
            } else {
                improvements.add(projectSubject(result)
                        + " có liên quan rõ đến định hướng kỹ thuật của vị trí, nhưng chưa thể hiện đầy đủ một số framework/công nghệ yêu cầu hoặc chưa làm rõ vai trò cá nhân và kết quả đạt được.");
            }
        }

        if (!experienceZeroExplained && isActive(result, "experience")
                && experienceRatio < PARTIAL_RATIO) {
            improvements.add("Kinh nghiệm trong CV chưa cung cấp đủ bằng chứng đáp ứng trực tiếp yêu cầu của vị trí. Bạn nên làm rõ trách nhiệm, thời gian và kết quả đạt được ở từng vai trò.");
        } else if (!experienceZeroExplained
                && isActive(result, "experience")
                && experienceRatio < HIGH_RATIO) {
            improvements.add("Kinh nghiệm trong CV có liên quan nhưng chưa đáp ứng đầy đủ yêu cầu. Bạn nên bổ sung ví dụ cụ thể về công việc đã thực hiện và kết quả đạt được.");
        }

        boolean educationZeroExplained = isActive(result, "education")
                && educationRatio == 0.0;
        if (educationZeroExplained) {
            improvements.add(result.isEducationImportant()
                    ? "Học vấn là tiêu chí quan trọng của tin tuyển dụng. CV chưa cung cấp bằng chứng học vấn đáp ứng yêu cầu, vì vậy tiêu chí này không nhận điểm."
                    : "Tin tuyển dụng không đánh dấu học vấn là tiêu chí quan trọng. CV chưa cung cấp bằng chứng học vấn đáp ứng yêu cầu, nhưng tiêu chí này chỉ ảnh hưởng ở mức ưu tiên.");
        } else if (isActive(result, "education")
                && educationRatio < PARTIAL_RATIO) {
            improvements.add("Thông tin học vấn chưa thể hiện rõ nền tảng chuyên môn liên quan. Bạn nên bổ sung chuyên ngành, môn học, đồ án hoặc thành tích phù hợp nếu có.");
        } else if (isActive(result, "education")
                && educationRatio < HIGH_RATIO) {
            improvements.add("Học vấn có liên quan một phần nhưng chưa được trình bày đầy đủ. Bạn có thể làm rõ chuyên ngành, đồ án hoặc nội dung học tập sát với vị trí.");
        }

        boolean languageZeroExplained = isActive(result, "language")
                && languageRatio == 0.0;
        if (languageZeroExplained) {
            improvements.add(result.isLanguageImportant()
                    ? "Ngoại ngữ là tiêu chí quan trọng của tin tuyển dụng. CV chưa cung cấp bằng chứng ngoại ngữ đáp ứng yêu cầu, vì vậy tiêu chí này không nhận điểm."
                    : "Tin tuyển dụng không đánh dấu ngoại ngữ là tiêu chí quan trọng. CV chưa cung cấp bằng chứng ngoại ngữ đáp ứng yêu cầu, nhưng tiêu chí này chỉ ảnh hưởng ở mức ưu tiên.");
        } else if (isActive(result, "language")
                && hasItems(missingLanguageSkills)) {
            if (missingLanguageSkills.size() == 1) {
                improvements.add("CV chưa thể hiện rõ bằng chứng đáp ứng yêu cầu "
                        + missingLanguageSkills.get(0)
                        + ". Bạn nên bổ sung trình độ, chứng chỉ hoặc môi trường sử dụng thực tế nếu có.");
            } else {
                improvements.add("CV chưa cung cấp đủ bằng chứng cho một số yêu cầu ngôn ngữ của vị trí. Bạn nên bổ sung trình độ, chứng chỉ hoặc tình huống sử dụng thực tế nếu có.");
            }
        } else if (isActive(result, "language")
                && languageRatio < HIGH_RATIO) {
            improvements.add("Bằng chứng về khả năng ngôn ngữ chưa đáp ứng đầy đủ yêu cầu của vị trí. Bạn nên làm rõ trình độ hoặc kinh nghiệm sử dụng thực tế nếu có.");
        }

        if (improvements.isEmpty()) {
            improvements.add("CV của bạn không có khoảng trống lớn theo dữ liệu hiện tại. Bạn vẫn nên bổ sung số liệu, phạm vi trách nhiệm và kết quả cụ thể để tăng sức thuyết phục.");
        }
        return limit(improvements, 5);
    }

    public static List<String> formatMissingSkillItems(
            List<String> missingTechnicalSkills,
            List<String> missingLanguageSkills) {
        Set<String> seenSkills = new LinkedHashSet<>();
        List<String> technicalSkills = uniqueSkills(
                missingTechnicalSkills, seenSkills);
        List<String> languageSkills = uniqueSkills(
                missingLanguageSkills, seenSkills);
        List<String> items = new ArrayList<>();

        if (technicalSkills.size() == 1) {
            items.add("Kỹ năng kỹ thuật còn thiếu: "
                    + technicalSkills.get(0));
        } else if (technicalSkills.size() > 1) {
            Map<SkillDomain, List<String>> groupedSkills
                    = groupTechnicalSkills(technicalSkills);
            for (SkillDomain domain : SkillDomain.values()) {
                List<String> skills = groupedSkills.get(domain);
                if (skills != null && !skills.isEmpty()) {
                    items.add(domain.displayLabel + " còn thiếu: "
                            + String.join(", ", skills));
                }
            }
        }

        if (!languageSkills.isEmpty()) {
            items.add("Ngôn ngữ còn thiếu: "
                    + String.join(", ", languageSkills));
        }
        return items;
    }

    public static String formatComment(Job job, CvMatchResult result,
            List<String> missingTechnicalSkills,
            List<String> missingLanguageSkills) {
        if (result == null || result.getTotalScore() == null) {
            return "Chưa có đủ dữ liệu để đưa ra lời khuyên. Bạn nên kiểm tra và bổ sung thông tin CV trước khi thử lại.";
        }

        double totalScore = score(result.getTotalScore());
        double technicalRatio = rawRatio(result, "technical");
        double experienceRatio = rawRatio(result, "experience");
        double projectRatio = rawRatio(result, "project");
        double educationRatio = rawRatio(result, "education");
        double languageRatio = rawRatio(result, "language");
        String jobTitle = job == null ? null : clean(job.getTitle());
        String position = jobTitle == null ? "vị trí này" : "vị trí " + jobTitle;

        StringBuilder comment = new StringBuilder("CV của bạn có mức độ phù hợp ");
        if (totalScore >= 80.0) {
            comment.append("cao với ").append(position).append(". ");
        } else if (totalScore >= 50.0) {
            comment.append("trung bình với ").append(position)
                    .append("; CV đã có nền tảng liên quan nhưng còn thiếu một số bằng chứng quan trọng. ");
        } else {
            comment.append("thấp với ").append(position)
                    .append("; nền tảng hiện có có thể hữu ích nhưng chưa đủ bằng chứng trực tiếp để đáp ứng phần lớn yêu cầu. ");
        }

        String projectEvidence = findEvidenceLine(result.getStrengths(),
                "Project ");
        boolean qualifiedProject = isQualifiedProjectStrength(
                projectEvidence, projectRatio, missingTechnicalSkills);
        comment.append(buildStrongCriteriaSummary(technicalRatio,
                experienceRatio, projectRatio, educationRatio,
                languageRatio, missingLanguageSkills, qualifiedProject));
        comment.append(' ').append(buildMainGapSummary(
                missingTechnicalSkills, missingLanguageSkills,
                technicalRatio, experienceRatio, projectRatio,
                educationRatio, languageRatio, qualifiedProject, result));
        comment.append(' ').append(buildPrimaryAction(
                missingTechnicalSkills, projectRatio, technicalRatio,
                experienceRatio, result));
        if (!formatRelatedSkillItems(result).isEmpty()) {
            comment.append(" Một số kỹ năng hiện có tạo nền tảng liên quan, nhưng CV vẫn chưa chứng minh kinh nghiệm trực tiếp với kỹ năng được yêu cầu.");
        }
        return comment.toString().replaceAll("\\s{2,}", " ").trim();
    }

    private static String buildCandidateRelatedSkillText(
            RelatedSkillMatch relation) {
        String candidateSkill = relation.getCandidateSkill().trim();
        String requiredSkill = relation.getRequiredSkill().trim();
        if (isJavaToJavaScript(candidateSkill, requiredSkill)) {
            return "Java cung cấp nền tảng về tư duy lập trình và các khái niệm phát triển phần mềm có thể hỗ trợ bạn tiếp cận JavaScript. "
                    + "Tuy nhiên, Java và JavaScript là hai ngôn ngữ khác nhau và không thể thay thế trực tiếp; CV hiện chưa thể hiện kinh nghiệm JavaScript. "
                    + "Bạn nên bổ sung dự án hoặc mô tả công việc có sử dụng JavaScript nếu có.";
        }

        String foundation = relation.getRelationLevel() == null
                ? "có một số kiến thức nền tảng có thể hỗ trợ bạn tiếp cận "
                : switch (relation.getRelationLevel()) {
                    case STRONG -> "có nền tảng gần với yêu cầu và có thể hỗ trợ tốt khi bạn tiếp cận ";
                    case MODERATE -> "cung cấp một phần kiến thức nền tảng có thể hỗ trợ bạn tiếp cận ";
                    case WEAK -> "cung cấp một số khái niệm nền tảng có thể hỗ trợ bạn bước đầu tiếp cận ";
                    case EXACT -> "có nền tảng tương đương với ";
                    case NONE -> "không cung cấp đủ nền tảng để xác định mức liên quan với ";
                };
        return candidateSkill + " " + foundation + requiredSkill + ". "
                + "Tuy nhiên, " + candidateSkill + " và " + requiredSkill
                + " là hai kỹ năng hoặc công nghệ khác nhau và không thể thay thế trực tiếp; CV hiện chưa thể hiện kinh nghiệm "
                + requiredSkill + ". Bạn nên bổ sung dự án hoặc mô tả công việc có sử dụng "
                + requiredSkill + " nếu có.";
    }

    private static boolean isJavaToJavaScript(String candidateSkill,
            String requiredSkill) {
        return "java".equalsIgnoreCase(candidateSkill)
                && "javascript".equalsIgnoreCase(requiredSkill);
    }

    private static boolean isQualifiedProjectStrength(String evidence,
            double projectRatio, List<String> missingTechnicalSkills) {
        if (evidence == null
                || projectRatio < DIRECT_PROJECT_STRENGTH_RATIO
                || !hasDirectProjectEvidence(evidence)) {
            return false;
        }
        return !(isHardwareProject(evidence)
                && hasFrontendRequirement(missingTechnicalSkills));
    }

    private static boolean hasDirectProjectEvidence(String evidence) {
        String normalized = evidence.toLowerCase(Locale.ROOT);
        if (containsAny(normalized, "chỉ liên quan gián tiếp",
                "chưa phải", "một phần liên quan",
                "liên quan một phần")) {
            return false;
        }
        return containsAny(normalized, "phù hợp trực tiếp",
                "gần với yêu cầu", "kinh nghiệm frontend",
                "kinh nghiệm javascript", "sử dụng javascript",
                "phát triển frontend");
    }

    private static boolean isHardwareProject(String evidence) {
        String normalized = evidence.toLowerCase(Locale.ROOT);
        return containsAny(normalized, "rfid", "arduino", "ultra sonic",
                "ultrasonic", "servo", "iot", "cảm biến", "sensor",
                "embedded", "esp32", "raspberry", "phần cứng");
    }

    private static boolean hasFrontendRequirement(List<String> skills) {
        if (skills == null) {
            return false;
        }
        for (String skill : skills) {
            String value = clean(skill);
            if (value == null) {
                continue;
            }
            String normalized = value.toLowerCase(Locale.ROOT);
            if (containsAny(normalized, "javascript", "typescript", "react",
                    "angular", "vue", "html", "css", "frontend")
                    || "js".equals(normalized)) {
                return true;
            }
        }
        return false;
    }

    private static String buildCandidateProjectAssessment(String evidence,
            List<String> missingTechnicalSkills) {
        String subject = projectSubject(evidence);
        String missingEvidence = missingRequirementEvidence(
                missingTechnicalSkills);
        String guidance = buildProjectGuidance(missingTechnicalSkills);
        if (isHardwareProject(evidence)) {
            return subject
                    + " thể hiện kinh nghiệm triển khai một sản phẩm kỹ thuật và tích hợp phần cứng, nhưng chưa thể hiện rõ "
                    + missingEvidence
                    + " theo yêu cầu của tin tuyển dụng. " + guidance;
        }
        if (hasItems(missingTechnicalSkills)) {
            return subject
                    + " thể hiện kinh nghiệm triển khai một sản phẩm kỹ thuật, nhưng chưa thể hiện rõ "
                    + missingEvidence
                    + " theo yêu cầu của tin tuyển dụng. " + guidance;
        }
        return subject
                + " thể hiện kinh nghiệm triển khai một sản phẩm kỹ thuật, nhưng chưa có đủ bằng chứng cho thấy dự án liên quan trực tiếp đến vị trí. "
                + guidance;
    }

    private static String missingRequirementEvidence(List<String> skills) {
        List<String> values = cleanItems(skills, 4);
        if (values.isEmpty()) {
            return "kinh nghiệm trực tiếp với yêu cầu kỹ thuật của vị trí";
        }
        String skillText = joinVietnamese(values);
        return hasFrontendRequirement(values)
                ? "kinh nghiệm Frontend hoặc " + skillText
                : "kinh nghiệm trực tiếp với " + skillText;
    }

    private static String buildProjectGuidance(List<String> skills) {
        List<String> values = cleanItems(skills, 4);
        if (values.isEmpty()) {
            return "Bạn nên làm rõ công nghệ, vai trò cá nhân và kết quả của dự án gần nhất với yêu cầu vị trí.";
        }
        String skillText = joinVietnamese(values);
        if (hasFrontendRequirement(values)) {
            return "Bạn nên bổ sung dự án Frontend có sử dụng " + skillText
                    + " hoặc mô tả rõ phần việc liên quan nếu đã thực hiện.";
        }
        return "Bạn nên bổ sung dự án có sử dụng " + skillText
                + " hoặc mô tả rõ phần việc liên quan nếu đã thực hiện.";
    }

    private static List<String> extractTechnicalMissingSkills(
            CvMatchResult result) {
        List<String> skills = new ArrayList<>();
        String missing = result == null ? null : result.getMissingSkills();
        if (missing == null || missing.isBlank()) {
            return skills;
        }
        String englishPrefix = "Technical missing skills:";
        String vietnamesePrefix = "Kỹ năng kỹ thuật còn thiếu:";
        for (String line : missing.split("\\R")) {
            String value = line.trim();
            String content;
            if (value.startsWith(englishPrefix)) {
                content = value.substring(englishPrefix.length());
            } else if (value.startsWith(vietnamesePrefix)) {
                content = value.substring(vietnamesePrefix.length());
            } else {
                continue;
            }
            for (String skill : content.split(",")) {
                String item = clean(skill);
                if (item != null) {
                    skills.add(item);
                }
            }
        }
        return skills;
    }

    private static String buildTechnicalStrength(List<String> matchedSkills,
            String prefix) {
        List<String> examples = cleanItems(matchedSkills, 4);
        if (examples.isEmpty()) {
            return prefix + ".";
        }
        return prefix + ", tiêu biểu gồm " + joinVietnamese(examples) + ".";
    }

    private static String buildGroupedTechnicalGap(List<String> missingSkills) {
        Set<SkillDomain> groups = new LinkedHashSet<>();
        for (String skill : missingSkills) {
            groups.add(technicalGroup(skill));
        }
        String gapDescription;
        if (groups.isEmpty()) {
            gapDescription = "một số yêu cầu kỹ thuật quan trọng";
        } else if (groups.size() == 1) {
            gapDescription = "nhóm công nghệ "
                    + groups.iterator().next().adviceLabel;
        } else {
            List<String> groupLabels = new ArrayList<>();
            for (SkillDomain group : groups) {
                groupLabels.add(group.adviceLabel);
            }
            gapDescription = "các nhóm công nghệ "
                    + joinVietnamese(groupLabels);
        }
        return "CV còn thiếu bằng chứng thực hành với " + gapDescription
                + " được yêu cầu trong JD. Bạn nên bổ sung project liên quan hoặc mô tả rõ phần việc đã trực tiếp thực hiện nếu có.";
    }

    private static Map<SkillDomain, List<String>> groupTechnicalSkills(
            List<String> skills) {
        Map<SkillDomain, List<String>> groups = new LinkedHashMap<>();
        for (String skill : skills) {
            SkillDomain domain = technicalGroup(skill);
            groups.computeIfAbsent(domain, ignored -> new ArrayList<>())
                    .add(skill);
        }
        return groups;
    }

    private static SkillDomain technicalGroup(String value) {
        String skill = clean(value);
        if (skill == null) {
            return SkillDomain.OTHER;
        }
        String normalized = skill.toLowerCase(Locale.ROOT);
        if (containsAny(normalized, "spring", "java", "rest", "api",
                "mysql", "sql server", "postgres", "hibernate", "jpa",
                ".net", "asp.net", "node", "express", "backend")) {
            return SkillDomain.BACKEND_DATABASE;
        }
        if (containsAny(normalized, "react", "angular", "vue", "html",
                "css", "javascript", "typescript", "frontend")) {
            return SkillDomain.FRONTEND;
        }
        if (containsAny(normalized, "android", "flutter", "dart", "ios",
                "swift", "react native", "mobile")) {
            return SkillDomain.MOBILE;
        }
        if (containsAny(normalized, "docker", "kubernetes", "aws",
                "azure", "gcp", "ci/cd", "jenkins", "devops",
                "active directory", "windows server", "linux",
                "network")) {
            return SkillDomain.INFRASTRUCTURE_DEPLOYMENT;
        }
        if (containsAny(normalized, "python", "machine learning",
                "artificial intelligence", "data", "pandas",
                "tensorflow", "pytorch")
                || normalized.equals("ai")) {
            return SkillDomain.DATA_AI;
        }
        return SkillDomain.OTHER;
    }

    private static String buildStrongCriteriaSummary(double technicalRatio,
            double experienceRatio, double projectRatio,
            double educationRatio, double languageRatio,
            List<String> missingLanguageSkills,
            boolean qualifiedProject) {
        List<String> strongCriteria = new ArrayList<>();
        if (experienceRatio >= HIGH_RATIO) {
            strongCriteria.add("kinh nghiệm");
        }
        if (projectRatio >= HIGH_RATIO && qualifiedProject) {
            strongCriteria.add("project");
        }
        if (educationRatio >= HIGH_RATIO) {
            strongCriteria.add("học vấn");
        }
        if (languageRatio >= HIGH_RATIO
                && !hasItems(missingLanguageSkills)) {
            strongCriteria.add("khả năng ngôn ngữ");
        }

        StringBuilder summary = new StringBuilder();
        if (!strongCriteria.isEmpty()) {
            summary.append(capitalize(joinVietnamese(strongCriteria)))
                    .append(" đáp ứng tốt yêu cầu của tin tuyển dụng");
        } else {
            summary.append("Chưa có nhóm tiêu chí nào đạt mức đáp ứng tốt hoàn toàn");
        }
        if (technicalRatio >= HIGH_RATIO) {
            summary.append("; phần lớn kỹ năng kỹ thuật quan trọng cũng đã được thể hiện");
        } else if (technicalRatio >= PARTIAL_RATIO) {
            summary.append("; nền tảng kỹ thuật có liên quan nhưng chưa đầy đủ");
        }
        return summary.append('.').toString();
    }

    private static String buildMainGapSummary(
            List<String> missingTechnicalSkills,
            List<String> missingLanguageSkills,
            double technicalRatio, double experienceRatio,
            double projectRatio, double educationRatio,
            double languageRatio, boolean qualifiedProject,
            CvMatchResult result) {
        List<String> gaps = new ArrayList<>();
        if (isActive(result, "technical")
                && missingTechnicalSkills != null
                && missingTechnicalSkills.size() == 1) {
            gaps.add("khoảng trống kỹ thuật chính hiện tại là "
                    + missingTechnicalSkills.get(0));
        } else if (isActive(result, "technical")
                && hasItems(missingTechnicalSkills)) {
            gaps.add("CV còn thiếu bằng chứng cho một số nhóm kỹ thuật quan trọng");
        } else if (isActive(result, "technical")
                && technicalRatio < PARTIAL_RATIO) {
            gaps.add("bằng chứng áp dụng kỹ thuật thực tế còn hạn chế");
        }

        if (isActive(result, "project")
                && projectRatio < LOW_PROJECT_RATIO) {
            gaps.add("project chưa thể hiện rõ mức độ liên quan trực tiếp");
        } else if (isActive(result, "project")
                && projectRatio < PARTIAL_RATIO) {
            gaps.add("project có liên quan một phần nhưng chưa làm rõ đầy đủ công nghệ, vai trò và kết quả");
        } else if (isActive(result, "project") && !qualifiedProject) {
            gaps.add("project có điểm thành phần nhưng chưa có đủ bằng chứng liên quan trực tiếp đến yêu cầu kỹ thuật của vị trí");
        }
        if (isActive(result, "experience")
                && experienceRatio < PARTIAL_RATIO) {
            gaps.add("kinh nghiệm chưa đủ bằng chứng trực tiếp");
        }
        if (isActive(result, "education")
                && educationRatio < PARTIAL_RATIO) {
            gaps.add("nền tảng học vấn chưa được làm rõ");
        }
        if (isActive(result, "language")
                && (hasItems(missingLanguageSkills)
                || languageRatio < PARTIAL_RATIO)) {
            gaps.add("bằng chứng ngôn ngữ chưa đáp ứng yêu cầu");
        }

        if (gaps.isEmpty()) {
            return "Không có khoảng trống lớn được ghi nhận từ breakdown hiện tại.";
        }
        return capitalize(joinVietnamese(limit(gaps, 2))) + ".";
    }

    private static String buildPrimaryAction(
            List<String> missingTechnicalSkills, double projectRatio,
            double technicalRatio, double experienceRatio,
            CvMatchResult result) {
        if (isActive(result, "technical")
                && missingTechnicalSkills != null
                && missingTechnicalSkills.size() == 1) {
            return "Trước khi ứng tuyển, bạn nên bổ sung hoặc nhấn mạnh project có sử dụng "
                    + missingTechnicalSkills.get(0)
                    + " nếu có, đồng thời mô tả rõ vai trò, chức năng đã phát triển và kết quả đạt được.";
        }
        if (isActive(result, "technical")
                && hasItems(missingTechnicalSkills)) {
            return "Trước khi ứng tuyển, bạn nên ưu tiên bổ sung bằng chứng cho các nhóm kỹ thuật còn thiếu thông qua project hoặc kinh nghiệm thực tế, thay vì chỉ liệt kê tên công nghệ.";
        }
        if (isActive(result, "project") && projectRatio < 0.80) {
            return "Bạn nên làm rõ project gần nhất với JD, bao gồm vai trò cá nhân, công nghệ sử dụng và kết quả đạt được.";
        }
        if (isActive(result, "technical")
                && technicalRatio < HIGH_RATIO) {
            return "Bạn nên mô tả rõ hơn cách đã áp dụng công nghệ trong công việc hoặc project thực tế.";
        }
        if (isActive(result, "experience")
                && experienceRatio < HIGH_RATIO) {
            return "Bạn nên bổ sung ví dụ cụ thể về trách nhiệm và kết quả trong các kinh nghiệm liên quan.";
        }
        return "Bạn nên tiếp tục tăng sức thuyết phục bằng số liệu, phạm vi trách nhiệm và kết quả cụ thể trong CV.";
    }

    private static String findEvidenceLine(String text, String prefix) {
        if (text == null || text.isBlank()) {
            return null;
        }
        for (String line : text.split("\\R")) {
            String value = clean(line);
            if (value != null && value.startsWith(prefix)
                    && !containsForbiddenAudience(value)) {
                return value;
            }
        }
        return null;
    }

    private static String projectSubject(CvMatchResult result) {
        String evidence = findEvidenceLine(
                result == null ? null : result.getStrengths(), "Project ");
        if (evidence == null) {
            return "Dự án trong CV";
        }
        return projectSubject(evidence);
    }

    private static String projectSubject(String evidence) {
        String remainder = evidence.startsWith("Project ")
                ? evidence.substring("Project ".length()).trim()
                : evidence.substring("Dự án ".length()).trim();
        int end = firstPositiveIndex(remainder, ". Nội dung này", " thể hiện",
                " phù hợp", " có liên quan", " cho thấy", " chứng minh",
                " sử dụng", " gần với yêu cầu");
        String name = (end > 0 ? remainder.substring(0, end) : remainder)
                .replaceFirst("[.]$", "").trim();
        return name.isEmpty() ? "Dự án trong CV" : "Dự án " + name;
    }

    private static int firstPositiveIndex(String value, String... markers) {
        int first = -1;
        for (String marker : markers) {
            int index = value.indexOf(marker);
            if (index > 0 && (first < 0 || index < first)) {
                first = index;
            }
        }
        return first;
    }

    private static boolean containsForbiddenAudience(String value) {
        String normalized = value.toLowerCase(Locale.ROOT);
        return normalized.contains("nhà tuyển dụng")
                || normalized.contains("recruiter")
                || normalized.contains("ứng viên này");
    }

    private static boolean containsAny(String value, String... tokens) {
        for (String token : tokens) {
            if (value.contains(token)) {
                return true;
            }
        }
        return false;
    }

    private static List<String> cleanItems(List<String> values, int maximum) {
        List<String> items = new ArrayList<>();
        if (values == null) {
            return items;
        }
        for (String value : values) {
            String item = clean(value);
            if (item != null && !items.contains(item)) {
                items.add(item);
            }
            if (items.size() == maximum) {
                break;
            }
        }
        return items;
    }

    private static List<String> uniqueSkills(List<String> values,
            Set<String> seenSkills) {
        List<String> skills = new ArrayList<>();
        if (values == null) {
            return skills;
        }
        for (String value : values) {
            String skill = clean(value);
            if (skill == null) {
                continue;
            }
            String key = skill.toLowerCase(Locale.ROOT);
            if (seenSkills.add(key)) {
                skills.add(skill);
            }
        }
        return skills;
    }

    private static boolean hasItems(List<String> values) {
        return values != null && values.stream().anyMatch(
                value -> clean(value) != null);
    }

    private static List<String> limit(List<String> values, int maximum) {
        return new ArrayList<>(values.subList(0,
                Math.min(values.size(), maximum)));
    }

    private static String joinVietnamese(List<String> values) {
        if (values.isEmpty()) {
            return "";
        }
        if (values.size() == 1) {
            return values.get(0);
        }
        return String.join(", ", values.subList(0, values.size() - 1))
                + " và " + values.get(values.size() - 1);
    }

    private static String capitalize(String value) {
        if (value == null || value.isEmpty()) {
            return value;
        }
        return value.substring(0, 1).toUpperCase(Locale.ROOT)
                + value.substring(1);
    }

    private static String clean(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    private static double score(Double value) {
        return value == null ? 0.0 : Math.max(0.0, value);
    }

    private static double rawRatio(CvMatchResult result, String criterion) {
        if (result == null) {
            return 0.0;
        }
        return switch (criterion) {
            case "technical" -> result.getTechnicalRawMatchRatio();
            case "experience" -> result.getExperienceRawMatchRatio();
            case "project" -> result.getProjectRawMatchRatio();
            case "education" -> result.getEducationRawMatchRatio();
            case "language" -> result.getLanguageRawMatchRatio();
            default -> 0.0;
        };
    }

    private static boolean isActive(CvMatchResult result, String criterion) {
        if (result == null) {
            return false;
        }
        return switch (criterion) {
            case "technical" -> result.isTechnicalActive();
            case "experience" -> result.isExperienceActive();
            case "project" -> result.isProjectActive();
            case "education" -> result.isEducationActive();
            case "language" -> result.isLanguageActive();
            default -> false;
        };
    }

    private enum SkillDomain {
        BACKEND_DATABASE("Backend/Cơ sở dữ liệu",
                "backend và cơ sở dữ liệu"),
        FRONTEND("Frontend", "frontend"),
        MOBILE("Mobile", "mobile"),
        INFRASTRUCTURE_DEPLOYMENT("Hạ tầng/Triển khai",
                "triển khai và hạ tầng"),
        DATA_AI("Dữ liệu/AI", "dữ liệu và AI"),
        OTHER("Khác", "các kỹ năng khác");

        private final String displayLabel;
        private final String adviceLabel;

        private SkillDomain(String displayLabel, String adviceLabel) {
            this.displayLabel = displayLabel;
            this.adviceLabel = adviceLabel;
        }
    }
}
