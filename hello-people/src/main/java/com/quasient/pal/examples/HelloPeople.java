package com.quasient.pal.examples;

import java.util.ResourceBundle;

public class HelloPeople extends Polyglot implements Greeter {
	private static final String BUNDLE_BASE_NAME = "com.quasient.pal.examples.messages";
	public static int totalGreetings;

	public int instanceGreetingCount;

	public HelloPeople() {
		this("EN");
	}

	public HelloPeople(String languageCode) {
		setLocale(languageCode);
		this.instanceGreetingCount = 0;
	}

	private String getGreetingPrefix() {
		ResourceBundle bundle = ResourceBundle.getBundle(BUNDLE_BASE_NAME, getLocale());
		return bundle.getString("greeting");
	}

	@Override
	public void greet(String person) {
		System.out.printf("%s %s!%n", getGreetingPrefix(), person);
		instanceGreetingCount++;
		totalGreetings++;
	}

	@Override
	public String toString() {
		return "HelloPeople{"
				+ "language='" + getLocale().getLanguage() + '\''
				+ ", instanceGreetingCount=" + instanceGreetingCount
				+ '}';
	}

	public static void main(String[] args) {
		String[] names = args.length > 0 ? args : new String[] {"world"};

		HelloPeople greeter = new HelloPeople();
		for (String name : names) {
			greeter.greet(name);
		}

		greeter.setLocale("ES");
		for (String name : names) {
			greeter.greet(name);
		}

		HelloPeople frenchGreeter = new HelloPeople("FR");
		for (String name : names) {
			frenchGreeter.greet(name);
		}

		System.out.printf("%n%s%n%s%n", greeter, frenchGreeter);
		System.out.printf("Total greetings (all instances): %d%n", totalGreetings);
	}
}