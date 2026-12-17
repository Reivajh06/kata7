package reivajh06.kata7.schemas;

public record SeismSchema(
		String id,
		PropertiesSchema properties,
		GeometrySchema geometry
) {
}
