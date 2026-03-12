package io.github.michaljonko.jug.serialization;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.util.concurrent.TimeUnit;

import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Fork;
import org.openjdk.jmh.annotations.Measurement;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Warmup;

import io.github.michaljonko.jug.serialization.state.JugSerializationState;
import io.github.michaljonko.jug.serialization.state.StatsDeSerializationState;
import io.github.michaljonko.jug.serialization.state.StatsSerializationState;
import io.github.michaljonko.jug.serialization.vo.JUG;
import io.github.michaljonko.jug.serialization.vo.Stats;

@BenchmarkMode({ Mode.Throughput })
@OutputTimeUnit(TimeUnit.MICROSECONDS)
@Fork(value = 1, warmups = 1, jvmArgs = { "-Xms128m", "-Xmx128m" })
@Measurement(iterations = 10, time = 5, timeUnit = TimeUnit.SECONDS)
@Warmup(iterations = 3, time = 5, timeUnit = TimeUnit.SECONDS)
public class StatsSerializationBenchmark {

	@Benchmark
	public boolean jug_serialization(JugSerializationState state) throws IOException {
		var serializer = state.serializer();
		var jug = state.jug();
		try (var output = OutputStream.nullOutputStream()) {
			return serializer.write(jug, JUG.class, output);
		}
	}

	@Benchmark
	public boolean stats_serialization(StatsSerializationState state) throws IOException {
		var serializer = state.serializer();
		var stats = state.stats();
		try (var output = OutputStream.nullOutputStream()) {
			return serializer.write(stats, Stats.class, output);
		}
	}

	@Benchmark
	public Stats stats_deserialization(StatsDeSerializationState state) throws IOException {
		var serializer = state.serializer();
		var path = state.path();
		try (var input = Files.newInputStream(path)) {
			return serializer.read(Stats.class, input);
		}
	}
}

