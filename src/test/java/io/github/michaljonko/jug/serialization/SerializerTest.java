package io.github.michaljonko.jug.serialization;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import org.junit.jupiter.api.io.CleanupMode;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import io.github.michaljonko.jug.serialization.vo.JUG;
import io.github.michaljonko.jug.serialization.vo.Stats;

class SerializerTest {

	private final SecureRandom random = new SecureRandom();
	private final Instant now = Instant.now();
	private final JUG jug = new JUG("Łódź JUG",
			new JUG.Address("Łódź", "00-000", "Piotrkowska"),
			new JUG.Contact("lodz@jug.pl", "+48"),
			Set.of(new JUG.Member("Jan", "Kowalski", new JUG.Contact("jk@jk.com", "+48666"))),
			1_000,
			2.5d);
	private final Stats stats = new Stats(
			"test",
			IntStream.range(0, 100_000)
					.mapToObj(now::plusSeconds)
					.collect(Collectors.toMap(
							Instant::getEpochSecond,
							ignore -> new Stats.Stat(random.nextLong(10000, 99990), random.nextLong(100, 999),
									random.nextInt(100, 999)))));
	@TempDir(cleanup = CleanupMode.ALWAYS)
	Path tempDir;

	private static Stream<Serializer> serializers() {
		return Stream.of(
				new GsonSerializer(),
				new JacksonSerializer(),
				new KryoSerializer(
						new Class<?>[] { JUG.class, JUG.Address.class, JUG.Contact.class, JUG.Member.class, Stats.class,
								Stats.Stat.class
						}),
				new ForySerializer(
						new Class<?>[] { JUG.class, JUG.Address.class, JUG.Contact.class, JUG.Member.class, Stats.class,
								Stats.Stat.class
						}),
				new ProtoBufSerializer()
		);
	}

	@ParameterizedTest
	@MethodSource("serializers")
	void jug(Serializer serializer) throws IOException {
		var file = tempDir.resolve(UUID.randomUUID() + ".bin");

		try (var output = Files.newOutputStream(file)) {
			assertTrue(serializer.write(jug, JUG.class, output));
		}

		try (var input = Files.newInputStream(file)) {
			var result = serializer.read(JUG.class, input);

			assertEquals(jug, result);
		}
	}

	@ParameterizedTest
	@MethodSource("serializers")
	void map(Serializer serializer) throws IOException {
		var file = tempDir.resolve(UUID.randomUUID() + ".bin");

		try (var output = Files.newOutputStream(file)) {
			assertTrue(serializer.write(stats, Stats.class, output));
		}

		try (var input = Files.newInputStream(file)) {
			var result = serializer.read(Stats.class, input);

			assertEquals(stats, result);
		}
	}

	@ParameterizedTest
	@MethodSource("serializers")
	void fileSizes(Serializer serializer) throws IOException {
		var jugFile = tempDir.resolve(serializer.getClass().getSimpleName() + "-jug.output");
		var statsFile = tempDir.resolve(serializer.getClass().getSimpleName() + "-map.output");

		try (var output = Files.newOutputStream(jugFile)) {
			assertTrue(serializer.write(jug, JUG.class, output));
		}

		try (var output = Files.newOutputStream(statsFile)) {
			assertTrue(serializer.write(stats, Stats.class, output));
		}

		System.out.println(serializer.getClass().getSimpleName() + " jug file size: " + Files.size(jugFile));
		System.out.println(serializer.getClass().getSimpleName() + " stats file size: " + Files.size(statsFile));
	}
}