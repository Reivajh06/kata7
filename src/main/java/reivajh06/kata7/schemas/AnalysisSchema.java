package reivajh06.kata7.schemas;

import reivajh06.kata7.domain.model.Seism;
import reivajh06.kata7.domain.model.SeismicClass;
import reivajh06.kata7.domain.model.SeismicType;

import java.util.Map;

public record AnalysisSchema(
		String generatedAt,
		int total,
		int skipped,
		Map<SeismicClass, Integer> byClass,
		Map<SeismicType, Integer> byType,
		Seism strongest
) {
}
