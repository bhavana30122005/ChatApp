import React, { useState, useEffect } from "react";
import axios from "axios";
import "./CreateGroup.css";

export default function CreateGroup({ createGroup, closeModal }) {
  const [groupName, setGroupName] = useState("");
  const [allUsers, setAllUsers] = useState([]);
  const [selectedUsers, setSelectedUsers] = useState([]);
  const [loading, setLoading] = useState(true);

  // Load all users - FIXED: Use sessionStorage
  useEffect(() => {
    const token = sessionStorage.getItem("token"); // ✅ Changed from localStorage
    if (!token) {
      console.error("No token found");
      setLoading(false);
      return;
    }
    
    axios
      .get("http://localhost:8080/users/all", {
        headers: { Authorization: `Bearer ${token}` },
      })
      .then((res) => {
        if (Array.isArray(res.data)) {
          setAllUsers(res.data);
        } else {
          setAllUsers([]);
        }
        setLoading(false);
      })
      .catch((err) => {
        console.error("Failed to load users:", err);
        if (err.response?.status === 403 || err.response?.status === 401) {
          alert("Session expired. Please login again.");
          sessionStorage.clear();
          window.location.href = "/login";
        }
        setAllUsers([]);
        setLoading(false);
      });
  }, []);

  // Toggle user selection
  const toggleUserSelection = (userId) => {
    setSelectedUsers((prev) =>
      prev.includes(userId)
        ? prev.filter((id) => id !== userId)
        : [...prev, userId]
    );
  };

  // Handle create
  const handleCreate = () => {
    if (!groupName.trim()) {
      alert("Group name required");
      return;
    }
    if (selectedUsers.length === 0) {
      alert("Select at least one member");
      return;
    }

    // Get current user from sessionStorage - FIXED: Use sessionStorage
    const currentUserStr = sessionStorage.getItem("user"); // ✅ Changed from currentUser
    let currentUserId = null;
    
    if (currentUserStr) {
      try {
        const currentUser = JSON.parse(currentUserStr);
        currentUserId = currentUser.id;
      } catch (e) {
        console.error("Error parsing currentUser:", e);
      }
    }
    
    // Add current user to member list if not already there
    const memberIds = [...selectedUsers];
    if (currentUserId && !memberIds.includes(currentUserId)) {
      memberIds.push(currentUserId);
    }

    createGroup(groupName.trim(), memberIds);

    // Reset
    setGroupName("");
    setSelectedUsers([]);
    closeModal();
  };

  // Get current user from sessionStorage to exclude from list - FIXED: Use sessionStorage
  const getCurrentUserId = () => {
    const currentUserStr = sessionStorage.getItem("user"); // ✅ Changed from currentUser
    if (currentUserStr) {
      try {
        const currentUser = JSON.parse(currentUserStr);
        return currentUser.id;
      } catch (e) {
        return null;
      }
    }
    return null;
  };

  const currentUserId = getCurrentUserId();

  // Filter users to exclude current user
  const filteredUsers = allUsers.filter(
    (user) => user && user.id !== currentUserId
  );

  if (loading) {
    return (
      <div className="modal-overlay">
        <div className="modal">
          <h3>Loading users...</h3>
        </div>
      </div>
    );
  }

  return (
    <div className="modal-overlay">
      <div className="modal">
        <span className="close-btn" onClick={closeModal}>
          &times;
        </span>
        <h3>Create New Group</h3>

        <input
          type="text"
          placeholder="Group Name"
          value={groupName}
          onChange={(e) => setGroupName(e.target.value)}
        />

        <div className="users-list">
          <p>Select members:</p>
          {filteredUsers.length === 0 ? (
            <p>No other users found</p>
          ) : (
            filteredUsers.map((user) => (
              <label key={user.id} className="user-checkbox">
                <input
                  type="checkbox"
                  checked={selectedUsers.includes(user.id)}
                  onChange={() => toggleUserSelection(user.id)}
                />
                <span>{user.username || user.email || "Unknown User"}</span>
              </label>
            ))
          )}
        </div>

        <div className="modal-buttons">
          <button onClick={handleCreate} className="btn-create">
            Create
          </button>
          <button onClick={closeModal} className="btn-cancel">
            Cancel
          </button>
        </div>
      </div>
    </div>
  );
}