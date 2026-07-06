package service.matching.extraction;

import java.util.Arrays;
import java.util.Collections;
import model.CvExtractedData;
import model.LanguageData;
import model.ProjectExperienceData;

public class MockAiCvExtractionClient implements AiCvExtractionClient {

    /**
     * Mock AI extraction client for testing the hybrid AI matching flow.
     * This class does not call any real API; it will be replaced by a real
     * provider-backed client in a later integration step.
     */
    @Override
    public CvExtractedData extractCvData(String rawCvText, String jobContext)
            throws Exception {
        ProjectExperienceData project = new ProjectExperienceData();
        project.setName("Java Web Project");
        project.setDescription(
                "Java Web project using Java, JSP, Servlet, and SQL Server.");
        project.setTechnologies(Arrays.asList(
                "Java", "JSP", "Servlet", "SQL Server"));
        project.setRole("Java Web Developer");

        LanguageData language = new LanguageData();
        language.setName("Japanese");
        language.setLevel("N2");
        language.setEvidence("Mock language evidence: Japanese N2.");

        CvExtractedData data = new CvExtractedData();
        data.setTechnicalSkills(Arrays.asList("Java", "SQL Server"));
        data.setYearsOfExperience(2.0);
        data.setEducationLevel("Bachelor");
        data.setEducationMajor("Software Engineering");
        data.setProjects(Collections.singletonList(project));
        data.setLanguages(Collections.singletonList(language));
        data.setSoftSkills(Arrays.asList("Teamwork", "Communication"));
        data.setCertificates(Collections.emptyList());
        data.setSummary(
                "Mock extracted CV data for testing hybrid AI matching flow.");
        return data;
    }
}
