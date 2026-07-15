SET XACT_ABORT ON;
BEGIN TRANSACTION;

/* Job importance flags: legacy jobs become important; new jobs default false. */
IF COL_LENGTH('dbo.tb_jobs', 'is_technical_important') IS NULL
BEGIN
    EXEC(N'ALTER TABLE dbo.tb_jobs ADD is_technical_important BIT NULL');
    EXEC(N'UPDATE dbo.tb_jobs SET is_technical_important = 1');
    EXEC(N'ALTER TABLE dbo.tb_jobs ALTER COLUMN is_technical_important BIT NOT NULL');
    EXEC(N'ALTER TABLE dbo.tb_jobs ADD CONSTRAINT DF_tb_jobs_technical_important DEFAULT (0) FOR is_technical_important');
END;

IF COL_LENGTH('dbo.tb_jobs', 'is_experience_important') IS NULL
BEGIN
    EXEC(N'ALTER TABLE dbo.tb_jobs ADD is_experience_important BIT NULL');
    EXEC(N'UPDATE dbo.tb_jobs SET is_experience_important = 1');
    EXEC(N'ALTER TABLE dbo.tb_jobs ALTER COLUMN is_experience_important BIT NOT NULL');
    EXEC(N'ALTER TABLE dbo.tb_jobs ADD CONSTRAINT DF_tb_jobs_experience_important DEFAULT (0) FOR is_experience_important');
END;

IF COL_LENGTH('dbo.tb_jobs', 'is_project_important') IS NULL
BEGIN
    EXEC(N'ALTER TABLE dbo.tb_jobs ADD is_project_important BIT NULL');
    EXEC(N'UPDATE dbo.tb_jobs SET is_project_important = 1');
    EXEC(N'ALTER TABLE dbo.tb_jobs ALTER COLUMN is_project_important BIT NOT NULL');
    EXEC(N'ALTER TABLE dbo.tb_jobs ADD CONSTRAINT DF_tb_jobs_project_important DEFAULT (0) FOR is_project_important');
END;

IF COL_LENGTH('dbo.tb_jobs', 'is_education_important') IS NULL
BEGIN
    EXEC(N'ALTER TABLE dbo.tb_jobs ADD is_education_important BIT NULL');
    EXEC(N'UPDATE dbo.tb_jobs SET is_education_important = 1');
    EXEC(N'ALTER TABLE dbo.tb_jobs ALTER COLUMN is_education_important BIT NOT NULL');
    EXEC(N'ALTER TABLE dbo.tb_jobs ADD CONSTRAINT DF_tb_jobs_education_important DEFAULT (0) FOR is_education_important');
END;

IF COL_LENGTH('dbo.tb_jobs', 'is_language_important') IS NULL
BEGIN
    EXEC(N'ALTER TABLE dbo.tb_jobs ADD is_language_important BIT NULL');
    EXEC(N'UPDATE dbo.tb_jobs SET is_language_important = 1');
    EXEC(N'ALTER TABLE dbo.tb_jobs ALTER COLUMN is_language_important BIT NOT NULL');
    EXEC(N'ALTER TABLE dbo.tb_jobs ADD CONSTRAINT DF_tb_jobs_language_important DEFAULT (0) FOR is_language_important');
END;

/* Effective-weight and importance snapshots preserve historical results. */
IF COL_LENGTH('dbo.tb_cv_match_results', 'technical_weight') IS NULL
BEGIN
    EXEC(N'ALTER TABLE dbo.tb_cv_match_results ADD technical_weight DECIMAL(7,4) NULL');
    EXEC(N'UPDATE dbo.tb_cv_match_results SET technical_weight = 45.0000');
    EXEC(N'ALTER TABLE dbo.tb_cv_match_results ALTER COLUMN technical_weight DECIMAL(7,4) NOT NULL');
    EXEC(N'ALTER TABLE dbo.tb_cv_match_results ADD CONSTRAINT DF_cv_match_technical_weight DEFAULT (35.0000) FOR technical_weight');
END;

