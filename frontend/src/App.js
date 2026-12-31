import React, { useEffect } from "react";
import { BrowserRouter, Routes, Route } from "react-router-dom";
import Signup from "./pages/Signup";
import Login from "./pages/Login";
import Dashboard from "./pages/Dashboard";
import Profile from "./pages/Profile";
import PrivateRoute from "./components/PrivateRoute";

function App() {
  // ✅ Tab/Window detection - simplified for sessionStorage
  useEffect(() => {
    // Generate a unique tab ID on mount
    const tabId = Math.random().toString(36).substr(2, 9);
    sessionStorage.setItem("tabId", tabId);
    

    
    // Optional: Listen for storage events to detect other tabs
    const handleStorageChange = (e) => {
      if (e.key === 'globalLogout') {
        // Another tab logged out
        console.log("Logout detected from another tab");
        if (window.confirm("You have been logged out from another tab. Do you want to reload?")) {
          window.location.reload();
        }
      }
    };

    window.addEventListener('storage', handleStorageChange);
    return () => window.removeEventListener('storage', handleStorageChange);
  }, []);

  return (
    <BrowserRouter>
      <Routes>
        <Route path="/" element={<Signup />} />
        <Route path="/signup" element={<Signup />} />
        <Route path="/login" element={<Login />} />
        <Route
          path="/dashboard"
          element={
            <PrivateRoute>
              <Dashboard />
            </PrivateRoute>
          }
        />
        <Route
          path="/profile"
          element={
            <PrivateRoute>
              <Profile />
            </PrivateRoute>
          }
        />
      </Routes>
    </BrowserRouter>
  );
}

export default App;