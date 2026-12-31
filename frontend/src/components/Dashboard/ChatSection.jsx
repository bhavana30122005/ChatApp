import React from "react";
import ChatMessages from "./ChatMessages";
import ChatInput from "./ChatInput";
import "./ChatSection.css";

function ChatSection({
  selectedUser,
  selectedGroup,
  messages,
  loggedUser,
  message,
  setMessage,
  sendMessage,
  toggleGroupInfo,
  formatLastSeen, // ✅ Add this prop
}) {
  const isGroup = !!selectedGroup;

  return (
    <div className="chat-section">
      {/* Chat Header with Status */}
      <div className="chat-header" onClick={isGroup ? toggleGroupInfo : undefined}>
        <div className="chat-header-left">
          {/* Profile Picture */}
          {isGroup ? (
            selectedGroup.groupPicture ? (
              <img 
                src={`http://localhost:8080${selectedGroup.groupPicture}`} 
                alt={selectedGroup.name} 
                className="chat-header-pic" 
                onError={e => e.target.src = "/default-group.png"} 
              />
            ) : (
              <div className="chat-header-pic-initials">
                {selectedGroup.name?.charAt(0).toUpperCase()}
              </div>
            )
          ) : (
            selectedUser?.profilePicture ? (
              <img 
                src={`http://localhost:8080${selectedUser.profilePicture}`} 
                alt={selectedUser.username} 
                className="chat-header-pic" 
                onError={e => e.target.src = "/default-avatar.png"} 
              />
            ) : (
              <div className="chat-header-pic-initials">
                {selectedUser?.username?.charAt(0).toUpperCase()}
              </div>
            )
          )}
          
          {/* ✅ Name and Status */}
          <div className="chat-header-info">
            <h3>{isGroup ? selectedGroup.name : selectedUser?.username}</h3>
            {isGroup ? (
              <span className="chat-header-subtitle">Click here for group info</span>
            ) : (
              <span className={`user-status ${selectedUser?.statusActive ? 'online' : 'offline'}`}>
                {selectedUser?.statusActive ? '🟢 Online' : `🕒 ${formatLastSeen(selectedUser?.lastActive)}`}
              </span>
            )}
          </div>
        </div>
      </div>

      {/* Messages Area */}
      <ChatMessages
        messages={messages}
        loggedUser={loggedUser}
        isGroup={isGroup}
      />

      {/* Input Area */}
      <div className="chat-input-container">
        <ChatInput
          message={message}
          setMessage={setMessage}
          sendMessage={sendMessage}
          selectedUser={selectedUser}
          selectedGroup={selectedGroup}
          loggedUser={loggedUser}
        />
      </div>
    </div>
  );
}

export default ChatSection;