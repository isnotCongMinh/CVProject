package controllers.job;

import dal.candidate.CandidateDAO;
import dal.company.CompanyDAO;
import dal.NotificationDAO;
import dal.cv.ActivityDAO;
import dal.cv.AwardDAO;
import dal.cv.CertificateDAO;
import dal.cvapply.CvApplyDAO;
import dal.cv.CvAttachmentDAO;
import dal.cv.CvDAO;
import dal.cv.EducationDAO;
import dal.cv.ProjectDAO;
import dal.cv.ReferenceDAO;
import dal.cv.WorkExperienceDAO;
import dal.cvapply.ActivityApplyDAO;
import dal.cvapply.AwardApplyDAO;
import dal.cvapply.CertificateApplyDAO;
import dal.cvapply.EducationApplyDAO;
import dal.cvapply.ProjectApplyDAO;
import dal.cvapply.ReferenceApplyDAO;
import dal.cvapply.WorkExperienceApplyDAO;
import dal.job.JobDAO;
import dal.skill.SkillDAO;
import enums.ApplyStatus;
import enums.ApplyType;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;
import java.nio.file.Path;
import java.util.ArrayList;
import model.Candidate;
import model.Company;
import model.Job;
import model.Skill;
import model.User;
import model.cv.Activity;
import model.cv.Award;
import model.cv.Certificate;
import model.cv.Cv;
import model.cv.CvAttachment;
import model.cv.Education;
import model.cv.Project;
import model.cv.Reference;
import model.cv.WorkExperience;
import model.cvapply.ActivityApply;
import model.cvapply.AwardApply;
import model.cvapply.CertificateApply;
import model.cvapply.CvApply;
import model.cvapply.CvApplySkill;
import model.cvapply.EducationApply;
import model.cvapply.ProjectApply;
import model.cvapply.ReferenceApply;
import model.cvapply.WorkExperienceApply;
import utils.UploadFileUtils;
import static utils.UploadFileUtils.MAX_FILE_SIZE;

@WebServlet(urlPatterns = {"/job-detail"})
@MultipartConfig(
        fileSizeThreshold = 1024 * 1024 * 2,
        maxFileSize = MAX_FILE_SIZE,
        maxRequestSize = 10 * MAX_FILE_SIZE
)
public class CandidateJobDetailController extends HttpServlet {

    private final String URL_FE = "/view/job/CandidateViewDetail.jsp";
    private static final String UPLOAD_NEW_VALUE = "__upload_new__";
    private final NotificationDAO notificationDAO = new NotificationDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = (User) request.getSession().getAttribute("user");

