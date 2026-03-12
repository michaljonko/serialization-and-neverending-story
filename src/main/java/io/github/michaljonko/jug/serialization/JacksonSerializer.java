package io.github.michaljonko.jug.serialization;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.UncheckedIOException;

import com.fasterxml.jackson.databind.ObjectMapper;

public final class JacksonSerializer implements Serializer {

	private final ObjectMapper objectMapper;

	public JacksonSerializer() {
		objectMapper = new ObjectMapper();
	}

	@Override
	public <T> boolean write(Object obj, Class<T> clazz, OutputStream out) {
		try (var writer = new OutputStreamWriter(out)) {
			objectMapper.writeValue(writer, obj);
			return true;
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}

	@Override
	public <T> T read(Class<T> clazz, InputStream in) {
		try (var reader = new InputStreamReader(in)) {
			return objectMapper.readValue(reader, clazz);
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}
}
