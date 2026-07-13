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

/**
 * Builds candidate-facing presentation text from the shared matching result.
 * This class reads scores and existing evidence but never changes scoring.
 */
public final class CandidateAiMatchingDisplayTextFormatter {

    private static final double TECHNICAL_MAX = 45.0;
    private static final double EXPERIENCE_MAX = 15.0;
    private static final double PROJECT_MAX = 15.0;
    private static final double EDUCATION_MAX = 10.0;
    private static final double LANGUAGE_MAX = 15.0;
    private static final double HIGH_RATIO = 0.85;
    private static final double PARTIAL_RATIO = 0.60;
    private static final double LOW_PROJECT_RATIO = 0.40;

    private CandidateAiMatchingDisplayTextFormatter() {
    }

    public static List<String> formatStrengthItems(CvMatchResult result,
            List<String> matchedTechnicalSkills,
            List<String> matchedLanguageSkills) {
        List<String> strengths = new ArrayList<>();
        double technicalRatio = ratio(score(result == null ? null
                : result.getSkillScore()), TECHNICAL_MAX);
        double experienceRatio = ratio(score(result == null ? null
                : result.getExperienceScore()), EXPERIENCE_MAX);
        double projectRatio = ratio(score(result == null ? null
                : result.getProjectScore()), PROJECT_MAX);
        double educationRatio = ratio(score(result == null ? null
                : result.getEducationScore()), EDUCATION_MAX);
        double languageRatio = ratio(score(result == null ? null
                : result.getLanguageScore()), LANGUAGE_MAX);

        if (technicalRatio >= HIGH_RATIO) {
            strengths.add(buildTechnicalStrength(matchedTechnicalSkills,
                    "CV của bạn đã thể hiện phần lớn kỹ năng kỹ thuật quan trọng của vị trí"));
        } else if (technicalRatio >= PARTIAL_RATIO) {
            strengths.add(buildTechnicalStrength(matchedTechnicalSkills,
                    "CV của bạn đã thể hiện một phần nền tảng kỹ thuật phù hợp với vị trí"));
        }

        if (experienceRatio >= HIGH_RATIO) {
            strengths.add("Kinh nghiệm được trình bày trong CV đáp ứng tốt yêu cầu kinh nghiệm của vị trí.");
        } else if (experienceRatio >= PARTIAL_RATIO) {
            strengths.add("Kinh nghiệm trong CV có liên quan đến vị trí, dù mức độ đáp ứng chưa đầy đủ.");
        }

        if (projectRatio >= PARTIAL_RATIO) {
            String projectEvidence = findEvidenceLine(
                    result == null ? null : result.getStrengths(), "Project ");
            if (projectRatio >= 0.80 && projectEvidence != null) {
                strengths.add(projectEvidence);
            } else if (projectRatio >= 0.80) {
                strengths.add("Các project trong CV phù hợp tốt với yêu cầu thực hành của vị trí.");
            } else {
                strengths.add(projectSubject(result)
                        + " có liên quan rõ đến định hướng kỹ thuật của vị trí.");
            }
        }

        if (educationRatio >= HIGH_RATIO) {
            String educationEvidence = findEvidenceLine(
                    result == null ? null : result.getStrengths(), "Học vấn ");
            strengths.add(educationEvidence == null
                    ? "Học vấn trong CV đáp ứng tốt yêu cầu nền tảng chuyên môn của vị trí."
                    : educationEvidence);
        } else if (educationRatio >= PARTIAL_RATIO) {
            strengths.add("Học vấn trong CV cung cấp một phần nền tảng chuyên môn liên quan đến vị trí.");
        }

        if (languageRatio >= HIGH_RATIO
                && hasItems(matchedLanguageSkills)) {
            strengths.add("Khả năng ngôn ngữ trong CV đáp ứng đầy đủ các yêu cầu ngôn ngữ của tin tuyển dụng.");
        } else if (languageRatio >= PARTIAL_RATIO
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
        double technicalRatio = ratio(score(result == null ? null
                : result.getSkillScore()), TECHNICAL_MAX);
        double experienceRatio = ratio(score(result == null ? null
                : result.getExperienceScore()), EXPERIENCE_MAX);
        double projectRatio = ratio(score(result == null ? null
                : result.getProjectScore()), PROJECT_MAX);
        double educationRatio = ratio(score(result == null ? null
                : result.getEducationScore()), EDUCATION_MAX);
        double languageRatio = ratio(score(result == null ? null
                : result.getLanguageScore()), LANGUAGE_MAX);

        if (missingTechnicalSkills != null
                && missingTechnicalSkills.size() == 1) {
            String missingSkill = clean(missingTechnicalSkills.get(0));
            if (missingSkill != null) {
                improvements.add("Khoảng trống kỹ thuật chính hiện tại là "
                        + missingSkill + ". CV chưa thể hiện bằng chứng sử dụng yêu cầu này; nếu bạn đã sử dụng, hãy bổ sung project, chức năng hoặc vai trò cụ thể vào CV.");
            }
        } else if (hasItems(missingTechnicalSkills)) {
            improvements.add(buildGroupedTechnicalGap(missingTechnicalSkills));
        } else if (technicalRatio < PARTIAL_RATIO) {
            improvements.add("Bằng chứng kỹ thuật trong CV còn hạn chế dù không có kỹ năng nào bị xác định là thiếu hoàn toàn. Bạn nên mô tả rõ hơn cách áp dụng công nghệ trong từng project hoặc kinh nghiệm thực tế.");
        }

        if (projectRatio < LOW_PROJECT_RATIO) {
            improvements.add("Các project trong CV chưa thể hiện rõ mức độ liên quan trực tiếp với yêu cầu kỹ thuật của vị trí. Bạn nên bổ sung project phù hợp hoặc làm rõ vai trò, công nghệ và kết quả trong project hiện có.");
        } else if (projectRatio < PARTIAL_RATIO) {
            improvements.add("Các project trong CV có liên quan một phần đến định hướng kỹ thuật của vị trí, nhưng phần mô tả chưa làm rõ đầy đủ công nghệ hoặc framework, vai trò cá nhân và kết quả đạt được.");
        } else if (projectRatio < 0.80) {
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

        if (experienceRatio < PARTIAL_RATIO) {
            improvements.add("Kinh nghiệm trong CV chưa cung cấp đủ bằng chứng đáp ứng trực tiếp yêu cầu của vị trí. Bạn nên làm rõ trách nhiệm, thời gian và kết quả đạt được ở từng vai trò.");
        } else if (experienceRatio < HIGH_RATIO) {
            improvements.add("Kinh nghiệm trong CV có liên quan nhưng chưa đáp ứng đầy đủ yêu cầu. Bạn nên bổ sung ví dụ cụ thể về công việc đã thực hiện và kết quả đạt được.");
        }

        if (educationRatio < PARTIAL_RATIO) {
            improvements.add("Thông tin học vấn chưa thể hiện rõ nền tảng chuyên môn liên quan. Bạn nên bổ sung chuyên ngành, môn học, đồ án hoặc thành tích phù hợp nếu có.");
        } else if (educationRatio < HIGH_RATIO) {
            improvements.add("Học vấn có liên quan một phần nhưng chưa được trình bày đầy đủ. Bạn có thể làm rõ chuyên ngành, đồ án hoặc nội dung học tập sát với vị trí.");
        }

        if (hasItems(missingLanguageSkills)) {
            if (missingLanguageSkills.size() == 1) {
                improvements.add("CV chưa thể hiện rõ bằng chứng đáp ứng yêu cầu "
                        + missingLanguageSkills.get(0)
                        + ". Bạn nên bổ sung trình độ, chứng chỉ hoặc môi trường sử dụng thực tế nếu có.");
            } else {
                improvements.add("CV chưa cung cấp đủ bằng chứng cho một số yêu cầu ngôn ngữ của vị trí. Bạn nên bổ sung trình độ, chứng chỉ hoặc tình huống sử dụng thực tế nếu có.");
            }
        } else if (languageRatio < HIGH_RATIO) {
            improvements.add("Bằng chứng về khả năng ngôn ngữ chưa đáp ứng đầy đủ yêu cầu của vị trí. Bạn nên làm rõ trình độ hoặc kinh nghiệm sử dụng thực tế nếu có.");
        }

        if (improvements.isEmpty()) {
            improvements.add("CV của bạn không có khoảng trống lớn theo dữ liệu hiện tại. Bạn vẫn nên bổ sung số liệu, phạm vi trách nhiệm và kết quả cụ thể để tăng sức thuyết phục.");
        }
        return limit(improvements, 3);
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
        double technicalRatio = ratio(score(result.getSkillScore()),
                TECHNICAL_MAX);
        double experienceRatio = ratio(score(result.getExperienceScore()),
                EXPERIENCE_MAX);
        double projectRatio = ratio(score(result.getProjectScore()),
                PROJECT_MAX);
        double educationRatio = ratio(score(result.getEducationScore()),
                EDUCATION_MAX);
        double languageRatio = ratio(score(result.getLanguageScore()),
                LANGUAGE_MAX);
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

        comment.append(buildStrongCriteriaSummary(technicalRatio,
                experienceRatio, projectRatio, educationRatio,
                languageRatio, missingLanguageSkills));
        comment.append(' ').append(buildMainGapSummary(
                missingTechnicalSkills, missingLanguageSkills,
                technicalRatio, experienceRatio, projectRatio,
                educationRatio, languageRatio));
        comment.append(' ').append(buildPrimaryAction(
                missingTechnicalSkills, projectRatio, technicalRatio,
                experienceRatio));
        return comment.toString().replaceAll("\\s{2,}", " ").trim();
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
            List<String> missingLanguageSkills) {
        List<String> strongCriteria = new ArrayList<>();
        if (experienceRatio >= HIGH_RATIO) {
            strongCriteria.add("kinh nghiệm");
        }
        if (projectRatio >= HIGH_RATIO) {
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
            double languageRatio) {
        List<String> gaps = new ArrayList<>();
        if (missingTechnicalSkills != null
                && missingTechnicalSkills.size() == 1) {
            gaps.add("khoảng trống kỹ thuật chính hiện tại là "
                    + missingTechnicalSkills.get(0));
        } else if (hasItems(missingTechnicalSkills)) {
            gaps.add("CV còn thiếu bằng chứng cho một số nhóm kỹ thuật quan trọng");
        } else if (technicalRatio < PARTIAL_RATIO) {
            gaps.add("bằng chứng áp dụng kỹ thuật thực tế còn hạn chế");
        }

        if (projectRatio < LOW_PROJECT_RATIO) {
            gaps.add("project chưa thể hiện rõ mức độ liên quan trực tiếp");
        } else if (projectRatio < PARTIAL_RATIO) {
            gaps.add("project có liên quan một phần nhưng chưa làm rõ đầy đủ công nghệ, vai trò và kết quả");
        } else if (projectRatio < 0.80) {
            gaps.add("project có liên quan rõ nhưng chưa thể hiện đầy đủ framework/công nghệ, vai trò và kết quả");
        }
        if (experienceRatio < PARTIAL_RATIO) {
            gaps.add("kinh nghiệm chưa đủ bằng chứng trực tiếp");
        }
        if (educationRatio < PARTIAL_RATIO) {
            gaps.add("nền tảng học vấn chưa được làm rõ");
        }
        if (hasItems(missingLanguageSkills) || languageRatio < PARTIAL_RATIO) {
            gaps.add("bằng chứng ngôn ngữ chưa đáp ứng yêu cầu");
        }

        if (gaps.isEmpty()) {
            return "Không có khoảng trống lớn được ghi nhận từ breakdown hiện tại.";
        }
        return capitalize(joinVietnamese(limit(gaps, 2))) + ".";
    }

    private static String buildPrimaryAction(
            List<String> missingTechnicalSkills, double projectRatio,
            double technicalRatio, double experienceRatio) {
        if (missingTechnicalSkills != null
                && missingTechnicalSkills.size() == 1) {
            return "Trước khi ứng tuyển, bạn nên bổ sung hoặc nhấn mạnh project có sử dụng "
                    + missingTechnicalSkills.get(0)
                    + " nếu có, đồng thời mô tả rõ vai trò, chức năng đã phát triển và kết quả đạt được.";
        }
        if (hasItems(missingTechnicalSkills)) {
            return "Trước khi ứng tuyển, bạn nên ưu tiên bổ sung bằng chứng cho các nhóm kỹ thuật còn thiếu thông qua project hoặc kinh nghiệm thực tế, thay vì chỉ liệt kê tên công nghệ.";
        }
        if (projectRatio < 0.80) {
            return "Bạn nên làm rõ project gần nhất với JD, bao gồm vai trò cá nhân, công nghệ sử dụng và kết quả đạt được.";
        }
        if (technicalRatio < HIGH_RATIO) {
            return "Bạn nên mô tả rõ hơn cách đã áp dụng công nghệ trong công việc hoặc project thực tế.";
        }
        if (experienceRatio < HIGH_RATIO) {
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
            return "Project trong CV";
        }
        String remainder = evidence.substring("Project ".length()).trim();
        int end = firstPositiveIndex(remainder, " thể hiện", " phù hợp",
                " có liên quan", " cho thấy", " chứng minh", " sử dụng");
        if (end <= 0) {
            return "Project trong CV";
        }
        return "Project " + remainder.substring(0, end).trim();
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

    private static double ratio(double value, double maximum) {
        return maximum <= 0.0 ? 0.0
                : Math.max(0.0, Math.min(1.0, value / maximum));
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
