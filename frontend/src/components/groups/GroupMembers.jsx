import React, { useEffect, useState } from "react";
import axios from "axios";
import "./GroupMembers.css";

const GroupMembers = ({ group, loggedUser, onClose, onGroupUpdate, openFullImage }) => {
  const [members, setMembers] = useState([]);
  const [loading, setLoading] = useState(true);
  const [groupInfo, setGroupInfo] = useState(group);
  const [isEditingDesc, setIsEditingDesc] = useState(false);
  const [isEditingPic, setIsEditingPic] = useState(false);
  const [newDescription, setNewDescription] = useState("");
  const [newGroupPicture, setNewGroupPicture] = useState(null);
  const [previewPicture, setPreviewPicture] = useState(null);
  const [updating, setUpdating] = useState(false);
  const [showAddMember, setShowAddMember] = useState(false);
  const [allUsers, setAllUsers] = useState([]);
  // Track image load errors to show initials
  const [groupImgError, setGroupImgError] = useState(false);
  const [memberImgErrors, setMemberImgErrors] = useState({});

  useEffect(() => {
    if (!group) return;
    const fetchData = async () => {
      setLoading(true);
      const token = sessionStorage.getItem("token");
      if (!token) {
        setLoading(false);
        return;
      }
      try {
        const membersRes = await axios.get(
          `http://localhost:8080/api/groups/${group.id}/members`,
          { headers: { Authorization: `Bearer ${token}` } }
        );
        setMembers(Array.isArray(membersRes.data) ? membersRes.data : []);
        const groupRes = await axios.get(
          `http://localhost:8080/api/groups/${group.id}`,
          { headers: { Authorization: `Bearer ${token}` } }
        );
        setGroupInfo(groupRes.data);
        setNewDescription(groupRes.data.description || "");
        setPreviewPicture(groupRes.data.groupPicture ? `http://localhost:8080${groupRes.data.groupPicture}` : null);
        setGroupImgError(false); // reset on group change
        const usersRes = await axios.get(
          `http://localhost:8080/users/all`,
          { headers: { Authorization: `Bearer ${token}` } }
        );
        setAllUsers(usersRes.data || []);
      } catch (err) {
        if (err.response?.status === 403 || err.response?.status === 401) {
          alert("Session expired. Please login again.");
          sessionStorage.clear();
          window.location.href = "/login";
        }
      } finally {
        setLoading(false);
      }
    };
    fetchData();
  }, [group]);

  const isAdmin = loggedUser?.id === groupInfo.createdBy?.id;
  const nonMembers = allUsers.filter(
    user => user.id !== loggedUser?.id && !members.some(m => m.id === user.id)
  );

  const addMember = async (userId) => {
    const token = sessionStorage.getItem("token");
    if (!token) return alert("Please login again");
    try {
      await axios.post(
        `http://localhost:8080/api/groups/${group.id}/members/${userId}`,
        {},
        { headers: { Authorization: `Bearer ${token}` } }
      );
      alert("Member added successfully!");
      setShowAddMember(false);
      const membersRes = await axios.get(
        `http://localhost:8080/api/groups/${group.id}/members`,
        { headers: { Authorization: `Bearer ${token}` } }
      );
      setMembers(Array.isArray(membersRes.data) ? membersRes.data : []);
    } catch (err) {
      alert("Failed to add member: " + (err.response?.data || err.message));
    }
  };

  const removeMember = async (userId) => {
    if (!window.confirm("Remove this member from group?")) return;
    const token = sessionStorage.getItem("token");
    if (!token) return alert("Please login again");
    try {
      await axios.delete(
        `http://localhost:8080/api/groups/${group.id}/members/${userId}`,
        { headers: { Authorization: `Bearer ${token}` } }
      );
      alert("Member removed successfully!");
      const membersRes = await axios.get(
        `http://localhost:8080/api/groups/${group.id}/members`,
        { headers: { Authorization: `Bearer ${token}` } }
      );
      setMembers(Array.isArray(membersRes.data) ? membersRes.data : []);
    } catch (err) {
      alert("Failed to remove member: " + (err.response?.data || err.message));
    }
  };

  const handlePictureSelect = (e) => {
    const file = e.target.files[0];
    if (!file) return;
    setNewGroupPicture(file);
    setPreviewPicture(URL.createObjectURL(file));
    setIsEditingPic(true);
    setGroupImgError(false); // new picture selected, reset error
  };

  const handleUpdatePicture = async () => {
    if (!isAdmin) return alert("Only group admin can update picture");
    if (!newGroupPicture) return;
    setUpdating(true);
    const token = sessionStorage.getItem("token");
    try {
      const formData = new FormData();
      formData.append("groupPicture", newGroupPicture);
      const res = await axios.put(
        `http://localhost:8080/api/groups/${group.id}/picture`,
        formData,
        { headers: { Authorization: `Bearer ${token}`, "Content-Type": "multipart/form-data" } }
      );
      setGroupInfo(res.data);
      setIsEditingPic(false);
      setNewGroupPicture(null);
      setGroupImgError(false);
      if (onGroupUpdate) onGroupUpdate(res.data);
      alert("Group picture updated successfully!");
    } catch (err) {
      alert("Failed to update group picture");
    } finally {
      setUpdating(false);
    }
  };

  const handleUpdateDescription = async () => {
    if (!isAdmin) return alert("Only group admin can update description");
    setUpdating(true);
    const token = sessionStorage.getItem("token");
    try {
      const formData = new FormData();
      formData.append("description", newDescription);
      const res = await axios.put(
        `http://localhost:8080/api/groups/${group.id}`,
        formData,
        { headers: { Authorization: `Bearer ${token}`, "Content-Type": "multipart/form-data" } }
      );
      setGroupInfo(res.data);
      setIsEditingDesc(false);
      if (onGroupUpdate) onGroupUpdate(res.data);
      alert("Group description updated successfully!");
    } catch (err) {
      alert("Failed to update description");
    } finally {
      setUpdating(false);
    }
  };

  const cancelPictureEdit = () => {
    setIsEditingPic(false);
    setNewGroupPicture(null);
    setPreviewPicture(groupInfo.groupPicture ? `http://localhost:8080${groupInfo.groupPicture}` : null);
    setGroupImgError(false);
  };

  const formatDate = (dateString) => {
    if (!dateString) return "Unknown";
    const date = new Date(dateString);
    return date.toLocaleDateString('en-US', { year: 'numeric', month: 'long', day: 'numeric' });
  };

  const handleMemberImageError = (memberId) => {
    setMemberImgErrors(prev => ({ ...prev, [memberId]: true }));
  };

  if (!group) return null;

  return (
    <div className="group-members-sidebar">
      <div className="group-info-header">
        <button className="close-btn" onClick={onClose}>&times;</button>
        <h3>Group Info</h3>
        {isAdmin && (
          <button className="add-member-btn" onClick={() => setShowAddMember(!showAddMember)}>
            + Add Member
          </button>
        )}
      </div>

      {showAddMember && (
        <div className="add-member-modal">
          <div className="add-member-modal-content">
            <h4>Add Members</h4>
            <div className="add-member-list">
              {nonMembers.length === 0 ? (
                <p>No users to add</p>
              ) : (
             nonMembers.map(user => (
  <div
    key={user.id}
    className="add-member-item"
    onClick={() => addMember(user.id)}
  >

    {/* ✅ PROFILE PIC OR INITIAL */}
    {!memberImgErrors[user.id] && user.profilePicture ? (
      <img
        src={`http://localhost:8080${user.profilePicture}`}
        alt={user.username}
        className="add-member-pic"
        onError={() => handleMemberImageError(user.id)}
      />
    ) : (
      <div className="add-member-initial">
        {user.username?.charAt(0).toUpperCase()}
      </div>
    )}

    <span className="add-member-name">{user.username}</span>

  </div>
))
              )}
            </div>
            <button className="close-modal-btn" onClick={() => setShowAddMember(false)}>Close</button>
          </div>
        </div>
      )}

      <div className="group-info-picture">
        <div className="picture-container">
          {!groupImgError && previewPicture ? (
            <img
              src={previewPicture}
              alt={groupInfo.name}
              className="group-picture"
              onClick={() => openFullImage && openFullImage(groupInfo.groupPicture)}
              onError={() => setGroupImgError(true)}
            />
          ) : (
            <div className="group-picture-initials">
              {groupInfo.name?.charAt(0).toUpperCase()}
            </div>
          )}
          {isAdmin && (
            <div className="picture-overlay">
              <label htmlFor="group-picture-input" className="change-picture-btn">Change Picture</label>
              <input id="group-picture-input" type="file" accept="image/*" onChange={handlePictureSelect} style={{ display: 'none' }} />
            </div>
          )}
        </div>
        {isEditingPic && (
          <div className="picture-edit-controls">
            <button className="save-pic-btn" onClick={handleUpdatePicture} disabled={updating}>
              {updating ? "Saving..." : "Save Picture"}
            </button>
            <button className="cancel-pic-btn" onClick={cancelPictureEdit} disabled={updating}>Cancel</button>
          </div>
        )}
      </div>

      <div className="group-info-name">
        <h2>{groupInfo.name}</h2>
      </div>

      <div className="group-info-section">
        <div className="section-header">
          <span className="section-title">Description</span>
          {isAdmin && !isEditingDesc && (
            <button className="edit-btn" onClick={() => setIsEditingDesc(true)}>Edit</button>
          )}
        </div>
        {isEditingDesc ? (
          <div className="edit-description">
            <textarea
              value={newDescription}
              onChange={(e) => setNewDescription(e.target.value)}
              placeholder="Enter group description..."
              rows="3"
              className="description-input"
              disabled={updating}
            />
            <div className="edit-actions">
              <button className="save-btn" onClick={handleUpdateDescription} disabled={updating}>
                {updating ? "Saving..." : "Save"}
              </button>
              <button className="cancel-btn" onClick={() => {
                setIsEditingDesc(false);
                setNewDescription(groupInfo.description || "");
              }} disabled={updating}>
                Cancel
              </button>
            </div>
          </div>
        ) : (
          <div className="section-content description-text">
            {groupInfo.description || "No description yet"}
          </div>
        )}
      </div>

      <div className="group-info-section">
        <div className="section-title">Created</div>
        <div className="section-content">
          {formatDate(groupInfo.createdAt)}
          {groupInfo.createdBy && (
            <div className="created-by">by {groupInfo.createdBy.username}</div>
          )}
        </div>
      </div>

      <div className="group-info-section">
        <div className="section-title">Members • {members.length}</div>
        <div className="members-list">
          {loading ? (
            <div className="loading-members">Loading members...</div>
          ) : (
            members.map((member) => (
              <div key={member.id} className="member-item">
                {!memberImgErrors[member.id] && member.profilePicture ? (
                  <img
                    src={`http://localhost:8080${member.profilePicture}`}
                    alt={member.username}
                    className="member-pic"
                    loading="lazy"
                    onClick={() => openFullImage && openFullImage(member.profilePicture)}
                    onError={() => handleMemberImageError(member.id)}
                  />
                ) : (
                  <div className="member-pic-initials">
                    {member.username?.charAt(0).toUpperCase()}
                  </div>
                )}
                <div className="member-info">
                  <div className="member-name-row">
                    <span className="member-name">{member.username}</span>
                    {member.id === groupInfo.createdBy?.id && (
                      <span className="member-badge">Admin</span>
                    )}
                    {isAdmin && member.id !== groupInfo.createdBy?.id && (
                      <button className="remove-member-btn" onClick={() => removeMember(member.id)}>
                        Remove
                      </button>
                    )}
                  </div>
                  <span className="member-bio">{member.bio || "Hey there! I'm using Chat App"}</span>
                </div>
              </div>
            ))
          )}
        </div>
      </div>
    </div>
  );
};

export default GroupMembers;