package io.github.michaljonko.jug.riddle;

import java.time.Instant;
import java.util.Scanner;
import java.util.concurrent.atomic.AtomicBoolean;

public final class GarbageCollectorApp {

	private static final AtomicBoolean RUNNING = new AtomicBoolean(true);
	private static byte[] bytes;

	public static void main(String[] args) {

		System.out.println("a -> allocation");
		System.out.println("n -> null");
		System.out.println("g -> System.gc()");
		System.out.println("q,e -> exit");
		System.out.println("Press key+<enter>");
		try (var scanner = new Scanner(System.in)) {
			while (RUNNING.get()) {
				var line = scanner.next();
				switch (line) {
					case "a" -> {
						System.out.println(Instant.now() + ": Allocation");
						bytes = new byte[32 * 1_024 * 1_024];
					}
					case "n" -> {
						System.out.println(Instant.now() + ": Null");
						bytes = null;
					}
					case "g" -> {
						System.out.println(Instant.now() + ": System.gc()");
						System.gc();
					}
					case "q", "e" -> {
						if (bytes != null) {
							bytes[bytes.length - 1] = -127;
						}
						RUNNING.set(false);
					}
				}
			}
		}
		System.out.println("QUIT");
	}
}
