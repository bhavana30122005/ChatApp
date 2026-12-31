import React, { useEffect, useState, useRef } from "react";
import SockJS from "sockjs-client";
import { Client } from "@stomp/stompjs";

function Chat() {

  const clientRef = useRef(null);
  const [sender, setSender] = useState("");
  const [content, setContent] = useState("");
  const [messages, setMessages] = useState([]);

  useEffect(() => {

    if (clientRef.current) return;   // duplicate connection stop

    const stompClient = new Client({
      webSocketFactory: () => new SockJS("http://localhost:8080/chat"),

      onConnect: () => {
        console.log("Connected");

        stompClient.subscribe("/topic/messages", (message) => {
          const msg = JSON.parse(message.body);
          console.log(msg);
          setMessages((prev) => [...prev, msg]);
        });
      }
    });

    stompClient.activate();
    clientRef.current = stompClient;

  }, []);

  const sendMessage = () => {

    if (clientRef.current) {

      const message = {
        sender: sender,
        content: content
      };

      clientRef.current.publish({
        destination: "/app/sendMessage",
        body: JSON.stringify(message)
      });

      setContent("");
    }

  };

  return (
    <div>

      <h2>Chat Application</h2>

      <input
        type="text"
        placeholder="Enter your name"
        value={sender}
        onChange={(e) => setSender(e.target.value)}
      />

      <br /><br />

      <input
        type="text"
        placeholder="Enter message"
        value={content}
        onChange={(e) => setContent(e.target.value)}
      />

      <button onClick={sendMessage}>Send</button>

      <ul>
        {messages.map((msg, index) => (
          <li key={index}>
            {msg.sender}: {msg.content}
          </li>
        ))}
      </ul>

    </div>
  );
}

export default Chat;
