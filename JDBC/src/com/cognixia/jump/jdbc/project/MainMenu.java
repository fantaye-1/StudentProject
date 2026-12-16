package com.cognixia.jump.jdbc.project;
import java.sql.Date;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.OptionalInt;
import java.util.Scanner;

import com.cognixia.jump.jdbc.dao.Department;
import com.cognixia.jump.jdbc.dao.DepartmentDAOImp;

public class MainMenu {

	public static void main(String[] args) {
		
		// Where to put Scanner open and close is tricky (I may need to use a while loop instead of recalling method)
		// I'll start by opening and closing inside main and passing it to runScenario
		// I don't know if Scanner is OK like this but it's working
		// one Scanner and a loop: calling main() again opened a new Scanner on System.in
		// each time, and next() left the newline behind so the menu read an empty choice
		Scanner input = new Scanner(System.in);
		do {
			runScenario(input);
		} while (askToContinue(input));

		System.out.println("Thank you. Goodbye.");
		input.close();
	}

	// asks whether to show the menu again; anything other than Y (or no more input) means no
	static boolean askToContinue(Scanner input) {
		System.out.println("Would you like to go back to main menu? Y or N");
		return input.hasNextLine() && input.nextLine().trim().equalsIgnoreCase("Y");
	}

	// reads a whole line and keeps asking until it is a whole number;
	// empty when the input runs out (instead of NumberFormatException / InputMismatchException)
	static OptionalInt readInt(Scanner input, String prompt) {
		System.out.println(prompt);
		while (input.hasNextLine()) {
			String line = input.nextLine().trim();
			try {
				return OptionalInt.of(Integer.parseInt(line));
			} catch (NumberFormatException e) {
				System.out.println("Please enter a whole number:");
			}
		}
		return OptionalInt.empty();
	}

	// reads a YYYY-MM-DD date, asking again on a bad format; null when the input runs out
	static Date readDate(Scanner input, String prompt) {
		System.out.println(prompt);
		while (input.hasNextLine()) {
			String line = input.nextLine().trim();
			try {
				return Date.valueOf(line);
			} catch (IllegalArgumentException e) {
				System.out.println("Please enter the date as YYYY-MM-DD:");
			}
		}
		return null;
	}

	// reads one line, or an empty string when the input runs out
	static String readLine(Scanner input) {
		try {
			return input.nextLine().trim();
		} catch (NoSuchElementException e) {
			return "";
		}
	}
	
	public static void runScenario(Scanner input) {
		
		// display main menu and ask for option:
		// What would you like to do? Select option below:
			//1)Get all students  2) Find a student 3) Add a new student 4) Update a student 5) Remove a student

		// use a switch case to account for their inputs of 1-5
		// run methods below based on options 1-5
		
		System.out.println("What would you like to do? Select option below:");
		System.out.println("1) Get all students \t2) Find a student \t3) Add a new student\t 4) Update a student\t5) Remove a student");
		String choice = readLine(input);
		
		switch(choice) {
			case "1":
				displayGetAllStudents(input);
				break;
			case "2":
				displayFindAStudent(input);
				break;
			case "3":
				displayAddAStudent(input);
				break;
			case "4":
				displayUpdateAStudent(input);
				break;
			case "5":
				displayDeleteAStudent(input);
				break;
			default:
				System.out.println("\"" + choice + "\" is not an option. Please choose 1-5.");
		}
	}
	
	// Larkin
	public static void displayGetAllStudents(Scanner input){
		
		// need to use StudentDAO - TK
		//List<Student> students = getAllStudents();
		
		StudentDAOImp studentDao = new StudentDAOImp();
		List<Student> students = studentDao.getAllStudents();
		System.out.println("All Students:\n");

		for (Student s : students) {
			System.out.println(s);
		}

		System.out.println("\n");
	}

	// Larkin
	public static void displayFindAStudent(Scanner input){
		
		OptionalInt studentId = readInt(input, "Enter ID to find student:");
		if (studentId.isEmpty()) {
			return;
		}
		// you have to have this line of code to use any methods from student DAO
		StudentDAOImp studentDao = new StudentDAOImp();
		Student displayStudent = studentDao.getStudentById(studentId.getAsInt());

		if (displayStudent == null) {
			System.out.println("No student found with ID " + studentId.getAsInt());
			return;
		}
		System.out.println("Information on student " + studentId.getAsInt() + ":\n");
		System.out.println(displayStudent);
	
	}

	// me
	public static void displayAddAStudent(Scanner input){
		
		// To add a student, first need to create a new Address object
		// could be split into methods further (displayNewAddress, displayChooseDepartment, etc.)
		Address newAddress = displayAddAnAddress(input);
		if (newAddress == null) {
			System.out.println("Error: the address could not be saved, so the student was not added");
			return;
		}
		
		// Also need to assign the new student to a department
		Department studentDept = displayChooseDepartment(input);
		if (studentDept == null) {
			System.out.println("Error: no department with that ID, so the student was not added");
			return;
		}
		
		// now can take rest of input for new student
		System.out.println("Enter student first name:");
		String firstName = input.nextLine().trim();
		System.out.println("Enter student last name:");
		String lastName = input.nextLine().trim();
		System.out.println("Enter student gender (M or F):");
		String gender = input.nextLine();
		Date dob = readDate(input, "Enter student date of birth (YYYY-MM-DD):");
		OptionalInt credits = readInt(input, "Enter number of student credits:");
		if (dob == null || credits.isEmpty()) {
			return;
		}
		
		Student newStudent = new Student(0, firstName, lastName, gender, dob, credits.getAsInt(), newAddress, studentDept);
		
		StudentDAOImp studentDao = new StudentDAOImp();
		boolean added = studentDao.addStudent(newStudent);
		if(added) {
			System.out.println("Student was added to DB w/ inserted ID: " + newStudent);
		}else {
			System.out.println("Error: student was not added");
		}
		
	}  

