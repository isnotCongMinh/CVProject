package service.matching.semantic;

public interface SemanticSkillRelationClient {

    SkillRelationResponse findBestMatches(SkillRelationRequest request)
            throws Exception;
}
