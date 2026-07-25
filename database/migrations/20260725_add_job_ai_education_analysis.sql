IF OBJECT_ID('dbo.tb_job_ai_education_analysis', 'U') IS NULL
BEGIN
    CREATE TABLE dbo.tb_job_ai_education_analysis (
        job_id VARCHAR(100) NOT NULL,
        candidate_requirements_hash CHAR(64) NOT NULL,
        education_requirement VARCHAR(50) NOT NULL,
        analysis_version VARCHAR(50) NOT NULL,
        major_requirement_found BIT NOT NULL,
        required_majors NVARCHAR(MAX) NOT NULL,
        allows_related_majors BIT NOT NULL,
        created_at DATETIME2 NOT NULL,
        updated_at DATETIME2 NOT NULL,
        CONSTRAINT PK_job_ai_education_analysis PRIMARY KEY (job_id)
    );
END;