	// Abrham
	public static void displayUpdateAStudent(Scanner input){
		
		System.out.println("------updating students--------");
		// ask the id
		OptionalInt studentId = readInt(input, "Enter the Student Id");
		if (studentId.isEmpty()) {
			return;
		}
		int std_id = studentId.getAsInt();
		// TODO chek the id is between 1000
		// checkStudentId(std_id,input);
		// get the updated student info
		StudentDAOImp student = new StudentDAOImp();
		Student old_std = student.getStudentById(std_id);// use it to desplay
		// stop before asking for new values (this used to end in a NullPointerException)
		if (old_std == null) {
			System.out.println("No student found with ID " + std_id);
			return;
		}
		// TODO ask all the data they want to change
		System.out.println("Enter new student First name:");
		String firstName = input.nextLine();
		//can just add in setters and update old_student -TK
		//old_std.setFirstName(firstName);

		System.out.println("Enter new student Last name:");
		String lastName = input.nextLine();
		//old_std.setLastName(lastName);

		System.out.println("Enter new student Gender:");
		String gender = input.nextLine();
		//old_std.setGender(gender);

		// System.out.println("Enter new student Date of birth:");
		// Date dob =input. ;

		OptionalInt newCredits = readInt(input, "Enter new student credits:");
		if (newCredits.isEmpty()) {
			return;
		}
		int credits = newCredits.getAsInt();

		System.out.println("-----Enter new student Address:-----");

		// instead, should get whole Address obj and use setter methods to update, then use updateAddress()
		// get id for the address
//		int add_id = old_std.getAddress().getId();
		Address studentAddress = old_std.getAddress();

		// added in setters here -TK
		System.out.println("Enter student Street:");
		String street = input.nextLine();
		studentAddress.setStreet(street);
		System.out.println("Enter student City:");
		String city = input.nextLine();
		studentAddress.setCity(city);
		System.out.println("Enter student State:");
		String state = input.nextLine();
		studentAddress.setState(state);
		System.out.println("Enter student Zip:");
		String zip = input.nextLine();
		studentAddress.setZip(zip);
		// this won't work; use updateAddress from addressDAO - TK (making a new Address but not inserting it, 
		// so wrong id)
//		Address address = new Address(add_id, street, city, state, zip);
		// instead:
		AddressDAOImp addressDAO = new AddressDAOImp();
		boolean updatedAddress = addressDAO.updateAddress(studentAddress);
		if(!updatedAddress) {
			System.out.println("Error updating student address; please try again");
			return;
		}
		
		
		// System.out.println("Enter new student Department:");
		// Department dept = input.nextInt();

		// no need to make two student objects; can just use setters on old_student -TK
		Student new_std = new Student(std_id, firstName, lastName, gender, old_std.getDob(), credits, studentAddress,
				old_std.getDept());

		// TODO ask which one they want to update

		boolean isUpdated = student.updateStudent(new_std);

		if (isUpdated) {
			System.out.println("Sucess fully updated");
			// TODO display the old and new updates.
		} else {
			System.out.println("The info is not updated");
		}		
	} 

	// Abrham
	public static void displayDeleteAStudent(Scanner input){
		
		// get id from user
		System.out.println("------- Deleting Student---------");
		// reads the whole line: nextInt() left the newline, so the next menu choice read as empty
		OptionalInt studentId = readInt(input, "Enter the Student Id: ");
		if (studentId.isEmpty()) {
			return;
		}
		// TODO chek the id is between 1000

		// get the updated student info and call delete method.
		StudentDAOImp student = new StudentDAOImp();
		boolean delt_std = student.deleteStudent(studentId.getAsInt());

		if (delt_std) {
			System.out.println("Sucess fully deleted");

		} else {
			System.out.println("The info is not deleted");
		}	
				
	}
	
	// Abrham's helper method
	public static int checkStudentId(int std_id,Scanner input){
		int id =std_id;
		while(!(id >= 10000 && id <= 1000000) || id == 0) {
			System.out.println("wrong student id");
			id=input.nextInt();
		}
		return std_id;
	}
	
	// helper methods for displayAddAStudent - Tara
	public static Address displayAddAnAddress(Scanner input) {
		
		System.out.println("Enter student address:\n---------");
		System.out.println("Enter street name:\n");
		String street = input.nextLine().trim();
		System.out.println("Enter city name:\n");
		String city = input.nextLine().trim();
		System.out.println("Enter state (2-letter abbreviation):\n");
		String state = input.nextLine().trim();
		System.out.println("Enter zip code:\n");
		String zip = input.nextLine().trim();

		Address newAddress = new Address(0, street, city, state, zip);
		AddressDAOImp addressDao = new AddressDAOImp();
		// need to reassign this variable since addAddress returns inserted ID from DB
		newAddress = addressDao.addAddress(newAddress);
		return newAddress;
	}
	
	// Tara
	public static Department displayChooseDepartment(Scanner input) {
		
		System.out.println("Choose a department id to assign to new student:\n");
		DepartmentDAOImp deptDao = new DepartmentDAOImp();
		// could pretty-print this
		for(Department dept : deptDao.getAllDepartments()) {
			System.out.println(dept);
		}
		OptionalInt deptId = readInt(input, "(Enter department id:)\n");
		if (deptId.isEmpty()) {
			return null;
		}
		// null when there is no department with that id
		return deptDao.getDepartmentById(deptId.getAsInt());
	}

}
