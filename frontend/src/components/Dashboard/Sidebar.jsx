import React, { memo, useState, useMemo } from "react";
import "./Sidebar.css";

function Sidebar({
  users = [],
  loggedUser,
  groups = [],
  openChat,
  width,
  setIsResizing,
  openFullImage,
  userLastMessages = {},
  groupLastMessages = {},
  unreadCounts = {},
  groupUnreadCounts = {},
}) {

  const [activeTab, setActiveTab] = useState("all");

  const uniqueGroups = useMemo(() => {
    return Array.from(
  new Map(
    (Array.isArray(groups) ? groups : [])
      .filter(g => g?.id)
      .map((g) => [g.id, g])
  ).values()
);
  }, [groups]);

  // ✅ Get profile picture URL - FIXED
  const getProfilePicUrl = (picture, type = "user") => {
    if (picture && picture.startsWith('/uploads/')) {
      return `http://localhost:8080${picture}`;
    }
    if (picture && picture.includes('http')) {
      return picture;
    }
    return null; // Return null if no picture, will show initials
  };

  // Show ALL users
  const allUsers = useMemo(() => {
    return users.filter(user => user.id !== loggedUser?.id).sort((a, b) => {
      const timeA = userLastMessages[a.id]?.timestamp || "";
      const timeB = userLastMessages[b.id]?.timestamp || "";
      return new Date(timeB) - new Date(timeA);
    });
  }, [users, loggedUser, userLastMessages]);

  // Groups sorted by last message time
  const groupsSorted = useMemo(() => {
    return [...uniqueGroups].sort((a, b) => {
      const timeA = groupLastMessages[a.id]?.timestamp || "";
      const timeB = groupLastMessages[b.id]?.timestamp || "";
      return new Date(timeB) - new Date(timeA);
    });
  }, [uniqueGroups, groupLastMessages]);

  // All chats combined
  const allChats = useMemo(() => {
    const individualChats = allUsers.map(user => ({
      type: "user",
      id: user.id,
      name: user.username,
      picture: user.profilePicture,
      pictureUrl: getProfilePicUrl(user.profilePicture, "user"),
      initials: user.username?.charAt(0).toUpperCase() || "?",
      lastMessage: userLastMessages[user.id],
      timestamp: userLastMessages[user.id]?.timestamp || "",
      unread: (unreadCounts[user.id] || 0) > 0,
      unreadCount: unreadCounts[user.id] || 0
    }));

    const groupChats = groupsSorted.map(group => {
      const lastMsg = groupLastMessages[group.id];
      return {
        type: "group",
        id: group.id,
        name: group.name,
        picture: group.groupPicture,
        pictureUrl: getProfilePicUrl(group.groupPicture, "group"),
        initials: group.name?.charAt(0).toUpperCase() || "G",
        lastMessage: lastMsg,
        timestamp: lastMsg?.timestamp || "",
        sender: lastMsg?.sender?.username,
        unread: (groupUnreadCounts[group.id] || 0) > 0,
        unreadCount: groupUnreadCounts[group.id] || 0
      };
    });

    const all = [...individualChats, ...groupChats];
    return all.sort((a, b) => {
      const timeA = a.timestamp || "";
      const timeB = b.timestamp || "";
      return new Date(timeB) - new Date(timeA);
    });
  }, [allUsers, groupsSorted, userLastMessages, groupLastMessages, unreadCounts, groupUnreadCounts]);

  const formatTime = (timestamp) => {
    if (!timestamp) return "";
    const date = new Date(timestamp);
    const now = new Date();
    const diff = now - date;
    if (diff < 24 * 60 * 60 * 1000) {
      return date.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
    } else {
      return date.toLocaleDateString([], { month: 'short', day: 'numeric' });
    }
  };

  const getLastMessagePreview = (chat) => {
    if (!chat.lastMessage) return "No messages yet";
    let content = chat.lastMessage.content || "";
    if (chat.type === "group" && chat.sender) {
      content = `${chat.sender}: ${content}`;
    }
    return content.length > 35 ? content.substring(0, 35) + "..." : content;
  };

  const getUnreadCountDisplay = (chat) => {
    if (chat.unreadCount > 0) {
      return chat.unreadCount > 99 ? "99+" : chat.unreadCount;
    }
    return 0;
  };

  return (
    <div className="sidebar" style={{ width: `${width}px` }}>
      <div className="sidebar-header">
        <h3>Chats</h3>
      </div>

      <div className="sidebar-tabs">
        <button className={`tab-btn ${activeTab === "all" ? "active" : ""}`} onClick={() => setActiveTab("all")}>All</button>
        <button className={`tab-btn ${activeTab === "groups" ? "active" : ""}`} onClick={() => setActiveTab("groups")}>Groups</button>
      </div>

      {activeTab === "all" && (
        <div className="chat-list">
          {allChats.length === 0 ? (
            <div className="no-chats"><p>No chats yet</p><p>Start a conversation!</p></div>
          ) : (
            allChats.map((chat) => (
              <div key={`${chat.type}-${chat.id}`} className="chat-item" onClick={() => openChat(chat.type === "group" ? { id: chat.id, name: chat.name, groupPicture: chat.picture, isGroup: true } : { id: chat.id, username: chat.name, profilePicture: chat.picture, isGroup: false })}>
                {chat.pictureUrl ? (
                  <img 
                    src={chat.pictureUrl} 
                    alt={chat.name} 
                    className="chat-pic" 
                    loading="lazy" 
                    onClick={(e) => { e.stopPropagation(); openFullImage(chat.picture); }} 
                    onError={(e) => { 
                      e.target.onerror = null;
                      e.target.src = chat.type === "group" ? "/default-group.png" : "/default-avatar.png";
                    }} 
                  />
                ) : (
                  <div className="chat-pic-initials" style={{ backgroundColor: `hsl(${chat.id * 50 % 360}, 65%, 55%)` }}>
                    {chat.initials}
                  </div>
                )}
                <div className="chat-info">
                  <div className="chat-name-row">
                    <span className="chat-name">{chat.name}</span>
                    <span className="chat-time">{formatTime(chat.timestamp)}</span>
                  </div>
                  <div className="chat-last-message-row">
                    <span className={`chat-last-message ${chat.unread ? 'unread' : ''}`}>{getLastMessagePreview(chat)}</span>
                    {getUnreadCountDisplay(chat) > 0 && <span className="unread-badge">{getUnreadCountDisplay(chat)}</span>}
                  </div>
                </div>
              </div>
            ))
          )}
        </div>
      )}

      {activeTab === "groups" && (
        <div className="chat-list">
          {groupsSorted.length === 0 ? (
            <div className="no-chats"><p>No groups yet</p><p>Create a group!</p></div>
          ) : (
            groupsSorted.map((group) => {
              const lastMsg = groupLastMessages[group.id];
              return (
                <div key={group.id} className="chat-item" onClick={() => openChat({ ...group, isGroup: true })}>
                  {group.groupPicture ? (
                    <img 
                      src={`http://localhost:8080${group.groupPicture}`}
                      alt={group.name} 
                      className="chat-pic" 
                      loading="lazy" 
                      onClick={(e) => { e.stopPropagation(); openFullImage(group.groupPicture); }} 
                      onError={(e) => { 
                        e.target.onerror = null;
                        e.target.src = "/default-group.png";
                      }} 
                    />
                  ) : (
                    <div className="chat-pic-initials group-initials" style={{ backgroundColor: `hsl(${group.id * 50 % 360}, 65%, 55%)` }}>
                      {group.name?.charAt(0).toUpperCase()}
                    </div>
                  )}
                  <div className="chat-info">
                    <div className="chat-name-row">
                      <span className="chat-name">{group.name}</span>
                      <span className="chat-time">{formatTime(lastMsg?.timestamp)}</span>
                    </div>
                    <div className="chat-last-message-row">
                      <span className="chat-last-message">{lastMsg ? `${lastMsg.sender?.username}: ${lastMsg.content}` : "No messages yet"}</span>
                      {(groupUnreadCounts[group.id] || 0) > 0 && <span className="unread-badge">{groupUnreadCounts[group.id] > 99 ? "99+" : groupUnreadCounts[group.id]}</span>}
                    </div>
                  </div>
                </div>
              );
            })
          )}
        </div>
      )}

      <div className="resizer" onMouseDown={() => setIsResizing(true)} />
    </div>
  );
}

export default memo(Sidebar);