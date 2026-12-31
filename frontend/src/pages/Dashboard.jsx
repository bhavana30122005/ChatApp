import React, { useEffect, useState, useCallback, useRef } from "react";
import { useNavigate } from "react-router-dom";
import axios from "axios";
import SockJS from "sockjs-client";
import { Client } from "@stomp/stompjs";
import Sidebar from "../components/Dashboard/Sidebar";
import ChatSection from "../components/Dashboard/ChatSection";
import GroupMembers from "../components/groups/GroupMembers";
import CreateGroup from "../components/groups/CreateGroup";
import "../styles/Dashboard.css";

function Dashboard() {
  const navigate = useNavigate();
  const stompClientRef = useRef(null);
  const heartbeatRef = useRef(null);
  const processedMsgIdsRef = useRef(new Set()); // avoid duplicate message processing

  // State
  const [loggedUser, setLoggedUser] = useState(null);
  const [users, setUsers] = useState([]);
  const [groups, setGroups] = useState([]);
  const [selectedUser, setSelectedUser] = useState(null);
  const [selectedGroup, setSelectedGroup] = useState(null);
  const [messages, setMessages] = useState([]);
  const [message, setMessage] = useState("");
  const [sidebarWidth, setSidebarWidth] = useState(250);
  const [isResizing, setIsResizing] = useState(false);
  const [dropdownOpen, setDropdownOpen] = useState(false);
  const [showFullImage, setShowFullImage] = useState(false);
  const [showCreateGroup, setShowCreateGroup] = useState(false);
  const [showGroupInfo, setShowGroupInfo] = useState(false);
  const [fullImageUrl, setFullImageUrl] = useState("");
  const [userLastMsgs, setUserLastMsgs] = useState({});
  const [groupLastMsgs, setGroupLastMsgs] = useState({});
  const [unreadCounts, setUnreadCounts] = useState({});
  const [groupUnreadCounts, setGroupUnreadCounts] = useState({});

  // Refs for latest values in callbacks
  const selectedUserRef = useRef(selectedUser);
  const selectedGroupRef = useRef(selectedGroup);
  useEffect(() => { selectedUserRef.current = selectedUser; }, [selectedUser]);
  useEffect(() => { selectedGroupRef.current = selectedGroup; }, [selectedGroup]);

  // Helper: format last seen
  const formatLastSeen = (lastActive) => {
    if (!lastActive) return "Last seen recently";
    const diffMins = Math.floor((new Date() - new Date(lastActive)) / 60000);
    if (diffMins < 1) return "Last seen just now";
    if (diffMins < 60) return `Last seen ${diffMins} minutes ago`;
    if (diffMins < 1440) return `Last seen ${Math.floor(diffMins / 60)} hours ago`;
    return `Last seen ${Math.floor(diffMins / 1440)} days ago`;
  };

  // Update user status on backend
  const updateUserStatus = useCallback(async (isOnline) => {
    if (!loggedUser) return;
    const token = sessionStorage.getItem("token");
    if (!token) return;
    try {
      await axios.put(
        `http://localhost:8080/users/status/${loggedUser.id}?active=${isOnline}`,
        {},
        { headers: { Authorization: `Bearer ${token}` } }
      );
    } catch (err) {}
  }, [loggedUser]);

  // Heartbeat to keep connection alive
  const sendHeartbeat = useCallback(() => {
    if (stompClientRef.current?.connected && loggedUser) {
      stompClientRef.current.publish({
        destination: "/app/heartbeat",
        body: JSON.stringify({ userId: loggedUser.id })
      });
    }
  }, [loggedUser]);

  // Load current user data
  useEffect(() => {
    const token = sessionStorage.getItem("token");
    if (!token) return navigate("/login");
    axios.get("http://localhost:8080/users/me", {
      headers: { Authorization: `Bearer ${token}` }
    }).then(res => {
      setLoggedUser(res.data);
      sessionStorage.setItem("user", JSON.stringify(res.data));
    }).catch(() => {
      sessionStorage.clear();
      navigate("/login");
    });
  }, [navigate]);

  // Send offline status on tab close
  useEffect(() => {
    const handleBeforeUnload = () => {
      if (loggedUser) {
        navigator.sendBeacon(
          `http://localhost:8080/users/status/${loggedUser.id}?active=false`,
          JSON.stringify({})
        );
      }
    };
    window.addEventListener('beforeunload', handleBeforeUnload);
    return () => window.removeEventListener('beforeunload', handleBeforeUnload);
  }, [loggedUser]);

  // Load all users, last messages, unread counts
  const loadUsers = useCallback(async () => {
    const token = sessionStorage.getItem("token");
    if (!loggedUser || !token) return;
    try {
      const { data } = await axios.get("http://localhost:8080/users/all", {
        headers: { Authorization: `Bearer ${token}` }
      });
      setUsers(data);
      for (const user of data) {
        if (user.id === loggedUser.id) continue;
        try {
          const { data: last } = await axios.get(
            `http://localhost:8080/api/messages/last?userId1=${loggedUser.id}&userId2=${user.id}`,
            { headers: { Authorization: `Bearer ${token}` } }
          );
          if (last) setUserLastMsgs(prev => ({ ...prev, [user.id]: last }));
        } catch (err) {}
        try {
          const { data: unread } = await axios.get(
            `http://localhost:8080/api/messages/unread/${user.id}`,
            { headers: { Authorization: `Bearer ${token}` } }
          );
          if (unread > 0) setUnreadCounts(prev => ({ ...prev, [user.id]: unread }));
        } catch (err) {}
      }
    } catch (err) {}
  }, [loggedUser]);

  // Load groups and their last messages/unread counts
  const loadGroups = useCallback(async () => {
    if (!loggedUser) return;
    const token = sessionStorage.getItem("token");
    if (!token) return;
    try {
      const { data } = await axios.get(`http://localhost:8080/api/groups/user/${loggedUser.id}`, {
        headers: { Authorization: `Bearer ${token}` }
      });
      setGroups(data);
      for (const group of data) {
        try {
          const { data: last } = await axios.get(
            `http://localhost:8080/api/messages/group/${group.id}/last`,
            { headers: { Authorization: `Bearer ${token}` } }
          );
          if (last) setGroupLastMsgs(prev => ({ ...prev, [group.id]: last }));
        } catch (err) {}
        try {
          const { data: unread } = await axios.get(
            `http://localhost:8080/api/messages/group/${group.id}/unread/${loggedUser.id}`,
            { headers: { Authorization: `Bearer ${token}` } }
          );
          if (unread > 0) setGroupUnreadCounts(prev => ({ ...prev, [group.id]: unread }));
        } catch (err) {}
      }
    } catch (err) {}
  }, [loggedUser]);

  useEffect(() => { if (loggedUser) { loadUsers(); loadGroups(); } }, [loggedUser, loadUsers, loadGroups]);

  // Keep selected user in sync with latest data
  useEffect(() => {
    if (selectedUser && users.length > 0) {
      const latestUser = users.find(u => u.id === selectedUser.id);
      if (latestUser && (
        latestUser.statusActive !== selectedUser.statusActive ||
        latestUser.lastActive !== selectedUser.lastActive
      )) {
        setSelectedUser(latestUser);
      }
    }
  }, [users, selectedUser]);

  // Mark all messages from a user as seen
  const markMessagesAsSeen = useCallback(async (userId) => {
    const token = sessionStorage.getItem("token");
    if (!token) return;
    try {
      await axios.put(
        `http://localhost:8080/api/messages/seen/all/${userId}/${loggedUser.id}`,
        {},
        { headers: { Authorization: `Bearer ${token}` } }
      );
      setUnreadCounts(prev => ({ ...prev, [userId]: 0 }));
    } catch (err) {}
  }, [loggedUser]);

  const markGroupMessagesAsSeen = useCallback(async (groupId) => {
    const token = sessionStorage.getItem("token");
    if (!token) return;
    try {
      await axios.put(
        `http://localhost:8080/api/messages/group/${groupId}/seen/${loggedUser.id}`,
        {},
        { headers: { Authorization: `Bearer ${token}` } }
      );
      setGroupUnreadCounts(prev => ({ ...prev, [groupId]: 0 }));
    } catch (err) {}
  }, [loggedUser]);

  // Open a chat (private or group)
  const openChat = async (chat) => {
    const token = sessionStorage.getItem("token");
    if (!token) return;
    setDropdownOpen(false);
    setShowGroupInfo(false);
    if (chat.isGroup) {
      setSelectedGroup(chat);
      setSelectedUser(null);
      try {
        const { data } = await axios.get(`http://localhost:8080/api/messages/group/${chat.id}`, {
          headers: { Authorization: `Bearer ${token}` }
        });
        setMessages(data);
        await markGroupMessagesAsSeen(chat.id);
      } catch (err) {}
    } else {
      setSelectedUser(chat);
      setSelectedGroup(null);
      try {
        const { data } = await axios.get(
          `http://localhost:8080/api/messages/get?senderId=${loggedUser.id}&receiverId=${chat.id}`,
          { headers: { Authorization: `Bearer ${token}` } }
        );
        setMessages(data);
        await markMessagesAsSeen(chat.id);
      } catch (err) {}
    }
  };

  // Auto-mark seen when chat open
  useEffect(() => {
    if (selectedUser && messages.length) {
      const unread = messages.filter(m => m.sender?.id === selectedUser.id && m.status !== 'SEEN');
      if (unread.length) markMessagesAsSeen(selectedUser.id);
    }
  }, [selectedUser, messages, markMessagesAsSeen]);

  // UI toggles
  const toggleGroupInfo = () => setShowGroupInfo(!showGroupInfo);
  const handleGroupUpdate = (g) => {
    setGroups(prev => prev.map(gr => gr.id === g.id ? g : gr));
    setSelectedGroup(g);
  };
  const openFullImage = (url) => {
    if (url) {
      setFullImageUrl(`http://localhost:8080${url}`);
      setShowFullImage(true);
    }
  };

  // WebSocket connection
  useEffect(() => {
    if (!loggedUser) return;
    updateUserStatus(true);
    const client = new Client({
      webSocketFactory: () => new SockJS("http://localhost:8080/chat"),
      reconnectDelay: 5000,
      onConnect: () => {
        heartbeatRef.current = setInterval(sendHeartbeat, 30000);
        // Status updates
        client.subscribe("/topic/status", (msg) => {
          const update = JSON.parse(msg.body);
          setUsers(prev => prev.map(user =>
            user.id === update.userId
              ? { ...user, statusActive: update.online, lastActive: update.lastActive }
              : user
          ));
          if (selectedUserRef.current?.id === update.userId) {
            setSelectedUser(prev => ({ ...prev, statusActive: update.online, lastActive: update.lastActive }));
          }
        });
        // Private messages
        const messageTopic = `/topic/messages/update/${loggedUser.id}`;
        client.subscribe(messageTopic, (msg) => {
          const u = JSON.parse(msg.body);
          const messageId = u.message?.id;
          if (processedMsgIdsRef.current.has(messageId)) return;
          processedMsgIdsRef.current.add(messageId);
          const otherId = u.senderId === loggedUser.id ? u.receiverId : u.senderId;
          setUserLastMsgs(prev => ({ ...prev, [otherId]: u.lastMessage }));
          if (u.senderId !== loggedUser.id) {
            setUnreadCounts(prev => ({ ...prev, [otherId]: (prev[otherId] || 0) + 1 }));
          }
          if (selectedUserRef.current && (u.senderId === selectedUserRef.current.id || u.receiverId === selectedUserRef.current.id)) {
            setMessages(prev => prev.some(m => m.id === u.message.id) ? prev : [...prev, u.message]);
            if (u.senderId !== loggedUser.id && u.senderId === selectedUserRef.current.id) {
              setTimeout(() => markMessagesAsSeen(selectedUserRef.current.id), 100);
            }
          }
        });
        // Message status (seen)
        client.subscribe(`/topic/status/${loggedUser.id}`, (msg) => {
          const s = JSON.parse(msg.body);
          if (s.status === 'SEEN') {
            setMessages(prev => prev.map(m =>
              m.sender?.id === s.senderId ? { ...m, status: 'SEEN' } : m
            ));
            setUnreadCounts(prev => ({ ...prev, [s.senderId]: 0 }));
          }
        });
        // Group messages
       groups.forEach((group) => {

  client.subscribe(
    `/user/${loggedUser.id}/topic/group/${group.id}`,
    (msg) => {

      const r = JSON.parse(msg.body);

      setGroupLastMsgs(prev => ({
        ...prev,
        [r.group.id]: r
      }));

      if (r.sender?.id !== loggedUser.id) {
        setGroupUnreadCounts(prev => ({
          ...prev,
          [r.group.id]: (prev[r.group.id] || 0) + 1
        }));
      }

      if (
        selectedGroupRef.current &&
        r.group?.id === selectedGroupRef.current.id
      ) {

        setMessages(prev =>
          prev.some(m => m.id === r.id)
            ? prev
            : [...prev, r]
        );

        if (r.sender?.id !== loggedUser.id) {
          setTimeout(() => {
            markGroupMessagesAsSeen(
              selectedGroupRef.current.id
            );
          }, 100);
        }
      }
    }
  );
});
        client.subscribe(`/user/${loggedUser.id}/topic/group/unread`, (msg) => {
          const u = JSON.parse(msg.body);
          setGroupUnreadCounts(prev => ({ ...prev, [u.groupId]: u.unreadCount }));
        });
        client.subscribe("/topic/profile-updates", (msg) => {
          const u = JSON.parse(msg.body);
          if (u.id === loggedUser.id) setLoggedUser(u);
          else setUsers(prev => prev.map(p => p.id === u.id ? u : p));
        });
        client.subscribe("/topic/new-user", (msg) => setUsers(prev => [...prev, JSON.parse(msg.body)]));
        client.subscribe(`/topic/groups/${loggedUser.id}`, (msg) => setGroups(prev => [...prev, JSON.parse(msg.body)]));
      },
      onDisconnect: () => {
        if (heartbeatRef.current) clearInterval(heartbeatRef.current);
        updateUserStatus(false);
      }
    });
    client.activate();
    stompClientRef.current = client;
    return () => {
      if (heartbeatRef.current) clearInterval(heartbeatRef.current);
      if (stompClientRef.current?.connected) updateUserStatus(false);
      client.deactivate();
    };
  }, [loggedUser, groups,updateUserStatus, sendHeartbeat, markMessagesAsSeen, markGroupMessagesAsSeen]);

  // Send message
  const sendMessage = () => {
    if (!message.trim() || !stompClientRef.current) return;
    const payload = { senderId: loggedUser.id, content: message.trim() };
    if (selectedGroup) {
      stompClientRef.current.publish({
        destination: "/app/sendGroupMessage",
        body: JSON.stringify({ ...payload, groupId: selectedGroup.id })
      });
      setGroupUnreadCounts(prev => ({ ...prev, [selectedGroup.id]: 0 }));
    } else if (selectedUser) {
      stompClientRef.current.publish({
        destination: "/app/sendMessage",
        body: JSON.stringify({ ...payload, receiverId: selectedUser.id })
      });
      setUnreadCounts(prev => ({ ...prev, [selectedUser.id]: 0 }));
    }
    setMessage("");
  };

  // Sidebar resize
  useEffect(() => {
    const move = (e) => {
      if (isResizing) setSidebarWidth(Math.min(400, Math.max(180, e.clientX)));
    };
    window.addEventListener("mousemove", move);
    window.addEventListener("mouseup", () => setIsResizing(false));
    return () => {
      window.removeEventListener("mousemove", move);
      window.removeEventListener("mouseup", () => setIsResizing(false));
    };
  }, [isResizing]);

  // Logout
  const logout = async () => {
    await updateUserStatus(false);
    sessionStorage.clear();
    navigate("/login");
  };

  // Create group
  const createGroup = async (name, memberIds) => {
    const token = sessionStorage.getItem("token");
    if (!token) return;
    try {
      await axios.post("http://localhost:8080/api/groups/create",
        { name, createdBy: loggedUser.id, memberIds },
        { headers: { Authorization: `Bearer ${token}` } }
      );
      setShowCreateGroup(false);
      loadGroups();
    } catch (err) {
      alert("Failed to create group");
    }
  };

  // Sort users by last message time
  const sortedUsers = [...users].filter(u => u.id !== loggedUser?.id).sort((a, b) =>
    new Date(userLastMsgs[b.id]?.timestamp || "") - new Date(userLastMsgs[a.id]?.timestamp || "")
  );

  if (!loggedUser) return <div className="loading">Loading dashboard...</div>;
  
  return (
    <div className="dashboard">
      <header className="header">
        <div className="header-left">
          {loggedUser.profilePicture ? (
            <img
              src={`http://localhost:8080${loggedUser.profilePicture}`}
              alt="Profile"
              className="profile-pic"
              onClick={() => openFullImage(loggedUser.profilePicture)}
              onError={e => e.target.src = "/default-avatar.png"}
            />
          ) : (
            <div className="profile-pic-initials">{loggedUser.username?.charAt(0).toUpperCase()}</div>
          )}
          <div>
            <div className="username">{loggedUser.username}</div>
            <div className="bio">{loggedUser.bio || "Hey there!"}</div>
          </div>
        </div>
        <div className="header-right">
          <button onClick={() => setDropdownOpen(!dropdownOpen)}>⋮</button>
          {dropdownOpen && (
            <div className="dropdown-menu">
              <div onClick={() => navigate("/profile")}>Profile</div>
              <div onClick={() => setShowCreateGroup(true)}>Create Group</div>
              <div onClick={logout}>Logout</div>
            </div>
          )}
        </div>
      </header>

      {showFullImage && (
        <div className="image-modal" onClick={() => setShowFullImage(false)}>
          <span className="close-btn">&times;</span>
          <img src={fullImageUrl} alt="Full size" className="full-image" />
        </div>
      )}

      {showCreateGroup && (
        <CreateGroup
          createGroup={createGroup}
          closeModal={() => setShowCreateGroup(false)}
          users={users.filter(u => u.id !== loggedUser.id)}
        />
      )}

      <div className="main">
        <Sidebar
          users={sortedUsers}
          loggedUser={loggedUser}
          groups={groups}
          openChat={openChat}
          width={sidebarWidth}
          setIsResizing={setIsResizing}
          openFullImage={openFullImage}
          userLastMessages={userLastMsgs}
          groupLastMessages={groupLastMsgs}
          unreadCounts={unreadCounts}
          groupUnreadCounts={groupUnreadCounts}
          formatLastSeen={formatLastSeen}
        />

        <div className="chat-area">
          {(selectedUser || selectedGroup) ? (
            <ChatSection
              selectedUser={selectedUser}
              selectedGroup={selectedGroup}
              messages={messages}
              message={message}
              setMessage={setMessage}
              sendMessage={sendMessage}
              loggedUser={loggedUser}
              toggleGroupInfo={toggleGroupInfo}
              formatLastSeen={formatLastSeen}
            />
          ) : (
            <div className="no-chat-selected">
              <h2>Welcome to Chat App!</h2>
              <p>Select a user or group to start chatting</p>
            </div>
          )}
        </div>

        {selectedGroup && showGroupInfo && (
          <GroupMembers
            group={selectedGroup}
            loggedUser={loggedUser}
            onClose={() => setShowGroupInfo(false)}
            onGroupUpdate={handleGroupUpdate}
            openFullImage={openFullImage}
          />
        )}
      </div>
    </div>
  );
}

export default Dashboard;