SET XACT_ABORT ON;
BEGIN TRANSACTION;

/*
 * Correct defaults in databases where the dynamic-weight migration was
 * already applied. Existing rows are snapshots and are intentionally not
 * rewritten; rerunning matching updates the selected result through the DAO.
 */
DECLARE @constraint_name SYSNAME;
DECLARE @sql NVARCHAR(MAX);

SELECT @constraint_name = dc.name
FROM sys.default_constraints dc
INNER JOIN sys.columns c
    ON c.object_id = dc.parent_object_id
   AND c.column_id = dc.parent_column_id
WHERE dc.parent_object_id = OBJECT_ID(N'dbo.tb_cv_match_results')
  AND c.name = N'technical_weight';
IF @constraint_name IS NOT NULL
BEGIN
    SET @sql = N'ALTER TABLE dbo.tb_cv_match_results DROP CONSTRAINT '
        + QUOTENAME(@constraint_name);
    EXEC sp_executesql @sql;
END;
ALTER TABLE dbo.tb_cv_match_results
    ADD CONSTRAINT DF_cv_match_technical_weight
    DEFAULT (35.0000) FOR technical_weight;

SET @constraint_name = NULL;
SELECT @constraint_name = dc.name
FROM sys.default_constraints dc
INNER JOIN sys.columns c
    ON c.object_id = dc.parent_object_id
   AND c.column_id = dc.parent_column_id
WHERE dc.parent_object_id = OBJECT_ID(N'dbo.tb_cv_match_results')
  AND c.name = N'experience_weight';
IF @constraint_name IS NOT NULL
BEGIN
    SET @sql = N'ALTER TABLE dbo.tb_cv_match_results DROP CONSTRAINT '
        + QUOTENAME(@constraint_name);
    EXEC sp_executesql @sql;
END;
ALTER TABLE dbo.tb_cv_match_results
    ADD CONSTRAINT DF_cv_match_experience_weight
    DEFAULT (20.0000) FOR experience_weight;

SET @constraint_name = NULL;
SELECT @constraint_name = dc.name
FROM sys.default_constraints dc
INNER JOIN sys.columns c
    ON c.object_id = dc.parent_object_id
   AND c.column_id = dc.parent_column_id
WHERE dc.parent_object_id = OBJECT_ID(N'dbo.tb_cv_match_results')
  AND c.name = N'project_weight';
IF @constraint_name IS NOT NULL
BEGIN
    SET @sql = N'ALTER TABLE dbo.tb_cv_match_results DROP CONSTRAINT '
        + QUOTENAME(@constraint_name);
    EXEC sp_executesql @sql;
END;
ALTER TABLE dbo.tb_cv_match_results
    ADD CONSTRAINT DF_cv_match_project_weight
    DEFAULT (20.0000) FOR project_weight;

COMMIT TRANSACTION;
