package io.github.michaljonko.jug.serialization;

import java.io.InputStream;
import java.io.OutputStream;
import java.util.HashMap;
import java.util.LinkedHashMap;

import com.esotericsoftware.kryo.Kryo;
import com.esotericsoftware.kryo.io.Input;
import com.esotericsoftware.kryo.io.Output;
import com.esotericsoftware.kryo.serializers.ImmutableCollectionsSerializers;
import com.esotericsoftware.kryo.serializers.MapSerializer;

public final class KryoSerializer implements Serializer {

	private final Kryo kryo;

	public KryoSerializer(Class<?>[] register) {
		kryo = new Kryo();
		kryo.setAutoReset(true);
		kryo.setRegistrationRequired(true);
		kryo.setWarnUnregisteredClasses(true);

		kryo.register(HashMap.class, new MapSerializer<>());
		kryo.register(LinkedHashMap.class, new MapSerializer<>());
		ImmutableCollectionsSerializers.registerSerializers(kryo);

		for (Class<?> aClass : register) {
			kryo.register(aClass);
		}
	}

	@Override
	public <T> boolean write(Object obj, Class<T> clazz, OutputStream out) {
		try (var output = new Output(out)) {
			kryo.writeObject(output, obj);
			return true;
		} catch (Exception e) {
			throw new RuntimeException(e);
		}
	}

	@Override
	public <T> T read(Class<T> clazz, InputStream in) {
		try (var input = new Input(in)) {
			return kryo.readObject(input, clazz);
		} catch (Exception e) {
			throw new RuntimeException(e);
		}
	}
}
