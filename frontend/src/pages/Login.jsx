import React, { useState } from "react";
import axios from "axios";
import { useNavigate, Link } from "react-router-dom";
import "../styles/Auth.css";

/**
 * Login Component – Authenticates existing users.
 */
function Login() {
  const navigate = useNavigate();

  const [user, setUser] = useState({
    email: "",
    password: "",
  });
  const [loading, setLoading] = useState(false);

  const handleChange = (e) => {
    setUser({ ...user, [e.target.name]: e.target.value });
  };

  const handleSubmit = async (e) => {
    e.preventDefault();

    if (!user.email || !user.password) {
      alert("Email and Password are required");
      return;
    }

    setLoading(true);

    try {
      const response = await axios.post("http://localhost:8080/auth/login", user);
      const data = response.data;

      if (data.accessToken) {
        sessionStorage.setItem("token", data.accessToken);
        sessionStorage.setItem("refreshToken", data.refreshToken || "");

        const userData = {
          id: data.id,
          username: data.username,
          email: data.email,
          bio: data.bio || "",
          phone: data.phone || "",
          profilePicture: data.profilePicture || null,
        };
        sessionStorage.setItem("user", JSON.stringify(userData));

        alert("Login successful!");
        navigate("/dashboard");
      } else {
        alert("Login failed: No token received");
      }
    } catch (error) {
      if (error.response) {
        alert(error.response.data?.message || "Wrong Email or Password!");
      } else if (error.code === "ERR_NETWORK") {
        alert("Cannot connect to server. Please make sure backend is running on port 8080");
      } else {
        alert("Login failed. Please try again.");
      }
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="form-container">
      <h2>Welcome Back</h2>
      <form onSubmit={handleSubmit}>
        <label>Email Address</label>
        <input
          type="email"
          name="email"
          placeholder="your@email.com"
          value={user.email}
          onChange={handleChange}
          required
        />

        <label>Password</label>
        <input
          type="password"
          name="password"
          placeholder="••••••••"
          value={user.password}
          onChange={handleChange}
          required
        />

        <button type="submit" disabled={loading}>
          {loading ? "Logging in..." : "Login"}
        </button>

        <p>
          Don't have an account? <Link to="/signup">Sign up here</Link>
        </p>
      </form>
    </div>
  );
}

export default Login;