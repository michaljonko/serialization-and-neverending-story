package io.github.michaljonko.jug.serialization;

import static java.util.Objects.nonNull;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.util.stream.Collectors;

import com.google.common.collect.Maps;

import io.github.michaljonko.jug.serialization.vo.JUG;
import io.github.michaljonko.jug.serialization.vo.Stats;

public final class ProtoBufSerializer implements Serializer {

	@Override
	public <T> boolean write(Object obj, Class<T> clazz, OutputStream out) {
		try {
			var message = switch (clazz) {
				case Class<?> c when c == JUG.class -> {
					var jug = (JUG) obj;
					yield io.github.michaljonko.jug.serialization.proto.JUG.newBuilder()
							.setName(jug.name())
							.setNumberOfMembers(jug.numberOfMembers())
							.setAverageMeetingFill(jug.averageMeetingFill())
							.setAddress(io.github.michaljonko.jug.serialization.proto.JUG.Address.newBuilder()
									.setCity(jug.address().city())
									.setZip(jug.address().zip())
									.setStreet(jug.address().street())
									.build())
							.setContact(io.github.michaljonko.jug.serialization.proto.JUG.Contact.newBuilder()
									.setEmail(jug.contact().email())
									.setPhone(jug.contact().phone())
									.build())
							.addAllCommittee(jug.committee().stream().map(member ->
											io.github.michaljonko.jug.serialization.proto.JUG.Member.newBuilder()
													.setName(member.name())
													.setSurname(member.surname())
													.setContact(io.github.michaljonko.jug.serialization.proto.JUG.Contact.newBuilder()
															.setEmail(member.contact().email())
															.setPhone(member.contact().phone()))
													.build())
									.collect(Collectors.toSet()))
							.build();
				}
				case Class<?> c when c == Stats.class -> {
					var stats = (Stats) obj;
					yield io.github.michaljonko.jug.serialization.proto.Stats.newBuilder()
							.setName(stats.name())
							.putAllStats(Maps.transformValues(stats.stats(),
									stat -> io.github.michaljonko.jug.serialization.proto.Stats.Stat.newBuilder()
											.setValue(stat.value())
											.setError(stat.error()).setSamples(stat.samples()).build()))
							.build();
				}
				default -> null;
			};

			if (nonNull(message)) {
				message.writeTo(out);
				return true;
			}
			return false;
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}

	@Override
	public <T> T read(Class<T> clazz, InputStream in) {
		return clazz.cast(
				switch (clazz) {
					case Class<?> c when c == JUG.class -> {
						try {
							var message = io.github.michaljonko.jug.serialization.proto.JUG.parseFrom(in);
							yield new JUG(
									message.getName(),
									new JUG.Address(message.getAddress().getCity(),
											message.getAddress().getZip(),
											message.getAddress().getStreet()),
									new JUG.Contact(message.getContact().getEmail(),
											message.getContact().getPhone()),
									message.getCommitteeList().stream()
											.map(member -> new JUG.Member(member.getName(), member.getSurname(),
													new JUG.Contact(member.getContact().getEmail(),
															member.getContact().getPhone()))).collect(Collectors.toSet()),
									message.getNumberOfMembers(),
									message.getAverageMeetingFill()
							);
						} catch (IOException e) {
							throw new UncheckedIOException(e);
						}
					}
					case Class<?> c when c == Stats.class -> {
						try {
							var message = io.github.michaljonko.jug.serialization.proto.Stats.parseFrom(in);
							yield new Stats(message.getName(),
									Maps.transformValues(message.getStatsMap(),
											input -> new Stats.Stat(input.getValue(), input.getError(), input.getSamples())));
						} catch (IOException e) {
							throw new UncheckedIOException(e);
						}
					}
					default -> null;
				});
	}
}
