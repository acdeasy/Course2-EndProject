<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="com.rohit.model.Participant" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Action Confirmation</title>
    <style>
        body { font-family: sans-serif; margin: 2em; }
        .container { border: 1px solid #ccc; padding: 1em; border-radius: 5px; max-width: 500px; }
        .message { background-color: #e6ffed; border: 1px solid #b7e1c8; padding: 10px; margin-bottom: 1em; }
        .error { background-color: #ffe6e6; border: 1px solid #e1b7b7; }
        .label { font-weight: bold; }
    </style>
</head>
<body>

    <div class="container">
        <h1>Action Complete</h1>
        
        <!-- Display the message set by the servlet -->
        <div class="message">${message}</div>

        <!-- Check if a participant object exists and display its details -->
        <% if (request.getAttribute("participant") != null) { 
               Participant p = (Participant) request.getAttribute("participant");
        %>
            <h3>Participant Details:</h3>
            <p><span class="label">ID:</span> <%= p.getPartId() %></p>
            <p><span class="label">Name:</span> <%= p.getPartName() %></p>
            <p><span class="label">Address:</span> <%= p.getPartAddress() %></p>
			<p><span class="label">Batch:</span> <%= p.getBatchName() != null ? p.getBatchName() : "Not Assigned" %></p>
        <% } %>

        <br>
        <a href="participants.html">Return to Participant Form</a><br>
        <a href="index.html">Return to Home Page</a>
    </div>

</body>
</html>