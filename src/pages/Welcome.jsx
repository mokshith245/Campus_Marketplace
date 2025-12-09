import React from "react";

export default function Welcome() {
  return (
    <main className="welcome">
      <h1>Welcome to Marketplace</h1>
      <button onClick={() => alert("Let's build!")}>Get started</button>
    </main>
  );
}
