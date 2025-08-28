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
import java.util.ArrayList;
import java.util.List;

@WebServlet("/BatchServlet")
public class BatchServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
	private static final String JDBC_URL = "jdbc:mysql://localhost:3306/rohit_zumba?useSSL=false&serverTimezone=UTC";
	private static final String USER = "root";
	private static final String PASS = "rockinMYSmofo69!";

    // --- Helper ---
    // fetch participants for a given batch ID
    private List<Participant> getParticipantsByBatchId(Connection connection, int batchID) throws SQLException {
        List<Participant> participants = new ArrayList<>();
        // Same JOIN as in ParticipantServlet to get the batch name
        String sql = "SELECT p.*, b.batch_name FROM Participant p JOIN Batch b ON p.Batch_batch_id = b.batch_id WHERE p.Batch_batch_id = ?";
        
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, batchID);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    int partID = rs.getInt("part_id");
                    String partName = rs.getString("part_name");
                    String partAddress = rs.getString("part_address");
                    String batchName = rs.getString("batch_name");

                    Participant p = new Participant(partID, partName, partAddress, batchID, batchName);
                    participants.add(p);
                }
            }
        }
        return participants;
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String action = request.getParameter("action");
        String message = "";
        
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            try (Connection connection = DriverManager.getConnection(JDBC_URL, USER, PASS)) {

            	Integer batchID = Integer.parseInt(request.getParameter("batchID"));
                
                switch (action) {
                    case "add-part":
                        Integer partID = Integer.parseInt(request.getParameter("partID"));
                        
                        String sqlUpdate = "UPDATE Participant SET Batch_batch_id = ? WHERE part_id = ?";
                        try (PreparedStatement statement = connection.prepareStatement(sqlUpdate)) {
                            statement.setInt(1, batchID);
                            statement.setInt(2, partID);
                            int rowsAffected = statement.executeUpdate();

                            if(rowsAffected > 0) {
                                message = "Participant " + partID + " successfully added to batch " + batchID;
                            } else {
                                message = "Participant " + partID + " was not found or not updated.";
                            }
                        }
                        
                        request.setAttribute("message", message);
                        RequestDispatcher dispatcher = request.getRequestDispatcher("batch_details.jsp"); 
                        dispatcher.forward(request, response);
                        return; 

                    case "lookup":
                        List<Participant> participantList = getParticipantsByBatchId(connection, batchID);
                        String batchName = "Batch ID: " + batchID;

                        if (!participantList.isEmpty()) {
                            batchName = participantList.get(0).getBatchName();
                        }
                        
                        request.setAttribute("roster", participantList);
                        request.setAttribute("batchName", batchName);
                        
                        RequestDispatcher rosterDispatcher = request.getRequestDispatcher("batch_roster.jsp");
                        rosterDispatcher.forward(request, response);
                        return;

                    default:
                        throw new ServletException("Invalid action specified for BatchServlet: " + action);
                }
            }
        } catch (Exception e) {
            throw new ServletException("Database error in BatchServlet.", e);
        }
    }
}