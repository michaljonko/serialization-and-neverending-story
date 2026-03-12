package io.github.michaljonko.jug.serialization.vo;

import java.util.Map;

public record Stats(
		String name,
		Map<Long, Stat> stats) {

	public record Stat(
			double value,
			double error,
			int samples) {

	}
}
