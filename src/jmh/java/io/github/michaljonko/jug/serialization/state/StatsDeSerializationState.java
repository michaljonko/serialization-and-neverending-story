package io.github.michaljonko.jug.serialization.state;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.security.SecureRandom;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.LongStream;

import org.openjdk.jmh.annotations.Level;
import org.openjdk.jmh.annotations.Param;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.annotations.TearDown;

import io.github.michaljonko.jug.serialization.ForySerializer;
import io.github.michaljonko.jug.serialization.GsonSerializer;
import io.github.michaljonko.jug.serialization.JacksonSerializer;
import io.github.michaljonko.jug.serialization.KryoSerializer;
import io.github.michaljonko.jug.serialization.ProtoBufSerializer;
import io.github.michaljonko.jug.serialization.Serializer;
import io.github.michaljonko.jug.serialization.vo.Stats;

@State(Scope.Benchmark)
public class StatsDeSerializationState {

	private final Path tempDir = Paths.get(System.getProperty("java.io.tmpdir"));
	@Param({ "1", "100", "100000" })
	private int mapSize;
	@Param({ "gson", "jackson", "kryo", "fory", "protobuf" })
	private String serializerType;
	private Serializer serializer;
	private Path path;

	@Setup(Level.Iteration)
	public void setup() throws IOException {
		serializer = switch (serializerType) {
			case "gson" -> new GsonSerializer();
			case "jackson" -> new JacksonSerializer();
			case "kryo" -> new KryoSerializer(new Class<?>[] { Stats.Stat.class, Stats.class });
			case "fory" -> new ForySerializer(new Class<?>[] { Stats.Stat.class, Stats.class });
			case "protobuf" -> new ProtoBufSerializer();
			default -> null;
		};

		path = switch (serializerType) {
			case "gson" -> tempDir.resolve("gson.json");
			case "jackson" -> tempDir.resolve("jsckson.json");
			case "kryo" -> tempDir.resolve("kryo.bin");
			case "fory" -> tempDir.resolve("fory.bin");
			case "protobuf" -> tempDir.resolve("proto.bin");
			default -> null;
		};

		var secureRandom = new SecureRandom();
		var stats = new Stats(
				"JMH " + System.currentTimeMillis(),
				LongStream.range(0, mapSize).boxed()
						.collect(Collectors.toMap(
								Function.identity(),
								ignored -> new Stats.Stat(
										secureRandom.nextLong(1_000, 9_9999),
										secureRandom.nextLong(1, 9),
										secureRandom.nextInt(1_024, 2_048)))));

		try (var outputStream = Files.newOutputStream(path, StandardOpenOption.CREATE, StandardOpenOption.WRITE,
				StandardOpenOption.TRUNCATE_EXISTING)) {
			serializer.write(stats, Stats.class, outputStream);
		}
	}

	@TearDown(Level.Iteration)
	public void tearDown() throws IOException {
		Files.deleteIfExists(path);
	}

	public Serializer serializer() {
		return serializer;
	}

	public Path path() {
		return path;
	}
}
