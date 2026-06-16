package controllers.job;

import dal.candidate.CandidateDAO;
import dal.company.CompanyDAO;
import dal.cvapply.CvApplyDAO;
import dal.cv.CvAttachmentDAO;
import dal.cv.CvDAO;
import dal.job.JobDAO;
import dal.skill.SkillDAO;
import enums.ApplyStatus;
import enums.ApplyType;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Locale;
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
import model.cv.Cv;
import model.cv.CvAttachment;
import model.cvapply.CvApply;
import utils.UploadFileUtils;

@WebServlet(urlPatterns = {"/job-detail"})
@MultipartConfig(
        fileSizeThreshold = 1024 * 1024,
        maxFileSize = 1024 * 1024 * 10,
        maxRequestSize = 1024 * 1024 * 12
)
public class CandidateJobDetailController extends HttpServlet {

    private final String URL_FE = "/view/job/CandidateViewDetail.jsp";
    private static final String UPLOAD_NEW_VALUE = "__upload_new__";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = (User) request.getSession().getAttribute("user");
//        if (user == null || user.getRole() == null || !user.getRole().getValue().equalsIgnoreCase("candidate")) {
//            request.setAttribute("type", "error");
//            request.setAttribute("mess", "Ban can dang nhap bang tai khoan ung vien de ung tuyen.");
//            request.setAttribute("href", request.getContextPath() + "/login");
//            request.getRequestDispatcher(URL_FE).forward(request, response);
//            return;
//        }

        Candidate candidate = user == null ? null : new CandidateDAO().getCandidateDetailByUserId(user.getUserId());
//        if (candidate == null || candidate.getCandidateId() == null) {
//            request.setAttribute("type", "error");
//            request.setAttribute("mess", "Khong tim thay thong tin ung vien.");
//            request.getRequestDispatcher(URL_FE).forward(request, response);
//            return;
//        }
        try {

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
            List<Cv> systemCvList = new ArrayList<>();
            List<CvAttachment> attachedCvList = new ArrayList<>();
            boolean applied = false;
            if (candidate != null) {
                systemCvList = new CvDAO().getAllCV("", "", 1, 100, candidate.getCandidateId());
                attachedCvList = new CvAttachmentDAO().getByCandidateId(candidate.getCandidateId());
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
            request.setAttribute("mess", "Ban can dang nhap bang tai khoan ung vien de ung tuyen.");
            request.setAttribute("href", request.getContextPath() + "/login");
            request.getRequestDispatcher(URL_FE).forward(request, response);
            return;
        }

        Candidate candidate = new CandidateDAO().getCandidateDetailByUserId(user.getUserId());
        if (candidate == null || candidate.getCandidateId() == null) {
            request.setAttribute("type", "error");
            request.setAttribute("mess", "Khong tim thay thong tin ung vien.");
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

            if (job.getExpiredAt() != null && job.getExpiredAt().toLocalDate().isBefore(LocalDateTime.now().toLocalDate())) {
                request.setAttribute("type", "error");
                request.setAttribute("mess", "Tin tuyển dụng đã hết hạn nộp hồ sơ.");
                return;
            }

            String selectedCvIdAndType = request.getParameter("selectedCvId");

            String selectedCvId = selectedCvIdAndType.split("\\|")[0];
            String type = selectedCvIdAndType.split("\\|")[1];

            CvApplyDAO cvApplyDAO = new CvApplyDAO();
            // check candidate apply job ??
            if (cvApplyDAO.hasApplied(jobId, candidate.getCandidateId())) {
                request.setAttribute("type", "error");
                request.setAttribute("mess", "Bạn đã ứng tuyển công việc này");
                return;
            }

            CvApply cvApply = new CvApply();
            cvApply.setCvId(UUID.randomUUID().toString());
            cvApply.setScore(0F);
            cvApply.setIsReading(false);
            cvApply.setStatus(ApplyStatus.PENDING);
            cvApply.setApplyAt(LocalDateTime.now());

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
            } else if (UPLOAD_NEW_VALUE.equals(selectedCvId)) {
                // valid file
                Part uploadedCv = request.getPart("uploadedCv");
                if (uploadedCv == null || uploadedCv.getSize() == 0) {
                    request.setAttribute("type", "error");
                    request.setAttribute("mess", "Vui lòng chọn file cv để upload");
                    return;
                }

                String fileName = uploadedCv.getSubmittedFileName();
                String extension = getExtension(fileName).toLowerCase(Locale.ROOT);
                if (!extension.equals(".pdf") && !extension.equals(".doc") && !extension.equals(".docx")) {
                    request.setAttribute("type", "error");
                    request.setAttribute("mess", "Chi chấp nhận file với định dạng PDF, DOC hoặc DOCX.");
                    return;
                }
                // upload file to Cloudinary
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
            cvApplyDAO.create(cvApply);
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
        List<CvAttachment> attachedCvList = new CvAttachmentDAO().getByCandidateId(candidate.getCandidateId());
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
}
