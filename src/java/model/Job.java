package model;

import enums.JobExperience;
import enums.JobEducation;
import enums.JobLevel;
import enums.JobSalary;
import enums.JobStatus;
import java.time.LocalDateTime;

public class Job {

    private String jobId;
    private String companyId;
    private String title;
    private String userCreated;
    private JobSalary salary;
    private String location;
    private JobExperience experience;
    private JobEducation education = JobEducation.NO_REQUIREMENT;
    private JobLevel level;
    private int quantity;
    private LocalDateTime expiredAt;
    private String description;
    private String requirements;
    private String benefits;
    private JobStatus status;
    private LocalDateTime approveAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String companyName;
    private String companyLogo;
    private String companyPhone;
    private String jobCategoryId;
    private String rejectReason;
    private boolean technicalImportant;
    private boolean experienceImportant;
    private boolean projectImportant;
    private boolean educationImportant;
    private boolean languageImportant;
    

    public Job(String jobId, String companyId, String title, String userCreated, JobSalary salary, String location, JobExperience experience, JobLevel level, int quantity, LocalDateTime expiredAt, String description, String requirements, String benefits, JobStatus status, LocalDateTime approveAt, LocalDateTime createdAt, LocalDateTime updatedAt, String companyName, String companyLogo, String companyPhone, String jobCategoryId, String rejectReason) {
        this.jobId = jobId;
        this.companyId = companyId;
        this.title = title;
        this.userCreated = userCreated;
        this.salary = salary;
        this.location = location;
        this.experience = experience;
        this.level = level;
        this.quantity = quantity;
        this.expiredAt = expiredAt;
        this.description = description;
        this.requirements = requirements;
        this.benefits = benefits;
        this.status = status;
        this.approveAt = approveAt;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.companyName = companyName;
        this.companyLogo = companyLogo;
        this.companyPhone = companyPhone;
        this.jobCategoryId = jobCategoryId;
        this.rejectReason = rejectReason;
    }

    public Job() {
    }

    public String getJobId() {
        return jobId;
    }

    public void setJobId(String jobId) {
        this.jobId = jobId;
    }

    public String getCompanyId() {
        return companyId;
    }

    public void setCompanyId(String companyId) {
        this.companyId = companyId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getUserCreated() {
        return userCreated;
    }

    public void setUserCreated(String userCreated) {
        this.userCreated = userCreated;
    }

    public JobSalary getSalary() {
        return salary;
    }

    public void setSalary(JobSalary salary) {
        this.salary = salary;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public JobExperience getExperience() {
        return experience;
    }

    public void setExperience(JobExperience experience) {
        this.experience = experience;
    }

    public JobEducation getEducation() {
        return education;
    }

    public void setEducation(JobEducation education) {
        this.education = education == null
                ? JobEducation.NO_REQUIREMENT : education;
        if (this.education == JobEducation.NO_REQUIREMENT) {
            this.educationImportant = false;
        }
    }

    public JobLevel getLevel() {
        return level;
    }

    public void setLevel(JobLevel level) {
        this.level = level;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public LocalDateTime getExpiredAt() {
        return expiredAt;
    }

    public void setExpiredAt(LocalDateTime expiredAt) {
        this.expiredAt = expiredAt;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getRequirements() {
        return requirements;
    }

    public void setRequirements(String requirements) {
        this.requirements = requirements;
    }

    public String getBenefits() {
        return benefits;
    }

    public void setBenefits(String benefits) {
        this.benefits = benefits;
    }

    public JobStatus getStatus() {
        return status;
    }

    public void setStatus(JobStatus status) {
        this.status = status;
    }

    public LocalDateTime getApproveAt() {
        return approveAt;
    }

    public void setApproveAt(LocalDateTime approveAt) {
        this.approveAt = approveAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public String getCompanyLogo() {
        return companyLogo;
    }

    public void setCompanyLogo(String companyLogo) {
        this.companyLogo = companyLogo;
    }

    public String getCompanyPhone() {
        return companyPhone;
    }

    public void setCompanyPhone(String companyPhone) {
        this.companyPhone = companyPhone;
    }

    public String getJobCategoryId() {
        return jobCategoryId;
    }

    public void setJobCategoryId(String jobCategoryId) {
        this.jobCategoryId = jobCategoryId;
    }

    public String getRejectReason() {
        return rejectReason;
    }

    public void setRejectReason(String rejectReason) {
        this.rejectReason = rejectReason;
    }

    public boolean isTechnicalImportant() {
        return technicalImportant;
    }

    public void setTechnicalImportant(boolean technicalImportant) {
        this.technicalImportant = technicalImportant;
    }

    public boolean isExperienceImportant() {
        return experienceImportant;
    }

    public void setExperienceImportant(boolean experienceImportant) {
        this.experienceImportant = experienceImportant;
    }

    public boolean isProjectImportant() {
        return projectImportant;
    }

    public void setProjectImportant(boolean projectImportant) {
        this.projectImportant = projectImportant;
    }

    public boolean isEducationImportant() {
        return educationImportant;
    }

    public void setEducationImportant(boolean educationImportant) {
        this.educationImportant = education != JobEducation.NO_REQUIREMENT
                && educationImportant;
    }

    public boolean isLanguageImportant() {
        return languageImportant;
    }

    public void setLanguageImportant(boolean languageImportant) {
        this.languageImportant = languageImportant;
    }

   
}
