<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.util.List, com.rohit.model.Participant" %>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Batch Roster</title>
<style>
    body { font-family: sans-serif; margin: 2em; }
    .container { border: 1px solid #ccc; padding: 1em; border-radius: 5px; max-width: 600px; }
    table { width: 100%; border-collapse: collapse; }
    th, td { border: 1px solid #ddd; padding: 8px; text-align: left; }
    th { background-color: #f2f2f2; }
</style>
</head>
<body>

    <div class="container">
        <h1>Roster for: ${batchName}</h1>
        
        <% 
            // Get the list of participants for this one batch
            List<Participant> roster = (List<Participant>) request.getAttribute("roster");
            if (roster == null || roster.isEmpty()) {
        %>
            <p>This batch has no participants assigned to it.</p>
        <% 
            } else { 
        %>
            <table>
                <thead>
                    <tr>
                        <th>ID</th>
                        <th>Name</th>
                        <th>Address</th>
                    </tr>
                </thead>
                <tbody>
                    <% for (Participant p : roster) { %>
                        <tr>
                            <td><%= p.getPartId() %></td>
                            <td><%= p.getPartName() %></td>
                            <td><%= p.getPartAddress() %></td>
                        </tr>
                    <% } %>
                </tbody>
            </table>
        <% } %>
        <br>
        <a href="batches.html">Return to Batch Management</a><br>
        <a href="index.html">Return to Home Page</a>
    </div>

</body>
</html>