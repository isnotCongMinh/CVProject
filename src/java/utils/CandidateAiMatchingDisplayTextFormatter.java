package utils;

import java.util.ArrayList;
import java.util.Comparator;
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
                    || relation.getRelationLevel() == null) {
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
                    "Bạn đang có nền tảng kỹ thuật tốt và đã thể hiện phần lớn kỹ năng quan trọng của vị trí"));
        } else if (isActive(result, "technical")
                && technicalRatio >= PARTIAL_RATIO) {
            strengths.add(buildTechnicalStrength(matchedTechnicalSkills,
                    "Bạn đã có một phần nền tảng kỹ thuật phù hợp để phát triển cho vị trí này"));
        }

        if (isActive(result, "experience")
                && experienceRatio >= HIGH_RATIO) {
            strengths.add("Kinh nghiệm là một điểm mạnh trong CV của bạn và đang đáp ứng tốt yêu cầu của vị trí.");
        } else if (isActive(result, "experience")
                && experienceRatio >= PARTIAL_RATIO) {
            strengths.add("Bạn đã có kinh nghiệm liên quan đến vị trí. Hãy làm nổi bật thêm nhiệm vụ và kết quả cụ thể để tăng sức thuyết phục.");
        }

        String projectEvidence = findEvidenceLine(
                result == null ? null : result.getStrengths(), "Project ");
        if (isActive(result, "project")
                && isQualifiedProjectStrength(projectEvidence, projectRatio,
                extractTechnicalMissingSkills(result))) {
            strengths.add(isSkillBasedProjectEvidence(projectEvidence)
                    ? projectEvidence : projectSubject(result)
                    + " cho thấy bạn đã có trải nghiệm thực hành liên quan trực tiếp đến yêu cầu kỹ thuật của vị trí.");
        }

        if (isActive(result, "education")
                && educationRatio >= HIGH_RATIO) {
            String educationEvidence = findEvidenceLine(
                    result == null ? null : result.getStrengths(), "Học vấn ");
            strengths.add(educationEvidence == null
                    ? "Nền tảng học vấn của bạn phù hợp tốt với yêu cầu chuyên môn của vị trí."
                    : educationEvidence);
        } else if (isActive(result, "education")
                && educationRatio >= PARTIAL_RATIO) {
            strengths.add("Nền tảng học vấn của bạn có liên quan đến vị trí và là điểm tựa tốt để phát triển thêm.");
        }

        if (isActive(result, "language") && languageRatio >= HIGH_RATIO
                && hasItems(matchedLanguageSkills)) {
            strengths.add("Khả năng ngoại ngữ là một lợi thế trong CV của bạn và đang đáp ứng tốt yêu cầu của vị trí.");
        } else if (isActive(result, "language")
                && languageRatio >= PARTIAL_RATIO
                && hasItems(matchedLanguageSkills)) {
            strengths.add("Bạn đã có nền tảng ngoại ngữ phù hợp. Hãy bổ sung chứng chỉ hoặc tình huống sử dụng thực tế để làm điểm mạnh này rõ hơn.");
        }

        if (strengths.isEmpty()) {
            strengths.add("CV của bạn đã có nền tảng ban đầu. Để tạo ấn tượng tốt hơn, hãy ưu tiên bổ sung những thành tích, dự án và kết quả có thể đo lường được.");
        }
        return strengths;
    }

    public static List<String> formatImprovementItems(CvMatchResult result,
            List<String> missingTechnicalSkills,
            List<String> missingLanguageSkills) {
        List<String> improvements = new ArrayList<>(
                WeaknessConsistencyPolicy.requiredAssessmentItems(result));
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
                improvements.add("Kỹ năng bạn nên ưu tiên làm rõ là "
                        + missingSkill + ". Nếu đã từng sử dụng, hãy bổ sung tên dự án, chức năng bạn thực hiện và kết quả đạt được; nếu chưa có, bạn có thể xây dựng một dự án nhỏ để tạo bằng chứng thực tế.");
            }
        } else if (isActive(result, "technical")
                && hasItems(missingTechnicalSkills)) {
            improvements.add(buildGroupedTechnicalGap(missingTechnicalSkills));
        } else if (isActive(result, "technical")
                && technicalRatio < PARTIAL_RATIO) {
            improvements.add("Nền tảng kỹ thuật của bạn đã có, nhưng cách trình bày chưa cho thấy rõ mức độ sử dụng thực tế. Với mỗi công nghệ, hãy gắn nó với một dự án, nhiệm vụ và kết quả cụ thể.");
        }

        boolean experienceZeroExplained = isActive(result, "experience")
                && experienceRatio == 0.0;
        if (experienceZeroExplained) {
            if (result.isExperienceImportant()) {
                improvements.add("Kinh nghiệm là tiêu chí quan trọng của vị trí này. Hãy bổ sung công việc, kỳ thực tập, dự án thực tế hoặc hoạt động chuyên môn có liên quan, kèm vai trò và kết quả cụ thể.");
            } else {
                improvements.add("Kinh nghiệm chưa phải yêu cầu bắt buộc, nhưng thêm kỳ thực tập, dự án thực tế hoặc hoạt động chuyên môn sẽ giúp CV của bạn cạnh tranh hơn.");
            }
        }

        String projectEvidence = findEvidenceLine(
                result == null ? null : result.getStrengths(), "Project ");
        String projectWeakness = findProjectAssessment(
                result == null ? null : result.getWeaknesses());
        boolean projectZeroExplained = isActive(result, "project")
                && projectRatio == 0.0;
        if (isActive(result, "project") && projectWeakness != null) {
            improvements.add(projectWeakness);
        } else if (projectZeroExplained) {
            improvements.add(result.isProjectImportant()
                    ? "Dự án là tiêu chí quan trọng của vị trí này. Hãy bổ sung bằng chứng trong project cho các kỹ năng JD đã chọn."
                    : "Hãy bổ sung bằng chứng trong project cho các kỹ năng JD đã chọn để CV thuyết phục hơn.");
        } else if (isActive(result, "project") && projectEvidence != null
                && !isQualifiedProjectStrength(
                projectEvidence, projectRatio, missingTechnicalSkills)) {
            improvements.add("Bằng chứng kỹ năng trong project hiện mới đáp ứng một phần các kỹ năng JD đã chọn; hãy nêu rõ công nghệ hoặc kỹ năng đã thực sự sử dụng trong từng dự án.");
        } else if (isActive(result, "project")
                && projectRatio < LOW_PROJECT_RATIO) {
            improvements.add("Các project hiện chưa chứng minh đủ các kỹ năng JD đã chọn. Hãy mô tả rõ kỹ năng và công nghệ thực sự được sử dụng trong từng project.");
        } else if (isActive(result, "project")
                && projectRatio < PARTIAL_RATIO) {
            improvements.add("Bằng chứng kỹ năng trong project đang ở mức một phần. Hãy bổ sung kỹ năng JD còn thiếu vào mô tả project nếu bạn thực sự đã sử dụng.");
        }

        if (!experienceZeroExplained && isActive(result, "experience")
                && experienceRatio < PARTIAL_RATIO) {
            improvements.add("Phần kinh nghiệm cần thêm bằng chứng liên quan trực tiếp đến vị trí. Với mỗi vai trò, hãy nêu rõ thời gian, trách nhiệm chính và kết quả có thể đo lường được.");
        } else if (!experienceZeroExplained
                && isActive(result, "experience")
                && experienceRatio < HIGH_RATIO) {
            improvements.add("Kinh nghiệm của bạn đã có sự liên quan. Hãy bổ sung ví dụ cụ thể về công việc đã thực hiện, công cụ sử dụng và kết quả đạt được để làm rõ mức độ phù hợp.");
        }

        boolean educationZeroExplained = isActive(result, "education")
                && educationRatio == 0.0;
        if (educationZeroExplained) {
            improvements.add(result.isEducationImportant()
                    ? "Học vấn là tiêu chí quan trọng của vị trí này. Hãy bổ sung chuyên ngành, trường, thời gian học và các môn học hoặc đồ án liên quan nếu có."
                    : "Học vấn chưa phải yêu cầu bắt buộc, nhưng trình bày rõ chuyên ngành, đồ án và nội dung học tập liên quan sẽ giúp hồ sơ đầy đủ hơn.");
        } else if (isActive(result, "education")
                && educationRatio < PARTIAL_RATIO) {
            improvements.add("Phần học vấn chưa làm rõ nền tảng chuyên môn liên quan. Bạn nên bổ sung chuyên ngành, môn học, đồ án hoặc thành tích phù hợp nếu có.");
        } else if (isActive(result, "education")
                && educationRatio < HIGH_RATIO) {
            improvements.add("Học vấn của bạn đã có sự liên quan. Hãy làm rõ thêm chuyên ngành, đồ án hoặc nội dung học tập sát với vị trí để tăng sức thuyết phục.");
        }

        boolean languageZeroExplained = isActive(result, "language")
                && languageRatio == 0.0;
        if (languageZeroExplained) {
            improvements.add(result.isLanguageImportant()
                    ? "Ngoại ngữ là tiêu chí quan trọng của vị trí này. Hãy bổ sung trình độ, chứng chỉ và ví dụ về môi trường bạn đã sử dụng ngoại ngữ trong học tập hoặc công việc."
                    : "Ngoại ngữ chưa phải yêu cầu bắt buộc, nhưng bổ sung trình độ, chứng chỉ hoặc tình huống sử dụng thực tế sẽ giúp CV cạnh tranh hơn.");
        } else if (isActive(result, "language")
                && hasItems(missingLanguageSkills)) {
            if (missingLanguageSkills.size() == 1) {
                improvements.add("Bạn nên làm rõ khả năng "
                        + missingLanguageSkills.get(0)
                        + " bằng cách bổ sung trình độ, chứng chỉ hoặc môi trường sử dụng thực tế nếu có.");
            } else {
                improvements.add("Phần ngoại ngữ cần được trình bày rõ hơn. Hãy bổ sung trình độ, chứng chỉ và tình huống sử dụng thực tế cho từng ngôn ngữ nếu có.");
            }
        } else if (isActive(result, "language")
                && languageRatio < HIGH_RATIO) {
            improvements.add("Khả năng ngoại ngữ của bạn đã có nền tảng, nhưng cần thêm bằng chứng. Hãy làm rõ trình độ, chứng chỉ hoặc kinh nghiệm sử dụng thực tế nếu có.");
        }

        if (improvements.isEmpty()) {
            improvements.add("CV của bạn đang khá phù hợp và chưa có khoảng trống lớn. Bước tiếp theo là bổ sung số liệu, phạm vi trách nhiệm và kết quả cụ thể để hồ sơ nổi bật hơn.");
        }
        return limit(new ArrayList<>(new LinkedHashSet<>(improvements)), 5);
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
            items.add("Nên bổ sung bằng chứng về kỹ năng: "
                    + technicalSkills.get(0));
        } else if (technicalSkills.size() > 1) {
            Map<SkillDomain, List<String>> groupedSkills
                    = groupTechnicalSkills(technicalSkills);
            for (SkillDomain domain : SkillDomain.values()) {
                List<String> skills = groupedSkills.get(domain);
                if (skills != null && !skills.isEmpty()) {
                    items.add("Nên bổ sung bằng chứng cho nhóm "
                            + domain.displayLabel + ": "
                            + String.join(", ", skills));
                }
            }
        }

        if (!languageSkills.isEmpty()) {
            items.add("Nên làm rõ khả năng ngôn ngữ: "
                    + String.join(", ", languageSkills));
        }
        return items;
    }

    public static List<String> formatOptimizationSteps(CvMatchResult result,
            List<String> missingTechnicalSkills,
            List<String> missingLanguageSkills) {
        List<OptimizationPriority> priorities = new ArrayList<>();
        if (result == null) {
            return List.of("Hãy bổ sung thông tin CV thật về kỹ năng, kinh nghiệm, dự án, học vấn và ngoại ngữ rồi phân tích lại.");
        }

        addOptimizationPriority(priorities, result.isTechnicalActive(),
                result.isTechnicalImportant(), "Kỹ năng kỹ thuật",
                result.getTechnicalWeight(),
                result.getSkillScore(), technicalOptimizationAdvice(
                        missingTechnicalSkills));
        addOptimizationPriority(priorities, result.isExperienceActive(),
                result.isExperienceImportant(), "Kinh nghiệm",
                result.getExperienceWeight(),
                result.getExperienceScore(),
                "Nêu rõ thời gian, vai trò, nhiệm vụ liên quan trực tiếp đến vị trí và kết quả có thể đo lường. Chỉ bổ sung kinh nghiệm bạn thực sự đã có.");
        addOptimizationPriority(priorities, result.isProjectActive(),
                result.isProjectImportant(), "Dự án",
                result.getProjectWeight(),
                result.getProjectScore(),
                "Với mỗi dự án, ghi mục tiêu, vai trò cá nhân, chức năng đã làm, công nghệ thực sự sử dụng và kết quả hoặc liên kết minh chứng.");
        addOptimizationPriority(priorities, result.isEducationActive(),
                result.isEducationImportant(), "Học vấn",
                result.getEducationWeight(),
                result.getEducationScore(),
                "Làm rõ trường, chuyên ngành, thời gian học và môn học, đồ án hoặc thành tích liên quan nếu có.");
        addOptimizationPriority(priorities, result.isLanguageActive(),
                result.isLanguageImportant(), "Ngoại ngữ",
                result.getLanguageWeight(),
                result.getLanguageScore(), languageOptimizationAdvice(
                        missingLanguageSkills));

        priorities.sort(Comparator
                .comparingDouble(OptimizationPriority::getPointGap)
                .reversed());
        List<String> steps = new ArrayList<>();
        for (int index = 0; index < priorities.size(); index++) {
            steps.add(buildConsultingStep(index + 1, priorities.get(index)));
        }
        if (steps.isEmpty()) {
            steps.add("CV hiện đã gần mức điểm tối đa theo các tiêu chí đang bật. Hãy rà soát tính chính xác, cách trình bày và các minh chứng trước khi ứng tuyển.");
        }
        return limit(steps, 5);
    }

    private static void addOptimizationPriority(
            List<OptimizationPriority> priorities, boolean active,
            boolean important, String label, double weight,
            Double componentScore, String advice) {
        double currentScore = Math.min(weight, score(componentScore));
        double pointGap = Math.max(0.0, weight - currentScore);
        if (active && weight > 0.0 && pointGap >= 0.05) {
            priorities.add(new OptimizationPriority(label, currentScore,
                    weight, pointGap, important, advice));
        }
    }

    private static String buildConsultingStep(int order,
            OptimizationPriority priority) {
        double completionRatio = priority.maximumScore <= 0.0
                ? 0.0 : priority.currentScore / priority.maximumScore;
        StringBuilder text = new StringBuilder("Ưu tiên ")
                .append(order).append(" – ").append(priority.label)
                .append(" (").append(formatScoreValue(priority.currentScore))
                .append('/').append(formatScoreValue(priority.maximumScore))
                .append(" điểm • mức ảnh hưởng ")
                .append(impactLevel(priority, completionRatio)).append("): ");
        if (priority.important) {
            text.append("Đây là tiêu chí được ưu tiên trong tin tuyển dụng. ");
        }
        if (completionRatio < 0.40) {
            text.append("CV hiện mới cung cấp rất ít bằng chứng cho tiêu chí này. ");
        } else if (completionRatio < 0.70) {
            text.append("CV đã có bằng chứng liên quan nhưng chưa thể hiện đầy đủ. ");
        } else {
            text.append("CV đã thể hiện khá tốt tiêu chí này; hãy hoàn thiện phần minh chứng còn thiếu. ");
        }
        return text.append(priority.advice).toString();
    }

    private static String impactLevel(OptimizationPriority priority,
            double completionRatio) {
        if ((priority.important && completionRatio < PARTIAL_RATIO)
                || priority.pointGap >= 25.0) {
            return "rất cao";
        }
        if (priority.pointGap >= 10.0) {
            return "cao";
        }
        if (priority.pointGap >= 3.0) {
            return "trung bình";
        }
        return "thấp";
    }

    private static String technicalOptimizationAdvice(
            List<String> missingTechnicalSkills) {
        List<String> missing = cleanItems(missingTechnicalSkills, 5);
        if (missing.isEmpty()) {
            return "Gắn từng kỹ năng đã có với dự án hoặc công việc cụ thể, nêu việc bạn đã làm và kết quả. Không thêm kỹ năng chưa từng sử dụng.";
        }
        return "Nếu bạn đã thực sự sử dụng "
                + joinVietnamese(missing)
                + ", hãy bổ sung vào mục Kỹ năng, đồng thời gắn với dự án hoặc công việc làm bằng chứng. Không khai kỹ năng chưa từng sử dụng.";
    }

    private static String languageOptimizationAdvice(
            List<String> missingLanguageSkills) {
        List<String> missing = cleanItems(missingLanguageSkills, 3);
        String target = missing.isEmpty()
                ? "ngoại ngữ mà vị trí yêu cầu"
                : joinVietnamese(missing);
        return "Làm rõ trình độ " + target
                + ", chứng chỉ và tình huống đã sử dụng trong học tập hoặc công việc nếu có.";
    }

    private static String formatScoreValue(double value) {
        double rounded = Math.round(value * 10.0) / 10.0;
        if (Math.abs(rounded - Math.rint(rounded)) < 0.001) {
            return String.valueOf((long) Math.rint(rounded));
        }
        return String.format(Locale.ROOT, "%.1f", rounded);
    }

    public static String formatComment(Job job, CvMatchResult result,
            List<String> missingTechnicalSkills,
            List<String> missingLanguageSkills) {
        if (result == null || result.getTotalScore() == null) {
            return "Mình chưa có đủ dữ liệu để tư vấn chính xác. Bạn hãy kiểm tra lại CV và bổ sung thông tin về kỹ năng, kinh nghiệm, dự án hoặc học vấn trước khi thử lại.";
        }

        double totalScore = score(result.getTotalScore());
        double technicalRatio = rawRatio(result, "technical");
        double experienceRatio = rawRatio(result, "experience");
        double projectRatio = rawRatio(result, "project");
        double educationRatio = rawRatio(result, "education");
        double languageRatio = rawRatio(result, "language");
        String jobTitle = job == null ? null : clean(job.getTitle());
        String position = jobTitle == null ? "vị trí này" : "vị trí " + jobTitle;

        StringBuilder comment = new StringBuilder(
                "Dựa trên thông tin hiện có, CV của bạn có mức độ phù hợp ");
        if (totalScore >= 80.0) {
            comment.append("cao với ").append(position)
                    .append(". Đây là nền tảng tốt để bạn tự tin ứng tuyển. ");
        } else if (totalScore >= 50.0) {
            comment.append("trung bình với ").append(position)
                    .append(". Bạn đã có nền tảng liên quan; chỉ cần làm rõ thêm một số bằng chứng quan trọng để CV thuyết phục hơn. ");
        } else {
            comment.append("thấp với ").append(position)
                    .append(". Đừng vội nản: nền tảng hiện có vẫn hữu ích, nhưng CV cần thêm bằng chứng trực tiếp để thể hiện rõ khả năng đáp ứng công việc. ");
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
            comment.append(" Một số kỹ năng hiện có là nền tảng tốt để chuyển đổi sang kỹ năng được yêu cầu; hãy bổ sung dự án hoặc trải nghiệm sử dụng trực tiếp nếu có.");
        }
        return comment.toString().replaceAll("\\s{2,}", " ").trim();
    }

    private static String buildCandidateRelatedSkillText(
            RelatedSkillMatch relation) {
        String requiredSkill = relation.getRequiredSkill().trim();
        List<String> directSkills = relation.getDirectRelatedSkills();
        if (directSkills.isEmpty()
                && clean(relation.getCandidateSkill()) != null) {
            directSkills = List.of(relation.getCandidateSkill().trim());
        }
        StringBuilder text = new StringBuilder(requiredSkill)
                .append(" chưa được nêu trực tiếp trong CV. Tuy vậy, nền tảng hiện có của bạn cho thấy mức liên quan khoảng ")
                .append(Math.round(relation.getScoreRatio() * 100.0))
                .append("%. ");
        String reason = clean(relation.getReason());
        if (reason != null) {
            text.append(reason).append(' ');
        }
        if (!directSkills.isEmpty()) {
            text.append("Nền tảng có thể tận dụng: ")
                    .append(String.join(", ", directSkills)).append(". ");
        }
        if (!relation.getContextEvidence().isEmpty()) {
            text.append("Bằng chứng đáng chú ý trong CV: ")
                    .append(String.join("; ", relation.getContextEvidence()))
                    .append(". ");
        }
        text.append("Để tăng độ phù hợp, hãy bổ sung một dự án, nhiệm vụ hoặc kết quả cho thấy bạn đã trực tiếp sử dụng ")
                .append(requiredSkill).append(" nếu có.");
        return text.toString().replaceAll("\\s{2,}", " ").trim();
    }

    private static boolean isQualifiedProjectStrength(String evidence,
            double projectRatio, List<String> missingTechnicalSkills) {
        if (evidence == null
                || projectRatio < DIRECT_PROJECT_STRENGTH_RATIO) {
            return false;
        }
        if (isSkillBasedProjectEvidence(evidence)) {
            return true;
        }
        if (!hasDirectProjectEvidence(evidence)) {
            return false;
        }
        return !(isHardwareProject(evidence)
                && hasFrontendRequirement(missingTechnicalSkills));
    }

    private static boolean isSkillBasedProjectEvidence(String evidence) {
        String normalized = clean(evidence);
        if (normalized == null) {
            return false;
        }
        normalized = normalized.toLowerCase(Locale.ROOT);
        return normalized.contains("chứng minh trực tiếp các kỹ năng")
                || normalized.contains(
                        "cung cấp bằng chứng liên quan một phần");
    }

    private static String findProjectAssessment(String value) {
        String normalized = clean(value);
        if (normalized == null) {
            return null;
        }
        for (String line : normalized.split("\\R")) {
            String item = clean(line);
            if (item != null) {
                String lower = item.toLowerCase(Locale.ROOT);
                if (lower.contains("project") || lower.contains("dự án")) {
                    return item;
                }
            }
        }
        return null;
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
                    + " cho thấy bạn có kinh nghiệm triển khai sản phẩm kỹ thuật và tích hợp phần cứng. Để dự án phù hợp hơn với vị trí, hãy bổ sung "
                    + missingEvidence
                    + ". " + guidance;
        }
        if (hasItems(missingTechnicalSkills)) {
            return subject
                    + " cho thấy bạn đã có kinh nghiệm triển khai sản phẩm kỹ thuật. Bước tiếp theo là làm rõ "
                    + missingEvidence
                    + ". " + guidance;
        }
        return subject
                + " cho thấy bạn đã có kinh nghiệm triển khai sản phẩm kỹ thuật. Hãy làm rõ hơn mối liên hệ giữa dự án và vị trí đang ứng tuyển. "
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
        return "Bạn nên ưu tiên bổ sung bằng chứng thực hành với "
                + gapDescription
                + ". Hãy thêm dự án liên quan hoặc mô tả rõ phần việc bạn đã trực tiếp thực hiện nếu có.";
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
            strongCriteria.add("dự án");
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
                    .append(" đang là những điểm mạnh phù hợp với vị trí");
        } else {
            summary.append("CV đã có nền tảng ban đầu, nhưng chưa có nhóm tiêu chí nào thực sự nổi bật");
        }
        if (technicalRatio >= HIGH_RATIO) {
            summary.append("; phần lớn kỹ năng kỹ thuật quan trọng cũng đã được trình bày rõ");
        } else if (technicalRatio >= PARTIAL_RATIO) {
            summary.append("; nền tảng kỹ thuật có liên quan và sẽ thuyết phục hơn khi được bổ sung bằng chứng thực tế");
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
            gaps.add("kỹ năng nên ưu tiên làm rõ là "
                    + missingTechnicalSkills.get(0));
        } else if (isActive(result, "technical")
                && hasItems(missingTechnicalSkills)) {
            gaps.add("một số nhóm kỹ thuật quan trọng cần thêm bằng chứng thực hành");
        } else if (isActive(result, "technical")
                && technicalRatio < PARTIAL_RATIO) {
            gaps.add("cách áp dụng kỹ thuật vào thực tế cần được mô tả rõ hơn");
        }

        if (isActive(result, "project")
                && projectRatio < LOW_PROJECT_RATIO) {
            gaps.add("dự án cần được kết nối rõ hơn với yêu cầu của vị trí");
        } else if (isActive(result, "project")
                && projectRatio < PARTIAL_RATIO) {
            gaps.add("dự án có liên quan nhưng cần làm rõ công nghệ, vai trò và kết quả");
        } else if (isActive(result, "project") && !qualifiedProject) {
            gaps.add("dự án cần thêm bằng chứng cho thấy sự liên quan trực tiếp đến yêu cầu kỹ thuật");
        }
        if (isActive(result, "experience")
                && experienceRatio < PARTIAL_RATIO) {
            gaps.add("kinh nghiệm cần thêm ví dụ và kết quả cụ thể");
        }
        if (isActive(result, "education")
                && educationRatio < PARTIAL_RATIO) {
            gaps.add("nền tảng học vấn cần được trình bày rõ hơn");
        }
        if (isActive(result, "language")
                && (hasItems(missingLanguageSkills)
                || languageRatio < PARTIAL_RATIO)) {
            gaps.add("khả năng ngoại ngữ cần thêm chứng chỉ hoặc bằng chứng sử dụng thực tế");
        }

        if (gaps.isEmpty()) {
            return "Hiện chưa có khoảng trống lớn; bạn có thể tập trung tinh chỉnh cách trình bày để CV nổi bật hơn.";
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
            return "Trước khi ứng tuyển, hãy ưu tiên bổ sung hoặc nhấn mạnh dự án có sử dụng "
                    + missingTechnicalSkills.get(0)
                    + " nếu có. Mô tả theo ba ý: vai trò của bạn, chức năng đã phát triển và kết quả đạt được.";
        }
        if (isActive(result, "technical")
                && hasItems(missingTechnicalSkills)) {
            return "Trước khi ứng tuyển, hãy bổ sung bằng chứng cho các nhóm kỹ thuật cần cải thiện thông qua dự án hoặc kinh nghiệm thực tế, thay vì chỉ liệt kê tên công nghệ.";
        }
        if (isActive(result, "project") && projectRatio < 0.80) {
            return "Hãy chọn dự án gần nhất với yêu cầu công việc và làm rõ vai trò cá nhân, công nghệ sử dụng cùng kết quả đạt được.";
        }
        if (isActive(result, "technical")
                && technicalRatio < HIGH_RATIO) {
            return "Hãy gắn mỗi công nghệ quan trọng với một ví dụ bạn đã áp dụng trong công việc hoặc dự án thực tế.";
        }
        if (isActive(result, "experience")
                && experienceRatio < HIGH_RATIO) {
            return "Hãy bổ sung ví dụ cụ thể về trách nhiệm, cách bạn thực hiện và kết quả trong các kinh nghiệm liên quan.";
        }
        return "Để hoàn thiện CV, hãy ưu tiên bổ sung số liệu, phạm vi trách nhiệm và kết quả cụ thể cho những trải nghiệm nổi bật nhất.";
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

    private static final class OptimizationPriority {

        private final String label;
        private final double currentScore;
        private final double maximumScore;
        private final double pointGap;
        private final boolean important;
        private final String advice;

        private OptimizationPriority(String label, double currentScore,
                double maximumScore, double pointGap, boolean important,
                String advice) {
            this.label = label;
            this.currentScore = currentScore;
            this.maximumScore = maximumScore;
            this.pointGap = pointGap;
            this.important = important;
            this.advice = advice;
        }

        private double getPointGap() {
            return pointGap;
        }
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
