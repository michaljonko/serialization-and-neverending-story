package io.github.michaljonko.jug.serialization;

import java.io.InputStream;
import java.io.OutputStream;

public interface Serializer {

	<T> boolean write(Object obj, Class<T> clazz, OutputStream out);

	<T> T read(Class<T> clazz, InputStream in);
}
