package service.matching.semantic;

/** One semantic request boundary for every unresolved section of one CV. */
public interface SemanticMatchingBatchClient {

    SemanticMatchingBatchResponse evaluate(
            SemanticMatchingBatchRequest request) throws Exception;
}
