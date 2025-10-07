import React,{useState} from "react";
import { useNavigate } from 'react-router-dom';
import './homepage.css';


const Homepage = () => {
  const [theme, setTheme] = useState('light');
    const navigate = useNavigate();
  const toggleTheme = () => {
    setTheme(theme === 'light' ? 'dark' : 'light');
  };
 
  const handleLogin =()=>{
        navigate("/login");
  };
  const handleSignup =()=>{
        navigate("/register");
  };
 
  return (
    <div className={`home-container ${theme}`}>
      <div className="cloud cloud1"></div>
      <div className="cloud cloud2"></div>
      <div className="cloud cloud3"></div>
      <header className="header">
        <h1 className="title">File Manager</h1>
        <div className="auth-buttons">
          <button className="auth-button login"onClick={handleLogin}>Login</button>
          <button className="auth-button login" onClick={handleSignup}>Sign Up</button>
          <button onClick={toggleTheme} className="theme-button">
            {theme === 'light' ? '☀️⛅' : '🌝🌙'}
          </button>
        </div>
      </header>
      <main className="main-content">
        <h2>Welcome to Your Secure File Manager</h2>
        <p>Store, manage, and access your files securely with us!.</p>
        <div className="feature-grid">
          <div className="feature-card">
            <h3>Secure Storage</h3>
            <p>End-to-end encryption for your files.</p>
          </div>
          <div className="feature-card">
            <h3>Easy Access</h3>
            <p>Access your files anytime, anywhere.</p>
          </div>
          <div className="feature-card">
            <h3>Fast Sharing</h3>
            <p>Share files with a single click.</p>
          </div>
        </div>
      </main>
     
    </div>
  );
};

export default Homepage;
