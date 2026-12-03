package com.cognixia.jump.jdbc.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.cognixia.jump.jdbc.connection.ConnectionManagerProperties;

public class DepartmentDAOImp implements DepartmentDAO{

	private final Connection conn;

	public DepartmentDAOImp() {
		this(ConnectionManagerProperties.getConnection());
	}

	// lets tests (or callers) supply their own connection
	public DepartmentDAOImp(Connection conn) {
		this.conn = conn;
	}
	
	@Override
	public List<Department> getAllDepartments() {
		
		List<Department> deptList = new ArrayList<>();
		
		// find all Departments
		try(Statement stmt = conn.createStatement();
				ResultSet rs = stmt.executeQuery("select * from department")) {
			
			while(rs.next()) {
				deptList.add(toDepartment(rs));
			}
			
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return deptList;
	}

	@Override
	public Department getDepartmentById(int id) {
		
		try(PreparedStatement pstmt = conn.prepareStatement("select * from department where dept_id = ?")) {
			
			pstmt.setInt(1, id);
			return findOne(pstmt);
			
		}catch(SQLException e) {
			e.printStackTrace();
		}
		return null;
	}

	@Override
	public Department getDepartmentByName(String name) {
		
		try(PreparedStatement pstmt = conn.prepareStatement("select * from department where dept_name = ?")) {
			
			pstmt.setString(1, name);
			return findOne(pstmt);
			
		}catch(SQLException e) {
			e.printStackTrace();
		}
		return null;
	}

	@Override
	public boolean addDepartment(Department dept) {
		
		try(PreparedStatement pstmt = conn.prepareStatement("insert into department values(?,?,?)")) {
			pstmt.setInt(1, dept.getId());
			pstmt.setString(2, dept.getName());
			pstmt.setString(3, dept.getPhone());
			
			return pstmt.executeUpdate() > 0;
			
		} catch (SQLException e) {
			e.printStackTrace();
		}
		
		return false;
	}

	@Override
	public boolean deleteDepartment(int id) {
		
		try(PreparedStatement pstmt = conn.prepareStatement("delete from department where dept_id = ?")){
			
			pstmt.setInt(1, id);
			// should return num rows deleted
			return pstmt.executeUpdate() > 0;
		}catch(SQLException e) {
			e.printStackTrace();
		}
		return false;
	}

	@Override
	public boolean updateDepartment(Department dept) {
		
		try(PreparedStatement pstmt = conn.prepareStatement("update department set dept_name = ?, dept_phone = ? where dept_id = ?")){
			
			pstmt.setString(1, dept.getName());
			pstmt.setString(2, dept.getPhone());
			pstmt.setInt(3, dept.getId());
			
			return pstmt.executeUpdate() > 0;
			
		}catch(SQLException e) {
			e.printStackTrace();
		}
		return false;
	}

	@Override
	public boolean updateDepartmentName(int id, String name) {
		try (PreparedStatement pstmt = conn
				.prepareStatement("update department set dept_name = ? where dept_id = ?")) {

			pstmt.setString(1, name);
			pstmt.setInt(2, id);

			return pstmt.executeUpdate() > 0;

		} catch (SQLException e) {
			e.printStackTrace();
		}
		return false;
	}

	// runs a query expected to match at most one row; the ResultSet is always closed
	private Department findOne(PreparedStatement pstmt) throws SQLException {
		try (ResultSet rs = pstmt.executeQuery()) {
			return rs.next() ? toDepartment(rs) : null;
		}
	}

	private Department toDepartment(ResultSet rs) throws SQLException {
		return new Department(rs.getInt(1), rs.getString(2), rs.getString(3));
	}
}
