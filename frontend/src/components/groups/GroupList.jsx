import React, { useEffect, useState } from "react";
import axios from "axios";

const GroupList = ({ loggedUser, selectGroup }) => {
  const [groups, setGroups] = useState([]);

  useEffect(() => {
    const fetchGroups = async () => {
      if (!loggedUser) return;
      const token = localStorage.getItem("token");
      const res = await axios.get(`/api/groups/user/${loggedUser.id}`, {
        headers: { Authorization: `Bearer ${token}` },
      });
      setGroups(res.data);
    };

    fetchGroups();
  }, [loggedUser]); // ✅ dependency added

  return (
    <div style={{ border: "1px solid gray", padding: "10px", marginTop: "10px" }}>
      <h4>Your Groups</h4>
      {groups.length === 0 && <p>No groups yet.</p>}
      {groups.map((g) => (
        <div
          key={g.groupId || g.id}
          style={{ cursor: "pointer", borderBottom: "1px solid lightgray", padding: "5px 0" }}
          onClick={() => selectGroup(g)}
        >
          {g.name || `Group ${g.groupId || g.id}`}
        </div>
      ))}
    </div>
  );
};

export default GroupList;
