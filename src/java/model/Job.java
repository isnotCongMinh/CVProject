package model;

import enums.JobExperience;
import enums.JobLevel;
import enums.JobSalary;
import enums.JobStatus;
import java.time.LocalDateTime;
import java.util.List;

public class Job {

    private String jobId;
    private String companyId;
    private String title;
    private String userCreated;
    private JobSalary salary;
    private String location;
    private JobExperience experience;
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

    public Job() {
    }

    public Job(String jobId, String companyId, String title, String userCreated, JobSalary salary, String location, JobExperience experience, JobLevel level, int quantity, LocalDateTime expiredAt, String description, String requirements, String benefits, JobStatus status, LocalDateTime approveAt, LocalDateTime createdAt, LocalDateTime updatedAt) {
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
    }

    public String getJobId() {
        return jobId;
    }

    public String getCompanyId() {
        return companyId;
    }

    public String getTitle() {
        return title;
    }

    public String getUserCreated() {
        return userCreated;
    }

    public JobSalary getSalary() {
        return salary;
    }

    public String getLocation() {
        return location;
    }

    public JobExperience getExperience() {
        return experience;
    }

    public JobLevel getLevel() {
        return level;
    }

    public int getQuantity() {
        return quantity;
    }

    public LocalDateTime getExpiredAt() {
        return expiredAt;
    }

    public String getDescription() {
        return description;
    }

    public String getRequirements() {
        return requirements;
    }

    public String getBenefits() {
        return benefits;
    }

    public JobStatus getStatus() {
        return status;
    }

    public LocalDateTime getApproveAt() {
        return approveAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setJobId(String jobId) {
        this.jobId = jobId;
    }

    public void setCompanyId(String companyId) {
        this.companyId = companyId;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setUserCreated(String userCreated) {
        this.userCreated = userCreated;
    }

    public void setSalary(JobSalary salary) {
        this.salary = salary;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public void setExperience(JobExperience experience) {
        this.experience = experience;
    }

    public void setLevel(JobLevel level) {
        this.level = level;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public void setExpiredAt(LocalDateTime expiredAt) {
        this.expiredAt = expiredAt;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setRequirements(String requirements) {
        this.requirements = requirements;
    }

    public void setBenefits(String benefits) {
        this.benefits = benefits;
    }

    public void setStatus(JobStatus status) {
        this.status = status;
    }

    public void setApproveAt(LocalDateTime approveAt) {
        this.approveAt = approveAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    
}