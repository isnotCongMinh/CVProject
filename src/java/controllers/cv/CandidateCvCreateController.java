package controllers.cv;

import dal.CandidateDAO;
import dal.cv.ActivityDAO;
import dal.cv.AwardDAO;
import dal.cv.CertificateDAO;
import dal.cv.CvDAO;
import dal.cv.EducationDAO;
import dal.cv.ProjectDAO;
import dal.cv.ReferenceDAO;

import dal.cv.WorkExperienceDAO;
import dal.skill.SkillDAO;
import enums.CvStatus;
import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import model.Candidate;
import model.CvSkill;
import model.Skill;
import model.User;
import model.cv.Activity;
import model.cv.Award;
import model.cv.Certificate;
import model.cv.Cv;
import model.cv.Education;
import model.cv.Project;
import model.cv.Reference;
import model.cv.WorkExperience;
import utils.UploadFileUtils;
import static utils.UploadFileUtils.MAX_FILE_SIZE;

@WebServlet(urlPatterns = {"/create-cv"})
@MultipartConfig(
        fileSizeThreshold = 1024 * 1024 * 2,
        maxFileSize = MAX_FILE_SIZE,
        maxRequestSize = 10 * MAX_FILE_SIZE
)
public class CandidateCvCreateController extends HttpServlet {

