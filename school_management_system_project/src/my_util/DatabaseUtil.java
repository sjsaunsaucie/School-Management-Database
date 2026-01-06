package my_util;

import java.sql.Connection;
import java.sql.*;
import java.sql.DriverManager;

public class DatabaseUtil {
	// Initialize fields
	private static final String DBURL = "jdbc:mysql:///school_management_db";
	private static final String USERNAME = "root";
	private static final String PASSWORD = "root123";

	// Method to perform connection to database
	public static Connection getConnection() throws SQLException {
		return DriverManager.getConnection(DBURL, USERNAME, PASSWORD);
	}

	public <T> T executeQuery(String sqlQuery, ParamSetter paramSetter, ResultProcessor<T> resultSetProcessor) {

		try (
				// help with automatic close of the database connection
				Connection con = getConnection();
				PreparedStatement stm = con.prepareStatement(sqlQuery);) {
			// apply parameters on the PreparedStatement if provided
			if (paramSetter != null) {
				paramSetter.setParams(stm);
			}

			if (resultSetProcessor != null) {
				ResultSet results = stm.executeQuery(); // execute the SELECT query
				return resultSetProcessor.process(results);
			}
			// otherwise, its an INSERT, UPDATE, or DELETE operation
			else {
				int rows = stm.executeUpdate();
				// return boolean (true) if the number of rows affected is more than 0
				return (T) Boolean.valueOf(rows > 0);
			}
		}
		// Catch exception if error occurs
		catch (SQLException e) {
			System.out.println(e.getMessage());
			return (T) Boolean.valueOf(false);
		}
	}

	public interface ParamSetter {
		// method to set parameters on the PreparedStatement
		// this will be implemented in the Model Class
		void setParams(PreparedStatement stm) throws SQLException;
	}

	public interface ResultProcessor<T> {
		// method to process a ResultSet into the desired return type
		T process(ResultSet result) throws SQLException;
	}
}
