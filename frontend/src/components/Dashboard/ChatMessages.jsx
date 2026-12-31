import React, { useEffect, useRef } from "react";
import "./ChatMessages.css";

function ChatMessages({ messages = [], loggedUser, isGroup }) {
  const chatRef = useRef(null);

  // Auto scroll to bottom
  useEffect(() => {
    if (chatRef.current) {
      chatRef.current.scrollTop = chatRef.current.scrollHeight;
    }
  }, [messages]);

  return (
    <div className="chat-messages" ref={chatRef}>
      {messages.length === 0 && (
        <div className="no-messages">Start conversation 👋</div>
      )}

      {messages.map((msg) => {
        const isSent = msg.sender?.id === loggedUser?.id;
        const status = msg.status?.toUpperCase() || "SENT";

        const time = msg.timestamp
          ? new Date(msg.timestamp).toLocaleTimeString([], {
              hour: "2-digit",
              minute: "2-digit",
            })
          : "";

        return (
          <div
            key={msg.id}
            className={`message ${isSent ? "sent" : "received"}`}
          >
            <div className="message-content">
              
              {/* 🔥 GROUP CHAT: sender name show */}
              {isGroup && !isSent && (
                <div className="sender-name">
                  {msg.sender?.username || msg.sender?.name}
                </div>
              )}

              <span className="message-text">{msg.content}</span>

              <span className="time">{time}</span>

              {/* ✔ ticks only for sender */}
              {isSent && (
                <span className={`tick ${status.toLowerCase()}`}>
                  {status === "SEEN"
                    ? "✔✔"
                    : status === "DELIVERED"
                    ? "✔✔"
                    : "✔"}
                </span>
              )}
            </div>
          </div>
        );
      })}
    </div>
  );
}

export default ChatMessages;
