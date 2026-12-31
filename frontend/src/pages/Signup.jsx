import React, { useState } from "react";
import axios from "axios";
import { useNavigate, Link } from "react-router-dom";
import { FaEye, FaEyeSlash } from "react-icons/fa";
import "../styles/Auth.css";

function Signup() {
  const navigate = useNavigate();

  const [user, setUser] = useState({
    firstName: "",
    lastName: "",
    username: "",
    email: "",
    password: "",
    phone: "",
    gender: ""
  });

  const [loading, setLoading] = useState(false);
  const [showPassword, setShowPassword] = useState(false);

  const handleChange = (e) => {
    const { name, value } = e.target;
    setUser(prev => ({ ...prev, [name]: value }));
  };

  // ✅ VALIDATION WITH ALERT
  const validateForm = () => {
    const firstName = user.firstName.trim();
    const username = user.username.trim();
    const email = user.email.trim();
    const password = user.password;
    const phone = user.phone.trim();

    if (!firstName) {
      alert("First name is required");
      return false;
    }

    if (!username) {
      alert("Username is required");
      return false;
    }

    if (!/^[a-zA-Z0-9_]{3,}$/.test(username)) {
      alert("Username must be at least 3 characters (letters/numbers/_)");
      return false;
    }

    if (!email) {
      alert("Email is required");
      return false;
    }

    if (!/^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9-]+\.[a-zA-Z]{2,6}$/.test(email)) {
      alert("Enter valid email (e.g: user@gmail.com)");
      return false;
    }

    if (!password) {
      alert("Password is required");
      return false;
    }

    if (!/^(?=.*[A-Za-z])(?=.*\d)[A-Za-z\d@#$%^&*!]{6,}$/.test(password)) {
      alert("Password must be at least 6 characters with 1 letter & 1 number");
      return false;
    }

    if (!phone) {
      alert("Phone number is required");
      return false;
    }

    if (!/^\d{10}$/.test(phone)) {
      alert("Enter valid 10-digit phone number");
      return false;
    }

    if (!user.gender) {
      alert("Please select gender");
      return false;
    }

    return true;
  };

  const handleSubmit = async (e) => {
    e.preventDefault();

    if (!validateForm()) return;

    setLoading(true);

    try {
      await axios.post("http://localhost:8080/auth/signup", user);
      alert("✅ User registered successfully!");
      navigate("/login");
    } catch (error) {
      const msg = error.response?.data?.message?.toLowerCase();

      if (msg?.includes("username")) {
       alert("❌ This username is already taken");
     } 
     else if (msg?.includes("email")) {
        alert("❌ This email is already registered");
      } 
      else {
        alert("Signup failed. Try again.");
      }
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="form-container">
      <h2>Create Account</h2>

      <form onSubmit={handleSubmit}>

        <input
          type="text"
          name="firstName"
          placeholder="First Name *"
          value={user.firstName}
          onChange={handleChange}
        />

        <input
          type="text"
          name="lastName"
          placeholder="Last Name (optional)"
          value={user.lastName}
          onChange={handleChange}
        />

        <input
          type="text"
          name="username"
          placeholder="Username *"
          value={user.username}
          onChange={handleChange}
        />

        <input
          type="text"
          name="email"
          placeholder="Email *"
          value={user.email}
          onChange={handleChange}
        />

        <div className="password-wrapper">
          <input
            type={showPassword ? "text" : "password"}
            name="password"
            placeholder="Password *"
            value={user.password}
            onChange={handleChange}
          />

          <span
            className="eye-icon"
            onClick={() => setShowPassword(prev => !prev)}
          >
            {showPassword ? <FaEyeSlash /> : <FaEye />}
          </span>
        </div>

        <input
          type="text"
          name="phone"
          placeholder="Phone (10 digits) *"
          value={user.phone}
          onChange={handleChange}
        />

        <select name="gender" value={user.gender} onChange={handleChange}>
          <option value="">Select Gender *</option>
          <option value="MALE">Male</option>
          <option value="FEMALE">Female</option>
        </select>

        <button type="submit" disabled={loading}>
          {loading ? "Registering..." : "Register"}
        </button>

        <p>
          Already have an account? <Link to="/login">Login here</Link>
        </p>

      </form>
    </div>
  );
}

export default Signup;