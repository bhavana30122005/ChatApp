import React, { useEffect, useState, useRef } from "react";
import { useNavigate } from "react-router-dom";
import axios from "axios";
import "../styles/Profile.css";

function Profile() {
  const navigate = useNavigate();
  const fileInputRef = useRef(null);
  const [user, setUser] = useState(null);
  const [username, setUsername] = useState("");
  const [bio, setBio] = useState("");
  const [phone, setPhone] = useState("");
  const [profilePic, setProfilePic] = useState(null);
  const [previewPic, setPreviewPic] = useState(null);
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [imgError, setImgError] = useState(false);

  // Load logged-in user data
  useEffect(() => {
    const token = sessionStorage.getItem("token");
    if (!token) {
      navigate("/login");
      return;
    }
    axios
      .get("http://localhost:8080/users/me", {
        headers: { Authorization: `Bearer ${token}` },
      })
      .then((res) => {
        const loggedUser = res.data;
        setUser(loggedUser);
        setUsername(loggedUser.username || "");
        setBio(loggedUser.bio || "");
        setPhone(loggedUser.phone || "");
        setPreviewPic(
          loggedUser.profilePicture
            ? `http://localhost:8080${loggedUser.profilePicture}`
            : null
        );
        setImgError(false);
        setLoading(false);
      })
      .catch(() => {
        navigate("/login");
      });
  }, [navigate]);

  // Trigger file input when button is clicked
  const handleChangePictureClick = () => {
    fileInputRef.current?.click();
  };

  // Handle file selection
  const handlePicChange = (e) => {
    const file = e.target.files[0];
    if (!file) return;
    setProfilePic(file);
    setPreviewPic(URL.createObjectURL(file));
    setImgError(false);
  };

  // Save profile changes
  const handleSave = async () => {
    const token = sessionStorage.getItem("token");
    if (!token) return navigate("/login");
    setSaving(true);
    try {
      const formData = new FormData();
      formData.append("username", username);
      formData.append("bio", bio);
      formData.append("phone", phone);
      if (profilePic) formData.append("profilePic", profilePic);
      const res = await axios.put(
        "http://localhost:8080/users/update-profile",
        formData,
        { headers: { Authorization: `Bearer ${token}`, "Content-Type": "multipart/form-data" } }
      );
      const updatedUser = res.data;
      setUser(updatedUser);
      alert("Profile updated successfully!");
      navigate("/dashboard");
    } catch (err) {
      alert("Failed to update profile.");
    } finally {
      setSaving(false);
    }
  };

  if (loading) return <p className="loading-profile">Loading profile...</p>;
  if (!user) return <p className="loading-profile">User not found.</p>;

  const showImage = previewPic && !imgError;
  const firstLetter = user.username?.charAt(0).toUpperCase() || "?";

  return (
    <div className="profile-page">
      <div className="profile-container">
      <h2>My Profile</h2>
        <div className="profile-pic-section">
          <div className="profile-pic-wrapper">
            {showImage ? (
              <img
                src={previewPic}
                alt="Profile"
                className="profile-pic-large"
                onClick={() => window.open(previewPic, "_blank")}
                onError={() => setImgError(true)}
              />
            ) : (
              <div className="profile-pic-initials-large">{firstLetter}</div>
            )}
            <button
              type="button"
              className="change-pic-btn"
              onClick={handleChangePictureClick}
            >
              Change Picture
            </button>
          </div>
          <input
            ref={fileInputRef}
            type="file"
            accept="image/*"
            onChange={handlePicChange}
            style={{ display: "none" }}
          />
        </div>
        <div className="profile-info">
          <div className="form-group">
            <label>Username</label>
            <input
              type="text"
              value={username}
              onChange={(e) => setUsername(e.target.value)}
            />
          </div>
          <div className="form-group">
            <label>Email</label>
            <input
              type="email"
              value={user.email}
              disabled
              className="disabled-input"
            />
            <span className="field-note">Email cannot be changed</span>
          </div>
          <div className="form-group">
            <label>Bio</label>
            <textarea value={bio} onChange={(e) => setBio(e.target.value)} />
          </div>
          <div className="form-group">
            <label>Phone</label>
            <input
              type="text"
              value={phone}
              onChange={(e) => setPhone(e.target.value)}
            />
          </div>
          <div className="profile-buttons">
            <button className="save-btn" onClick={handleSave} disabled={saving}>
              {saving ? "Saving..." : "Save Changes"}
            </button>
            <button className="cancel-btn" onClick={() => navigate("/dashboard")}>
              Cancel
            </button>
          </div>
        </div>
      </div>
    </div>
  );
}

export default Profile;