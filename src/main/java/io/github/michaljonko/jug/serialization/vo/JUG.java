package io.github.michaljonko.jug.serialization.vo;

import java.util.Set;

public record JUG(
		String name,
		Address address,
		Contact contact,
		Set<Member> committee,
		int numberOfMembers,
		double averageMeetingFill) {

	public record Address(
			String city,
			String zip,
			String street) {

	}

	public record Contact(
			String email,
			String phone) {

	}

	public record Member(
			String name,
			String surname,
			Contact contact) {

	}
}
