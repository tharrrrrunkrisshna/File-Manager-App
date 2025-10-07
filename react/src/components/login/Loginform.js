import React, { useState } from "react";
// import axios from "axios";
import { useNavigate } from 'react-router-dom';
import './Loginform.css';
import api from "../api"; 

function LoginForm() {
const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const navigate = useNavigate();
 
  const handleLogin = async (e) => {
    e.preventDefault();
    try {
      const response = await api.post('/user/login', {
        email,
        password,
      }, { withCredentials: true });
      localStorage.setItem("isLoggedIn", "true"); 
      localStorage.setItem('UserName', response.data.currName);
      localStorage.setItem('UserId', response.data.currUserId);
      localStorage.setItem('UserEmail', response.data.currEmail);
 
     
      setError('');
      console.log(response.data);
      // window.location.href = "/fileupload-0.0.1-SNAPSHOT/dashboard";
      navigate("/dashboard")
     
    } catch (err) {
      setError('Invalid credentials');
    }
  };
 
  return (
    
    <div className="login-card" >
 
      <h1>File Manager</h1>
      <p>Login</p>
      
 
      <form onSubmit={handleLogin}>
        <input
          type="email"
          placeholder="Email"
          value={email}
          onChange={(e) => setEmail(e.target.value)}
          required
        />
        <input
          type="password"
          placeholder="Password"
          value={password}
          onChange={(e) => setPassword(e.target.value)}
          required
        />
        <button className="bottom-button" type="submit">Login</button>
        <button
          className="bottom-button"
          type="button"
          onClick={() => navigate('/register')}
        >
          Register
        </button>
        {error && <p className="error-text">{error}</p>}
      </form>
    </div>
  );
};
export default LoginForm;
