package io.github.michaljonko.jug.serialization.state;

import java.security.SecureRandom;
import java.util.Set;

import org.openjdk.jmh.annotations.Level;
import org.openjdk.jmh.annotations.Param;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;

import io.github.michaljonko.jug.serialization.ForySerializer;
import io.github.michaljonko.jug.serialization.GsonSerializer;
import io.github.michaljonko.jug.serialization.JacksonSerializer;
import io.github.michaljonko.jug.serialization.KryoSerializer;
import io.github.michaljonko.jug.serialization.ProtoBufSerializer;
import io.github.michaljonko.jug.serialization.Serializer;
import io.github.michaljonko.jug.serialization.vo.JUG;

@State(Scope.Benchmark)
public class JugSerializationState {

	private JUG jug;
	private Serializer serializer;
	@Param({ "gson", "jackson", "kryo", "fory", "protobuf" })
	private String serializerType;

	@Setup(Level.Trial)
	public void setup() {
		var secureRandom = new SecureRandom();

		serializer = switch (serializerType) {
			case "gson" -> new GsonSerializer();
			case "jackson" -> new JacksonSerializer();
			case "kryo" ->
					new KryoSerializer(new Class<?>[] { JUG.class, JUG.Address.class, JUG.Contact.class, JUG.Member.class });
			case "fory" ->
					new ForySerializer(new Class<?>[] { JUG.class, JUG.Address.class, JUG.Contact.class, JUG.Member.class });
			case "protobuf" -> new ProtoBufSerializer();
			default -> null;
		};

		jug = new JUG("Java Users Group",
				new JUG.Address("Gdynia", "81-600", "10 Lutego 10"),
				new JUG.Contact("jug@jug.pl", "+48123456789"),
				Set.of(new JUG.Member("Jan", "Kowalski", new JUG.Contact("jan.kowalski@mail.com", "+48123456789"))),
				secureRandom.nextInt(),
				secureRandom.nextDouble());
	}

	public JUG jug() {
		return jug;
	}

	public Serializer serializer() {
		return serializer;
	}
}
