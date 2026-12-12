package com.cognixia.jump.jdbc.project;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.sql.Date;
import java.util.OptionalInt;
import java.util.Scanner;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

// covers the console input helpers; none of these paths touch the database
class MainMenuTest {

	private final PrintStream originalOut = System.out;
	private final ByteArrayOutputStream out = new ByteArrayOutputStream();

	@BeforeEach
	void captureOutput() {
		System.setOut(new PrintStream(out, true));
	}

	@AfterEach
	void restoreOutput() {
		System.setOut(originalOut);
	}

	private static Scanner input(String text) {
		return new Scanner(text);
	}

	@Test
	void readIntReturnsTheNumberAndConsumesTheWholeLine() {
		Scanner in = input(" 42 \nnext line\n");
		assertEquals(OptionalInt.of(42), MainMenu.readInt(in, "id?"));
		// the newline is gone, so the next read gets the next line (nextInt() left it behind)
		assertEquals("next line", in.nextLine());
	}

	@Test
	void readIntAsksAgainUntilItGetsANumber() {
		assertEquals(OptionalInt.of(7), MainMenu.readInt(input("abc\n\n7\n"), "id?"));
		assertTrue(out.toString().contains("Please enter a whole number"));
	}

	@Test
	void readIntIsEmptyWhenInputRunsOut() {
		assertEquals(OptionalInt.empty(), MainMenu.readInt(input("abc\n"), "id?"));
	}

	@Test
	void readDateAsksAgainOnABadFormat() {
		assertEquals(Date.valueOf("2000-01-15"), MainMenu.readDate(input("01/15/2000\n2000-01-15\n"), "dob?"));
		assertTrue(out.toString().contains("YYYY-MM-DD"));
	}

	@Test
	void readDateIsNullWhenInputRunsOut() {
		assertNull(MainMenu.readDate(input(""), "dob?"));
	}

	@Test
	void askToContinueAcceptsYInEitherCase() {
		assertTrue(MainMenu.askToContinue(input("y\n")));
		assertTrue(MainMenu.askToContinue(input(" Y \n")));
		assertFalse(MainMenu.askToContinue(input("n\n")));
		assertFalse(MainMenu.askToContinue(input("")));
	}

	@Test
	void unknownMenuChoiceIsReportedInsteadOfIgnored() {
		MainMenu.runScenario(input("9\n"));
		assertTrue(out.toString().contains("\"9\" is not an option"));
	}

	@Test
	void runScenarioDoesNotCrashWhenInputIsEmpty() {
		MainMenu.runScenario(input(""));
		assertTrue(out.toString().contains("is not an option"));
	}
}
