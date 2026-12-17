package reivajh06.kata7.sources;

import reivajh06.kata7.schemas.SeismSchema;

import java.util.List;

public interface SeismSource {

	List<SeismSchema> requestSeisms();

	List<SeismSchema> requestSeisms(RequestConfiguration configuration);
}
