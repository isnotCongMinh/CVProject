package service.matching.education;

import java.util.List;
import model.EducationEvidence;

/** Raw JSON fallback boundary, kept injectable for deterministic tests. */
public interface EducationClassificationFallback {
    String classify(List<EducationEvidence> entries,
            List<Integer> originalEntryIndexes) throws Exception;
}