IF COL_LENGTH('dbo.tb_cv_match_results', 'experience_weight') IS NULL
BEGIN
    EXEC(N'ALTER TABLE dbo.tb_cv_match_results ADD experience_weight DECIMAL(7,4) NULL');
    EXEC(N'UPDATE dbo.tb_cv_match_results SET experience_weight = 15.0000');
    EXEC(N'ALTER TABLE dbo.tb_cv_match_results ALTER COLUMN experience_weight DECIMAL(7,4) NOT NULL');
    EXEC(N'ALTER TABLE dbo.tb_cv_match_results ADD CONSTRAINT DF_cv_match_experience_weight DEFAULT (20.0000) FOR experience_weight');
END;

IF COL_LENGTH('dbo.tb_cv_match_results', 'project_weight') IS NULL
BEGIN
    EXEC(N'ALTER TABLE dbo.tb_cv_match_results ADD project_weight DECIMAL(7,4) NULL');
    EXEC(N'UPDATE dbo.tb_cv_match_results SET project_weight = 15.0000');
    EXEC(N'ALTER TABLE dbo.tb_cv_match_results ALTER COLUMN project_weight DECIMAL(7,4) NOT NULL');
    EXEC(N'ALTER TABLE dbo.tb_cv_match_results ADD CONSTRAINT DF_cv_match_project_weight DEFAULT (20.0000) FOR project_weight');
END;

IF COL_LENGTH('dbo.tb_cv_match_results', 'education_weight') IS NULL
BEGIN
    EXEC(N'ALTER TABLE dbo.tb_cv_match_results ADD education_weight DECIMAL(7,4) NULL');
    EXEC(N'UPDATE dbo.tb_cv_match_results SET education_weight = 10.0000');
    EXEC(N'ALTER TABLE dbo.tb_cv_match_results ALTER COLUMN education_weight DECIMAL(7,4) NOT NULL');
    EXEC(N'ALTER TABLE dbo.tb_cv_match_results ADD CONSTRAINT DF_cv_match_education_weight DEFAULT (10.0000) FOR education_weight');
END;

IF COL_LENGTH('dbo.tb_cv_match_results', 'language_weight') IS NULL
BEGIN
    EXEC(N'ALTER TABLE dbo.tb_cv_match_results ADD language_weight DECIMAL(7,4) NULL');
    EXEC(N'UPDATE dbo.tb_cv_match_results SET language_weight = 15.0000');
    EXEC(N'ALTER TABLE dbo.tb_cv_match_results ALTER COLUMN language_weight DECIMAL(7,4) NOT NULL');
    EXEC(N'ALTER TABLE dbo.tb_cv_match_results ADD CONSTRAINT DF_cv_match_language_weight DEFAULT (15.0000) FOR language_weight');
END;

IF COL_LENGTH('dbo.tb_cv_match_results', 'is_technical_important') IS NULL
    EXEC(N'ALTER TABLE dbo.tb_cv_match_results ADD is_technical_important BIT NOT NULL CONSTRAINT DF_cv_match_technical_important DEFAULT (1) WITH VALUES');

IF COL_LENGTH('dbo.tb_cv_match_results', 'is_experience_important') IS NULL
    EXEC(N'ALTER TABLE dbo.tb_cv_match_results ADD is_experience_important BIT NOT NULL CONSTRAINT DF_cv_match_experience_important DEFAULT (1) WITH VALUES');

IF COL_LENGTH('dbo.tb_cv_match_results', 'is_project_important') IS NULL
    EXEC(N'ALTER TABLE dbo.tb_cv_match_results ADD is_project_important BIT NOT NULL CONSTRAINT DF_cv_match_project_important DEFAULT (1) WITH VALUES');

IF COL_LENGTH('dbo.tb_cv_match_results', 'is_education_important') IS NULL
    EXEC(N'ALTER TABLE dbo.tb_cv_match_results ADD is_education_important BIT NOT NULL CONSTRAINT DF_cv_match_education_important DEFAULT (1) WITH VALUES');

IF COL_LENGTH('dbo.tb_cv_match_results', 'is_language_important') IS NULL
    EXEC(N'ALTER TABLE dbo.tb_cv_match_results ADD is_language_important BIT NOT NULL CONSTRAINT DF_cv_match_language_important DEFAULT (1) WITH VALUES');

COMMIT TRANSACTION;
