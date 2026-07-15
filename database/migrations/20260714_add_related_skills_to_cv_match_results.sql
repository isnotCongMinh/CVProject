IF COL_LENGTH('dbo.tb_cv_match_results', 'related_skills') IS NULL
BEGIN
    ALTER TABLE dbo.tb_cv_match_results
        ADD related_skills NVARCHAR(MAX) NULL;
END;
