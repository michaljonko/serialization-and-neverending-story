package io.github.michaljonko.jug.serialization;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UncheckedIOException;

import org.apache.fory.Fory;
import org.apache.fory.config.CompatibleMode;
import org.apache.fory.config.Language;
import org.apache.fory.io.ForyInputStream;
import org.apache.fory.logging.LoggerFactory;

public final class ForySerializer implements Serializer {

	private final Fory fory;

	public ForySerializer(Class<?>[] register) {
		fory = Fory.builder()
				.withLanguage(Language.XLANG)
				.withCompatibleMode(CompatibleMode.COMPATIBLE)
				.withAsyncCompilation(true)
				.registerGuavaTypes(true)
				.build();

		for (int i = 0; i < register.length; i++) {
			fory.register(register[i], i + 1);
		}

		LoggerFactory.disableLogging();
	}

	@Override
	public <T> boolean write(Object obj, Class<T> clazz, OutputStream out) {
		fory.serialize(out, obj);
		return true;
	}

	@Override
	public <T> T read(Class<T> clazz, InputStream in) {
		try (var fin = new ForyInputStream(in)) {
			return clazz.cast(fory.deserialize(fin));
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}
}