        Candidate candidate = user == null ? null : new CandidateDAO().getCandidateDetailByUserId(user.getUserId());
        try {

            String id = request.getParameter("id");
            if (id == null || id.isBlank()) {
                request.setAttribute("type", "error");
                request.setAttribute("mess", "Không tìm thấy job");
                request.setAttribute("href", request.getContextPath() + "/jobs");
                return;
            }

            Job job = new JobDAO().getJobDetail(id);
            if (job == null || job.getJobId() == null) {
                request.setAttribute("type", "error");
                request.setAttribute("mess", "Không tìm thấy job");
                request.setAttribute("href", request.getContextPath() + "/jobs");
                return;
            }

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            String expiredAtFormatted = job.getExpiredAt().format(formatter);
            LocalDateTime now = LocalDateTime.now();
            long daysLeft = ChronoUnit.DAYS.between(now.toLocalDate(), job.getExpiredAt().toLocalDate());
            boolean expired = daysLeft < 0;

            Company company = new CompanyDAO().getDetailCompany(job.getCompanyId());
            List<Skill> skillList = new SkillDAO().getListSkillByJobId(job.getJobId());
            List<Cv> systemCvList = new ArrayList<>();
            List<CvAttachment> attachedCvList = new ArrayList<>();
            //check apply cv
            boolean applied = false;
            if (candidate != null) {
                systemCvList = new CvDAO().getAllCV("", "", 1, 100, candidate.getCandidateId());
                attachedCvList = new CvAttachmentDAO().getListCvAttachmentByCandidateId(candidate.getCandidateId());
                applied = new CvApplyDAO().hasApplied(job.getJobId(), candidate.getCandidateId());
            }

            request.setAttribute("skillList", skillList);
            request.setAttribute("company", company);
            request.setAttribute("expiredAtFormatted", expiredAtFormatted);
            request.setAttribute("daysLeft", daysLeft);
            request.setAttribute("expired", expired);
            request.setAttribute("createdAtAtFormatted", job.getCreatedAt().format(formatter));
            request.setAttribute("job", job);
            request.setAttribute("systemCvList", systemCvList);
            request.setAttribute("attachedCvList", attachedCvList);
            request.setAttribute("applied", applied);
        } catch (IllegalArgumentException e) {
            System.err.println("Error: " + e.getMessage());
            request.setAttribute("type", "error");
            request.setAttribute("mess", e.getMessage());
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            request.setAttribute("type", "error");
            request.setAttribute("mess", "The system error. Please try again!");
        } finally {
            request.getRequestDispatcher(URL_FE).forward(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        User user = (User) request.getSession().getAttribute("user");
        if (user == null || user.getRole() == null || !user.getRole().getValue().equalsIgnoreCase("candidate")) {
            request.setAttribute("type", "error");
            request.setAttribute("mess", "Bạn cần đăng nhập bằng tài khoản ứng viên để ứng tuyển.");
            request.setAttribute("href", request.getContextPath() + "/login");
            request.getRequestDispatcher(URL_FE).forward(request, response);
            return;
        }

        //check candidate
        Candidate candidate = new CandidateDAO().getCandidateDetailByUserId(user.getUserId());
        if (candidate == null || candidate.getCandidateId() == null) {
            request.setAttribute("type", "error");
            request.setAttribute("mess", "Không tìm thấy thông tin ứng viên.");
            request.getRequestDispatcher(URL_FE).forward(request, response);
            return;
        }
        try {
            String jobId = request.getParameter("id");
            Job job = new JobDAO().getJobDetail(jobId);
            if (job == null || job.getJobId() == null) {
                request.setAttribute("type", "error");
                request.setAttribute("mess", "Không tìm thấy tin tuyển dụng.");
                return;
            }

            // check job expired
            if (job.getExpiredAt() != null && job.getExpiredAt().toLocalDate().isBefore(LocalDateTime.now().toLocalDate())) {
                request.setAttribute("type", "error");
                request.setAttribute("mess", "Tin tuyển dụng đã hết hạn nộp hồ sơ.");
                return;
            }

            String selectedCvIdAndType = request.getParameter("selectedCvId"); 

            String selectedCvId = selectedCvIdAndType.split("\\|")[0]; 
            String type = selectedCvIdAndType.split("\\|")[1]; 

            CvApplyDAO cvApplyDAO = new CvApplyDAO();
            // check candidate apply job 
            if (cvApplyDAO.hasApplied(jobId, candidate.getCandidateId())) {
                request.setAttribute("type", "error");
                request.setAttribute("mess", "Bạn đã ứng tuyển công việc này");
                return;
            }

            CvApply cvApply = new CvApply();
            cvApply.setCvId(UUID.randomUUID().toString());
            cvApply.setScore(null);
            cvApply.setIsReading(false);
            cvApply.setStatus(ApplyStatus.PENDING);
            cvApply.setApplyAt(LocalDateTime.now());
            boolean cvApplyCreated = false;

            if (type.equals("system")) {
                Cv cv = new CvDAO().getDetailCv(selectedCvId);
                if (cv == null || cv.getCandidateId() == null || !candidate.getCandidateId().equals(cv.getCandidateId())) {
                    throw new IllegalArgumentException("CV không hợp lệ.");
                }

                cvApply.setJobId(jobId);
                cvApply.setCandidateId(candidate.getCandidateId());
                cvApply.setFullName(cv.getFullName());
                cvApply.setExpectedJobTitle(cv.getExpectedJobTitle());
                cvApply.setAvatarUrl(cv.getAvatarUrl());
                cvApply.setGender(cv.getGender());
                cvApply.setPhoneNumber(cv.getPhoneNumber());
                cvApply.setEmail(cv.getEmail());
                cvApply.setWebsite(cv.getWebsite());
                cvApply.setAddress(cv.getAddress());
                cvApply.setCareerObjective(cv.getCareerObjective());
                cvApply.setHobby(cv.getHobby());
                cvApply.setDateOfBirth(cv.getDateOfBirth());
                cvApply.setApplyType(ApplyType.SYSTEM_CV);
                cvApply.setAttachmentUrl(null);

                ActivityDAO activityDAO = new ActivityDAO();
                AwardDAO awardDAO = new AwardDAO();
                CertificateDAO certificateDAO = new CertificateDAO();
                EducationDAO educationDAO = new EducationDAO();
                ProjectDAO projectDAO = new ProjectDAO();
                ReferenceDAO referenceDAO = new ReferenceDAO();
                WorkExperienceDAO workExperienceDAO = new WorkExperienceDAO();
                SkillDAO skillDAO = new SkillDAO();

                // get all data of cv
                List<Activity> activityList = activityDAO.getListActivityByCvId(cv.getCvId().trim());
                List<Award> awardList = awardDAO.getListAwardByCvId(cv.getCvId().trim());
                List<Certificate> certificateList = certificateDAO.getListCertificateByCvId(cv.getCvId().trim());
                List<Education> educationList = educationDAO.getListEducationByCvId(cv.getCvId().trim());
                List<Project> projectList = projectDAO.getListProjectByCvId(cv.getCvId().trim());
                List<Reference> referenceList = referenceDAO.getListReferenceByCvId(cv.getCvId().trim());
                List<WorkExperience> workExperienceList = workExperienceDAO.getListWorkExperienceByCvId(cv.getCvId().trim());
                List<Skill> skillList = skillDAO.getListSkillByCvId(cv.getCvId());

                // create data to insert
                List<ActivityApply> activityApplyList = new ArrayList<>();
                List<AwardApply> awardApplyList = new ArrayList<>();
                List<CertificateApply> certificateApplyList = new ArrayList<>();
                List<EducationApply> educationApplyList = new ArrayList<>();
                List<ProjectApply> projectApplyList = new ArrayList<>();
                List<ReferenceApply> referenceApplyList = new ArrayList<>();
                List<WorkExperienceApply> workExperienceApplyList = new ArrayList<>();
                List<CvApplySkill> cvApplySkills = new ArrayList<>();

                for (Activity a : activityList) {
                    ActivityApply activityApply = new ActivityApply();
                    activityApply.setActivityId(UUID.randomUUID().toString());
                    activityApply.setCvId(cvApply.getCvId());
                    activityApply.setDateStart(a.getDateStart());
                    activityApply.setDateEnd(a.getDateEnd());
                    activityApply.setOrganizationName(a.getOrganizationName());
                    activityApply.setPosition(a.getPosition());
                    activityApply.setDescription(a.getDescription());
                    activityApplyList.add(activityApply);
                }

                for (Award a : awardList) {
                    AwardApply apply = new AwardApply();
                    apply.setAwardId(UUID.randomUUID().toString());
                    apply.setCvId(cvApply.getCvId());
                    apply.setIssueDate(a.getIssueDate());
                    apply.setName(a.getName());
                    awardApplyList.add(apply);
                }

                for (Certificate a : certificateList) {
                    CertificateApply apply = new CertificateApply();
                    apply.setCvId(cvApply.getCvId());
                    apply.setCertificateId(UUID.randomUUID().toString());
                    apply.setIssueDate(a.getIssueDate());
                    apply.setName(a.getName());
                    certificateApplyList.add(apply);
                }
                for (Education a : educationList) {
                    EducationApply apply = new EducationApply();
                    apply.setCvId(cvApply.getCvId());
                    apply.setEducationId(UUID.randomUUID().toString());
                    apply.setDateStart(a.getDateStart());
                    apply.setDateEnd(a.getDateEnd());
                    apply.setSchoolName(a.getSchoolName());
                    apply.setMajor(a.getMajor());
                    apply.setDescription(a.getDescription());
                    educationApplyList.add(apply);
                }
                for (Project a : projectList) {
                    ProjectApply apply = new ProjectApply();
                    apply.setCvId(cvApply.getCvId());
                    apply.setProjectId(UUID.randomUUID().toString());
                    apply.setDateStart(a.getDateStart());
                    apply.setDateEnd(a.getDateEnd());
                    apply.setProjectName(a.getProjectName());
                    apply.setPosition(a.getPosition());
                    apply.setDescription(a.getDescription());
                    projectApplyList.add(apply);
                }

                for (Reference a : referenceList) {
                    ReferenceApply apply = new ReferenceApply();
                    apply.setReferenceId(UUID.randomUUID().toString());
                    apply.setCvId(cvApply.getCvId());
                    apply.setName(a.getName());
                    referenceApplyList.add(apply);
                }

                for (WorkExperience a : workExperienceList) {
                    WorkExperienceApply apply = new WorkExperienceApply();
                    apply.setCvId(cvApply.getCvId());
                    apply.setExperienceId(UUID.randomUUID().toString());
                    apply.setDateStart(a.getDateStart());
                    apply.setDateEnd(a.getDateEnd());
                    apply.setCompanyName(a.getCompanyName());
                    apply.setPosition(a.getPosition());
                    apply.setDescription(a.getDescription());
                    workExperienceApplyList.add(apply);
                }
                for (Skill a : skillList) {
                    CvApplySkill apply = new CvApplySkill();
                    apply.setCvApplyId(cvApply.getCvId());
                    apply.setCvApplySkillId(UUID.randomUUID().toString());
                    apply.setSkillId(a.getSkillId());
                    cvApplySkills.add(apply);
                }

                ActivityApplyDAO activityApplyDAO = new ActivityApplyDAO();
                AwardApplyDAO awardApplyDAO = new AwardApplyDAO();
                CertificateApplyDAO certificateApplyDAO = new CertificateApplyDAO();
                EducationApplyDAO educationApplyDAO = new EducationApplyDAO();
                ProjectApplyDAO projectApplyDAO = new ProjectApplyDAO();
                ReferenceApplyDAO referenceApplyDAO = new ReferenceApplyDAO();
                WorkExperienceApplyDAO workExperienceApplyDAO = new WorkExperienceApplyDAO();

                cvApplyDAO.create(cvApply);
                cvApplyCreated = true;

                skillDAO.createListSkillApply(cvApplySkills);
                activityApplyDAO.createListActivityApply(activityApplyList);
                awardApplyDAO.createListAwardApply(awardApplyList);
                certificateApplyDAO.createListCertificateApply(certificateApplyList);
                educationApplyDAO.createListEducationApply(educationApplyList);
                projectApplyDAO.createListProjectApply(projectApplyList);
                referenceApplyDAO.createListReferenceApply(referenceApplyList);
                workExperienceApplyDAO.createListExperienceApply(workExperienceApplyList);
                
            } else if (UPLOAD_NEW_VALUE.equals(selectedCvId)) {
                // valid file
                Part uploadedCv = request.getPart("uploadedCv");
                if (uploadedCv == null || uploadedCv.getSize() == 0) {
                    request.setAttribute("type", "error");
                    request.setAttribute("mess", "Vui lòng chọn file cv để upload");
                    return;
                }

              
                
                Path cvUpload = UploadFileUtils.uploadFile(uploadedCv);
                String url = cvUpload == null
                        ? null
                        : (UploadFileUtils.URL + "/"
                                + cvUpload.getFileName())
                                .replace("\\", "/")
                                .replaceFirst("^/", "");

                CvAttachmentDAO cvAttachmentDAO = new CvAttachmentDAO();
                CvAttachment uploadedAttachment = cvAttachmentDAO.create(candidate.getCandidateId(), url);

                cvApply.setCvId(uploadedAttachment.getCvAttachmentsId());
                cvApply.setJobId(jobId);
                cvApply.setCandidateId(candidate.getCandidateId());
                cvApply.setFullName(user.getFullName());
                cvApply.setExpectedJobTitle(candidate.getJobTitle());
                cvApply.setAvatarUrl(user.getAvatarUrl());
                cvApply.setGender(user.getGender() == null ? null
                        : (user.getGender().equalsIgnoreCase("male")
                        || user.getGender().equalsIgnoreCase("nam")
                        || user.getGender().equalsIgnoreCase("true")));
                cvApply.setPhoneNumber(user.getPhoneNumber());
                cvApply.setEmail(user.getEmail());
                cvApply.setWebsite(candidate.getPortfolioUrl());
                cvApply.setAddress(null);
                cvApply.setCareerObjective(candidate.getAboutMe());
                cvApply.setHobby(null);
                cvApply.setDateOfBirth(user.getDateOfBirth() == null ? null : user.getDateOfBirth().atStartOfDay());
                cvApply.setApplyType(ApplyType.ATTACHED_CV);
                cvApply.setAttachmentUrl(uploadedAttachment.getUrl());
            } else {
                CvAttachment attachment = new CvAttachmentDAO().getByIdAndCandidateId(selectedCvId, candidate.getCandidateId());
                if (attachment == null || attachment.getCvAttachmentsId() == null) {
                    throw new IllegalArgumentException("CV upload khong hop le.");
                }
                cvApply.setJobId(jobId);
                cvApply.setCandidateId(candidate.getCandidateId());
                cvApply.setFullName(user.getFullName());
                cvApply.setExpectedJobTitle(candidate.getJobTitle());
                cvApply.setAvatarUrl(user.getAvatarUrl());
                cvApply.setGender(user.getGender() == null ? null
                        : (user.getGender().equalsIgnoreCase("male")
                        || user.getGender().equalsIgnoreCase("nam")
                        || user.getGender().equalsIgnoreCase("true")));
                cvApply.setPhoneNumber(user.getPhoneNumber());
                cvApply.setEmail(user.getEmail());
                cvApply.setWebsite(candidate.getPortfolioUrl());
                cvApply.setAddress(null);
                cvApply.setCareerObjective(candidate.getAboutMe());
                cvApply.setHobby(null);
                cvApply.setDateOfBirth(user.getDateOfBirth() == null ? null : user.getDateOfBirth().atStartOfDay());
                cvApply.setApplyType(ApplyType.ATTACHED_CV);
                cvApply.setAttachmentUrl(attachment.getUrl());
            }
            if (!cvApplyCreated) {
                cvApplyDAO.create(cvApply);
            }
            notifyRecruiterOfCvApplication(job, cvApply, user);
            request.setAttribute("type", "success");
            request.setAttribute("mess", "Ứng tuyển thành công.");
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            request.setAttribute("type", "error");
            request.setAttribute("mess", "The system error. Please try again!");
        } finally {
            try {
                loadJobDetail(request, user, candidate);
            } catch (Exception e) {
                System.err.println("Error reload job detail: " + e.getMessage());
            }
            request.getRequestDispatcher(URL_FE).forward(request, response);
        }
    }

    private void loadJobDetail(HttpServletRequest request, User user, Candidate candidate) {
        String id = request.getParameter("id");
        if (id == null || id.isBlank()) {
            request.setAttribute("type", "error");
            request.setAttribute("mess", "Khong tim thay job");
            request.setAttribute("href", request.getContextPath() + "/jobs");
            return;
        }

        Job job = new JobDAO().getJobDetail(id);
        if (job == null || job.getJobId() == null) {
            request.setAttribute("type", "error");
            request.setAttribute("mess", "Khong tim thay job");
            request.setAttribute("href", request.getContextPath() + "/jobs");
            return;
        }

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        String expiredAtFormatted = job.getExpiredAt().format(formatter);
        LocalDateTime now = LocalDateTime.now();
        long daysLeft = ChronoUnit.DAYS.between(now.toLocalDate(), job.getExpiredAt().toLocalDate());
        boolean expired = daysLeft < 0;

        Company company = new CompanyDAO().getDetailCompany(job.getCompanyId());
        List<Skill> skillList = new SkillDAO().getListSkillByJobId(job.getJobId());

        List<Cv> systemCvList = new CvDAO().getAllCV("", "", 1, 100, candidate.getCandidateId());
        List<CvAttachment> attachedCvList = new CvAttachmentDAO().getListCvAttachmentByCandidateId(candidate.getCandidateId());
        boolean applied = new CvApplyDAO().hasApplied(job.getJobId(), candidate.getCandidateId());

        request.setAttribute("skillList", skillList);
        request.setAttribute("company", company);
        request.setAttribute("expiredAtFormatted", expiredAtFormatted);
        request.setAttribute("daysLeft", daysLeft);
        request.setAttribute("expired", expired);
        request.setAttribute("createdAtAtFormatted", job.getCreatedAt().format(formatter));
        request.setAttribute("job", job);
        request.setAttribute("systemCvList", systemCvList);
        request.setAttribute("attachedCvList", attachedCvList);
        request.setAttribute("applied", applied);
    }

    // return type file (ex... file.xml => return is .xml)
    private String getExtension(String fileName) {
        if (fileName == null || !fileName.contains(".")) {
            return "";
        }
        return fileName.substring(fileName.lastIndexOf("."));
    }

    private void notifyRecruiterOfCvApplication(Job job, CvApply cvApply, User candidateUser) {
        if (job == null || cvApply == null || candidateUser == null
                || job.getUserCreated() == null || job.getUserCreated().isBlank()) {
            return;
        }

        String candidateName = candidateUser.getFullName() == null
                || candidateUser.getFullName().isBlank()
                ? "Ung vien"
                : candidateUser.getFullName();
        String jobTitle = job.getTitle() == null || job.getTitle().isBlank()
                ? "tin tuyen dung"
                : job.getTitle();

        notificationDAO.createNotification(
                job.getUserCreated(),
                candidateUser.getUserId(),
                "CV_APPLIED",
                "Co CV ung tuyen moi",
                candidateName + " da ung tuyen vao " + jobTitle + ".",
                "/recruiter/job-application-detail?cvApplyId=" + cvApply.getCvId());
    }
}
