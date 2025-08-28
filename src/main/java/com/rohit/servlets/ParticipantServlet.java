package com.rohit.servlets;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.rohit.model.Participant;

import java.io.IOException;
import java.sql.*;

@WebServlet("/ParticipantServlet")
public class ParticipantServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
	private static final String JDBC_URL = "jdbc:mysql://localhost:3306/rohit_zumba?useSSL=false&serverTimezone=UTC";
	private static final String USER = "root";
	private static final String PASS = "rockinMYSmofo69!";

    // --- Helper ---
    // To avoid duplicating the SELECT query logic
    private Participant getParticipantById(Connection connection, int id) throws SQLException {
        String sql = "SELECT p.*, b.batch_name FROM Participant p LEFT JOIN Batch b ON p.Batch_batch_id = b.batch_id WHERE p.part_id = ?";
        
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    int partId = rs.getInt("part_id");
                    String partName = rs.getString("part_name");
                    String partAddress = rs.getString("part_address");
                    Integer batchId = (Integer) rs.getObject("Batch_batch_id"); // getObject handles NULL
                    String batchName = rs.getString("batch_name");
                    return new Participant(partId, partName, partAddress, batchId, batchName);
                }
            }
        }
        return null; // Return null if not found
    }

	
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
    	java.util.logging.Logger.getLogger("com.mysql.jdbc").setLevel(java.util.logging.Level.FINE);
    	
    	String action = request.getParameter("action");
        Integer partID = request.getParameter("partID") != null && !request.getParameter("partID").isEmpty() ? Integer.parseInt(request.getParameter("partID")) : null; // Allow null for part_id
        String partName = request.getParameter("partName");
        String partAddress = request.getParameter("partAddress");
        Integer partBatch = request.getParameter("partBatch") != null && !request.getParameter("partBatch").isEmpty() ? Integer.parseInt(request.getParameter("partBatch")) : null; // Allow null for Batch_batch_id

        String sql;
        String message = "";
        Participant participant = null;

        try {
            Class.forName("com.mysql.cj.jdbc.Driver"); // manually load the driver (after receiving constant no driver found errors

            try (Connection connection = DriverManager.getConnection(JDBC_URL, USER, PASS)) {
                
                switch (action) {
                    case "create":
                    	
                    	// requires Name. Address and Batch are optional. ID is auto-incremented by the table.
                        if (partBatch != null) {
                            sql = "INSERT INTO Participant (part_name, part_address, Batch_batch_id) VALUES (?, ?, ?)";
                            // nested try-with-resources for the PreparedStatement
                            try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                                statement.setString(1, partName);
                                statement.setString(2, partAddress);
                                statement.setInt(3, partBatch);
                                statement.executeUpdate();
                                
                                // Now get the auto-generated ID
                                try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                                    if (generatedKeys.next()) {
                                        int newId = generatedKeys.getInt(1);
                                        participant = getParticipantById(connection, newId); // Fetch the new record
                                    }
                                }
                            }
                            
                        } else {
                            sql = "INSERT INTO Participant (part_name, part_address) VALUES (?, ?)";
                            try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                                statement.setString(1, partName);
                                statement.setString(2, partAddress);
                                statement.executeUpdate();

                                try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                                    if (generatedKeys.next()) {
                                        int newId = generatedKeys.getInt(1);
                                        participant = getParticipantById(connection, newId); // Fetch the new record
                                    }
                                }
                            }
                        }
                        
                        message = "Participant created successfully!";
                        break; // create

                    case "lookup":
                        // Check if we're looking up by ID or by name
                        if (partID != null) {
                            // Lookup by ID (existing functionality)
                            participant = getParticipantById(connection, partID);
                            if (participant != null) {
                                message = "Participant lookup successful.";
                            } else {
                                message = "Participant with ID " + partID + " not found.";
                            }
                        } else {
                            message = "Please provide a participant ID to search.";
                        }
                        break; // lookup

                    case "update":

                        	// User must have entered a part_id
                            if (partID == null) { 
                                throw new ServletException("Cannot update participant without an ID.");
                            }

                            // Fetch the existing details of the participant
                            Participant existingParticipant = getParticipantById(connection, partID);

                            if (existingParticipant == null) {
                                throw new ServletException("Cannot update participant: No participant found with ID " + partID);
                            }

                            // if there's a name update, partName will not be empty/null
                            String finalName = (partName != null && !partName.trim().isEmpty()) 
                                    ? partName 
                                    : existingParticipant.getPartName();

                            // if there's an address update, partAddress will not be empty/null
			                String finalAddress = (partAddress != null && !partAddress.trim().isEmpty()) 
                                    ? partAddress 
                                    : existingParticipant.getPartAddress();

			             // if there's a batch update, partBatch will not be null
			                Integer finalBatchId = (partBatch != null) 
			                           ? partBatch
			                           : existingParticipant.getBatchId();

		                	sql = "UPDATE Participant SET part_name = ?, part_address = ? , Batch_batch_id = ? WHERE part_id = ?";
		                    try (PreparedStatement statement = connection.prepareStatement(sql)) {
		                        statement.setString(1, finalName);
		                        statement.setString(2, finalAddress);
		                        
		                        if (finalBatchId != null) {
		                            statement.setInt(3, finalBatchId);
		                        } else {
		                            statement.setNull(3, java.sql.Types.INTEGER);
		                        }
		                        
		                        statement.setInt(4, partID);
		                        statement.executeUpdate();
		                    }
                       
                       participant = getParticipantById(connection, partID); // Fetch the updated record
                       message = "Participant updated successfully!";
                       break; // update

                    case "delete":
                        // For delete, we get the details *before* deleting to show what was removed.
                        participant = getParticipantById(connection, partID); 
                        sql = "DELETE FROM Participant WHERE part_id = ?";
                        try (PreparedStatement statement = connection.prepareStatement(sql)) {
                            statement.setInt(1, partID);
                            statement.executeUpdate();
                        }
                        message = "Participant deleted successfully!";
                        break; // delete

                } // end switch
            } // Connection is automatically closed here
        } catch (ClassNotFoundException e) {
            throw new ServletException("Fatal Error: MySQL JDBC Driver not found.", e);
        } catch (SQLException e) {
            e.printStackTrace();
            // Handle DB error by forwarding to an error page or the same page with an error message
            request.setAttribute("message", "Database Error: " + e.getMessage());
            RequestDispatcher dispatcher = request.getRequestDispatcher("participant_details.jsp");
            dispatcher.forward(request, response);
            return; // Stop execution
        }

        // --- NEW FORWARDING LOGIC ---
        // Instead of redirecting, we set attributes and forward.
        request.setAttribute("message", message);
        request.setAttribute("participant", participant);
        
        RequestDispatcher dispatcher = request.getRequestDispatcher("participant_details.jsp");
        dispatcher.forward(request, response);
    }
}