    private final String URL_FE = "/view/candidate/cv/create-cv.jsp";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        try {
            SkillDAO skillDAO = new SkillDAO();

            List<Skill> skills = skillDAO.getListSkill();
            request.setAttribute("skills", skills);
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            request.setAttribute("type", "error");
            request.setAttribute("mess", "Hệ thống lỗi 1 Tí. Vui lòng thử lại sau.");
        } finally {
            request.getRequestDispatcher(URL_FE).forward(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            User user = (User) request.getSession().getAttribute("user");
            if (user == null || !user.getRole().getValue().equalsIgnoreCase("candidate")) {
                request.setAttribute("type", "error");
                request.setAttribute("mess", "Bạn không có quyền truy cập vào trang này");
                request.setAttribute("href", request.getContextPath() + "/logout");
            } else {
                String userId = user.getUserId();
                CandidateDAO candidateDAO = new CandidateDAO();
                Candidate candidate = candidateDAO.getCandidateByUserId(userId);

                Part avatars = request.getPart("avatar");
                
                Path avatarUpload = UploadFileUtils.uploadImage(avatars);
                String url = avatarUpload == null
                        ? null
                        : (UploadFileUtils.URL + "/"
                                + avatarUpload.getFileName())
                                .replace("\\", "/")
                                .replaceFirst("^/", "");
                String imageUrl = url;
                String fullName = request.getParameter("fullName");
                String jobTitle = request.getParameter("jobTitle");
                String email = request.getParameter("email");
                String phone = request.getParameter("phone");
                String dob = request.getParameter("dob");
                String gender = request.getParameter("gender");
                String address = request.getParameter("address");
                String website = request.getParameter("website");
                String status = request.getParameter("status");
                String hobby = request.getParameter("hobby");
                String careerObjective = request.getParameter("careerObjective");

                if (isBlank(fullName)) {
                    request.setAttribute("type", "error");
                    request.setAttribute("mess", "Họ và tên không được để trống");
                    return;
                }
                if (isBlank(jobTitle)) {
                    request.setAttribute("type", "error");
                    request.setAttribute("mess", "Vị trí mong muốn không được để trống");
                    return;
                }

                if (isBlank(address)) {
                    request.setAttribute("type", "error");
                    request.setAttribute("mess", "Địa chỉ không được để trống");
                    return;
                }

                if (isBlank(email)) {
                    request.setAttribute("type", "error");
                    request.setAttribute("mess", "Email không được để trống");
                    return;
                }

                if (isBlank(phone)) {
                    request.setAttribute("type", "error");
                    request.setAttribute("mess", "Số điện thoại không được để trống");
                    return;
                }

                String EMAIL_PATTERN = "^(?=.{1,254}$)(?=.{1,64}@)[A-Za-z0-9](?:[A-Za-z0-9._%+-]{0,62}[A-Za-z0-9])?@[A-Za-z0-9](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?(?:\\.[A-Za-z]{2,})+$";
                if (!email.matches(EMAIL_PATTERN)) {
                    request.setAttribute("type", "error");
                    request.setAttribute("mess", "Email phải đúng định dạng");
                    return;
                }

                if (!phone.matches("^(0|\\+84)\\d{9}$")) {
                    request.setAttribute("type", "error");
                    request.setAttribute("mess", "Số điện thoại phải bắt đầu bằng 0 hoặc +84 và sau đó là 9 chữ số");
                    return;
                }

                String idCv = UUID.randomUUID().toString();
                Cv cv = new Cv();
                cv.setCvId(idCv);
                cv.setCandidateId(candidate.getCandidateId());
                cv.setFullName(fullName);
                cv.setExpectedJobTitle(jobTitle);
                cv.setAvatarUrl(imageUrl);
                cv.setGender(gender.equals("true"));
                cv.setPhoneNumber(phone);
                cv.setEmail(email);
                cv.setWebsite(website);
                cv.setAddress(address);
                cv.setCareerObjective(careerObjective);
                cv.setHobby(hobby);
                cv.setDateOfBirth(LocalDate.parse(dob.isBlank() ? "1995-01-01" : dob).atStartOfDay());
                cv.setCreatedAt(LocalDateTime.now());
                cv.setUpdatedAt(LocalDateTime.now());
                cv.setStatus(CvStatus.valueOf(status.toUpperCase().trim()));
                CvDAO cvDAO = new CvDAO();
                cvDAO.createCv(cv);

                List<CvSkill> cvSkills = new ArrayList<>();
                String[] skillIds = getParameterArray(request, "skillIds");
                for (int i = 0; i < skillIds.length; i++) {
                    if (idCv.isBlank() || isBlank(skillIds[i])) {
                        continue;
                    }
                    String idCvSkill = UUID.randomUUID().toString();
                    CvSkill c = new CvSkill();
                    c.setCvSkillId(idCvSkill);
                    c.setCvId(idCv);
                    c.setSkillId(skillIds[i].trim());
                    cvSkills.add(c);
                }
                
                    SkillDAO skillDAO = new SkillDAO();
                    skillDAO.createListSkill(cvSkills);
                

                List<Certificate> certificate = new ArrayList<>();
                String[] certificateNames = getParameterValues(request, "certificateNames");
                String[] certificateIssueDates = getParameterValues(request, "certificateIssueDates");
                for (int i = 0; i < certificateNames.length; i++) {
                    if (isBlank(certificateNames[i]) || !hasValue(certificateIssueDates, i)) {
                        continue;
                    }
                    String idCertificate = UUID.randomUUID().toString();
                    Certificate c = new Certificate();
                    c.setCertificateId(idCertificate);
                    c.setCvId(idCv);
                    c.setName(certificateNames[i]);
                    c.setIssueDate(parseDate(certificateIssueDates[i]));
                    certificate.add(c);
                }
               
                CertificateDAO certificateDAO = new CertificateDAO();
                certificateDAO.createListCertificate(certificate);
                

                List<Award> awards = new ArrayList<>();
                String[] awardNames = getParameterValues(request, "awardNames");
                String[] awardIssueDates = getParameterValues(request, "awardIssueDates");
                for (int i = 0; i < awardNames.length; i++) {
                    if (isBlank(awardNames[i]) || !hasValue(awardIssueDates, i)) {
                        continue;
                    }
                    String idAward = UUID.randomUUID().toString();
                    Award c = new Award();
                    c.setAwardId(idAward);
                    c.setCvId(idCv);
                    c.setName(awardNames[i]);
                    c.setIssueDate(parseDate(awardIssueDates[i]));
                    awards.add(c);
                }
                
                AwardDAO awardDAO = new AwardDAO();
                awardDAO.createListAward(awards);

                List<Education> educations = new ArrayList<>();
                String[] schoolNames = getParameterValues(request, "schoolNames");
                String[] majors = getParameterValues(request, "majors");
                String[] educationDateStarts = getParameterValues(request, "educationDateStarts");
                String[] educationDateEnds = getParameterValues(request, "educationDateEnds");
                String[] educationDescriptions = getParameterValues(request, "educationDescriptions");
                for (int i = 0; i < schoolNames.length; i++) {
                    if (isBlank(schoolNames[i]) || !hasValue(majors, i)
                            || !hasValue(educationDateStarts, i) || !hasValue(educationDateEnds, i)) {
                        continue;
                    }
                    String idEducation = UUID.randomUUID().toString();
                    Education c = new Education();
                    c.setEducationId(idEducation);
                    c.setCvId(idCv);
                    c.setSchoolName(schoolNames[i]);
                    c.setDescription(getValue(educationDescriptions, i));
                    c.setMajor(majors[i]);
                    c.setDateStart(parseDate(educationDateStarts[i]));
                    c.setDateEnd(parseDate(educationDateEnds[i]));
                    educations.add(c);
                }
                EducationDAO educationDAO = new EducationDAO();
                educationDAO.createListEducation(educations);

                List<WorkExperience> workExperiences = new ArrayList<>();
                String[] companyNames = getParameterValues(request, "companyNames");
                String[] positions = getParameterValues(request, "positions");
                String[] experienceDateStarts = getParameterValues(request, "experienceDateStarts");
                String[] experienceDateEnds = getParameterValues(request, "experienceDateEnds");
                String[] experienceDescriptions = getParameterValues(request, "experienceDescriptions");
                for (int i = 0; i < companyNames.length; i++) {
                    if (isBlank(companyNames[i]) || !hasValue(positions, i)
                            || !hasValue(experienceDateStarts, i) || !hasValue(experienceDateEnds, i)) {
                        continue;
                    }
                    String idWorkExperiences = UUID.randomUUID().toString();
                    WorkExperience c = new WorkExperience();
                    c.setExperienceId(idWorkExperiences);
                    c.setCvId(idCv);
                    c.setCompanyName(companyNames[i]);
                    c.setDescription(getValue(experienceDescriptions, i));
                    c.setPosition(positions[i]);
                    c.setDateStart(parseDate(experienceDateStarts[i]));
                    c.setDateEnd(parseDate(experienceDateEnds[i]));
                    workExperiences.add(c);
                }
                WorkExperienceDAO workExperienceDAO = new WorkExperienceDAO();
                workExperienceDAO.createListExperience(workExperiences);

                List<Project> projects = new ArrayList<>();
                String[] projectNames = getParameterValues(request, "projectNames");
                String[] projectPositions = getParameterValues(request, "projectPositions");
                String[] projectDateStarts = getParameterValues(request, "projectDateStarts");
                String[] projectDateEnds = getParameterValues(request, "projectDateEnds");
                String[] projectDescriptions = getParameterValues(request, "projectDescriptions");
                for (int i = 0; i < projectNames.length; i++) {
                    if (isBlank(projectNames[i]) || !hasValue(projectPositions, i)
                            || !hasValue(projectDateStarts, i) || !hasValue(projectDateEnds, i)) {
                        continue;
                    }
                    String idProjects = UUID.randomUUID().toString();
                    Project c = new Project();
                    c.setProjectId(idProjects);
                    c.setCvId(idCv);
                    c.setProjectName(projectNames[i]);
                    c.setDescription(getValue(projectDescriptions, i));
                    c.setPosition(projectPositions[i]);
                    c.setDateStart(parseDate(projectDateStarts[i]));
                    c.setDateEnd(parseDate(projectDateEnds[i]));
                    projects.add(c);
                }
                ProjectDAO projectDAO = new ProjectDAO();
                projectDAO.createListProject(projects);

                List<Activity> activitys = new ArrayList<>();
                String[] activityNames = getParameterValues(request, "activityNames");
                String[] activityPositions = getParameterValues(request, "activityPositions");
                String[] activityDateStarts = getParameterValues(request, "activityDateStarts");
                String[] activityDateEnds = getParameterValues(request, "activityDateEnds");
                String[] activityDescriptions = getParameterValues(request, "activityDescriptions");
                for (int i = 0; i < activityNames.length; i++) {
                    if (isBlank(activityNames[i]) || !hasValue(activityPositions, i)
                            || !hasValue(activityDateStarts, i) || !hasValue(activityDateEnds, i)) {
                        continue;
                    }
                    String idActivity = UUID.randomUUID().toString();
                    Activity c = new Activity();
                    c.setActivityId(idActivity);
                    c.setCvId(idCv);
                    c.setOrganizationName(activityNames[i]);
                    c.setDescription(getValue(activityDescriptions, i));
                    c.setPosition(activityPositions[i]);
                    c.setDateStart(parseDate(activityDateStarts[i]));
                    c.setDateEnd(parseDate(activityDateEnds[i]));
                    activitys.add(c);
                }
                ActivityDAO activityDAO = new ActivityDAO();
                activityDAO.createListActivity(activitys);

                List<Reference> references = new ArrayList<>();
                String[] referenceNames = getParameterValues(request, "referenceNames");
                for (int i = 0; i < referenceNames.length; i++) {
                    if (isBlank(referenceNames[i])) {
                        continue;
                    }
                    String idReferences = UUID.randomUUID().toString();
                    Reference c = new Reference();
                    c.setReferenceId(idReferences);
                    c.setCvId(idCv);
                    c.setName(referenceNames[i]);
                    references.add(c);
                }
                ReferenceDAO referenceDAO = new ReferenceDAO();
                referenceDAO.createListReference(references);

                request.setAttribute("type", "success");
                request.setAttribute("mess", "Tạo CV thành công");
                request.setAttribute("href", request.getContextPath() + "/cv");

            }
        } catch (IllegalArgumentException ie) {
            System.err.println("Error: " + ie.getMessage());
            request.setAttribute("type", "error");
            request.setAttribute("mess", ie.getMessage());
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            request.setAttribute("type", "error");
            request.setAttribute("mess", "Hệ thống lỗi VL ra ạ . Vui lòng thử lại sau.");
        } finally {
            loadSkills(request);
            request.getRequestDispatcher(URL_FE).forward(request, response);
        }
    }

    private void loadSkills(HttpServletRequest request) {
        if (request.getAttribute("skills") != null) {
            return;
        }

        try {
            SkillDAO skillDAO = new SkillDAO();
            List<Skill> skills = skillDAO.getListSkill();
            request.setAttribute("skills", skills);
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
        }
    }

    private String[] getParameterValues(HttpServletRequest request, String name) {
        String[] values = request.getParameterValues(name);
        return values == null ? new String[0] : values;
    }

    private String[] getParameterArray(HttpServletRequest request, String name) {
        String value = request.getParameter(name);
        return isBlank(value) ? new String[0] : value.split(",");
    }

    private boolean hasValue(String[] values, int index) {
        return values != null && index < values.length && !isBlank(values[index]);
    }

    private String getValue(String[] values, int index) {
        return values != null && index < values.length ? values[index] : "";
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private LocalDateTime parseDate(String value) {
        return LocalDate.parse(value).atStartOfDay();
    }
}
