package reivajh06.kata7;

import reivajh06.kata7.domain.model.Seism;

import java.util.List;

public record ProviderResult(
		int skipped,
		List<Seism> seisms
) {
}
