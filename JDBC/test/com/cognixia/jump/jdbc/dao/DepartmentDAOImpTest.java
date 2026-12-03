package com.cognixia.jump.jdbc.dao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class DepartmentDAOImpTest {

	private Connection conn;
	private DepartmentDAOImp dao;

	@BeforeEach
	void setUp() throws SQLException {
		conn = DriverManager.getConnection("jdbc:h2:mem:department;MODE=MySQL;DB_CLOSE_DELAY=-1");
		try (Statement st = conn.createStatement()) {
			st.execute("drop table if exists department");
			st.execute("create table department (dept_id int primary key, dept_name varchar(50), "
					+ "dept_phone varchar(20))");
		}
		dao = new DepartmentDAOImp(conn);
	}

	@AfterEach
	void tearDown() throws SQLException {
		conn.close();
	}

	@Test
	void addedDepartmentCanBeReadBackById() {
		assertTrue(dao.addDepartment(new Department(1, "Math", "555-0100")));

		Department found = dao.getDepartmentById(1);

		assertNotNull(found);
		assertEquals("Math", found.getName());
		assertEquals("555-0100", found.getPhone());
	}

	@Test
	void getDepartmentByNameFindsTheRow() {
		dao.addDepartment(new Department(2, "Biology", "555-0200"));

		Department found = dao.getDepartmentByName("Biology");

		assertNotNull(found);
		assertEquals(2, found.getId());
	}

	@Test
	void unknownIdOrNameReturnsNull() {
		assertNull(dao.getDepartmentById(999));
		assertNull(dao.getDepartmentByName("Nope"));
	}

	@Test
	void getAllDepartmentsReturnsEveryRow() {
		dao.addDepartment(new Department(1, "Math", "555-0100"));
		dao.addDepartment(new Department(2, "Biology", "555-0200"));

		List<Department> all = dao.getAllDepartments();

		assertEquals(2, all.size());
	}

	@Test
	void duplicateIdIsRejected() {
		assertTrue(dao.addDepartment(new Department(1, "Math", "555-0100")));
		assertFalse(dao.addDepartment(new Department(1, "Physics", "555-0300")));
	}

	@Test
	void updateDepartmentChangesNameAndPhone() {
		dao.addDepartment(new Department(1, "Math", "555-0100"));

		assertTrue(dao.updateDepartment(new Department(1, "Mathematics", "555-0199")));

		Department found = dao.getDepartmentById(1);
		assertEquals("Mathematics", found.getName());
		assertEquals("555-0199", found.getPhone());
	}

	@Test
	void updateDepartmentNameChangesOnlyTheName() {
		dao.addDepartment(new Department(1, "Math", "555-0100"));

		assertTrue(dao.updateDepartmentName(1, "Applied Math"));

		Department found = dao.getDepartmentById(1);
		assertEquals("Applied Math", found.getName());
		assertEquals("555-0100", found.getPhone());
	}

	@Test
	void updatesAndDeleteOfMissingDepartmentReturnFalse() {
		assertFalse(dao.updateDepartment(new Department(42, "x", "y")));
		assertFalse(dao.updateDepartmentName(42, "x"));
		assertFalse(dao.deleteDepartment(42));
	}

	@Test
	void deleteRemovesTheRow() {
		dao.addDepartment(new Department(1, "Math", "555-0100"));

		assertTrue(dao.deleteDepartment(1));
		assertNull(dao.getDepartmentById(1));
	}
}
