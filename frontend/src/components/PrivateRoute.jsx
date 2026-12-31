import React from "react";
import { Navigate } from "react-router-dom";

function PrivateRoute({ children }) {
  // Check for token in sessionStorage
  const token = sessionStorage.getItem("token");
  const user = sessionStorage.getItem("user");
  
  console.log("PrivateRoute check - Token:", token ? "Present" : "Missing");
  console.log("PrivateRoute check - User:", user ? "Present" : "Missing");
  
  // If no token or no user, redirect to login
  if (!token || !user) {
    console.log("No auth data, redirecting to login");
    return <Navigate to="/login" replace />;
  }
  
  // Verify user data is valid JSON
  try {
    JSON.parse(user);
    console.log("Valid user data found, allowing access");
    return children;
  } catch (err) {
    console.error("Invalid user data in sessionStorage");
    sessionStorage.clear();
    return <Navigate to="/login" replace />;
  }
}

export default PrivateRoute;