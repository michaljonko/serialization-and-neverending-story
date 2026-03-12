package io.github.michaljonko.jug.serialization;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.UncheckedIOException;

import com.google.gson.Gson;

public final class GsonSerializer implements Serializer {

	private final Gson gson;

	public GsonSerializer() {
		gson = new Gson();
	}

	@Override
	public <T> boolean write(Object obj, Class<T> clazz, OutputStream out) {
		try (var writer = new OutputStreamWriter(out)) {
			gson.toJson(obj, clazz, writer);
			return true;
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}

	@Override
	public <T> T read(Class<T> clazz, InputStream in) {
		try (var reader = new InputStreamReader(in)) {
			return gson.fromJson(reader, clazz);
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}
}
