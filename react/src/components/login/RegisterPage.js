import React, { useState } from 'react';
// import axios from 'axios';
import { useNavigate } from 'react-router-dom';
import './RegisterPage.css';
import api from "../api"; 

const RegisterPage = () => {
    const [user, setUser] = useState({ name: '', email: '', password: '' });
    const navigate = useNavigate();
    const [error] = useState('');

    const handleChange = (e) => {
        setUser({ ...user, [e.target.name]: e.target.value });
    };

    const handleSubmit = async (e) => {
        e.preventDefault();
        try {
            const response = await api.post('/user/add', user, {
                headers: { 'Content-Type': 'application/json' }
            });

            if (response.status === 201) {
                alert("Registration successful!");
                navigate('/login');
            } else if (response.status === 409) {
                alert("Email already registered!");
            }
        } catch (error) {
            console.error("Registration failed", error);
            alert("Error in registration");
        }
    };

    return (
        <div className="body">
            <div className="register-card">
                <h2>Register</h2>
                <form onSubmit={handleSubmit}>
                    <input name="name" placeholder="Name" onChange={handleChange} required/>
                    <input name="email" placeholder="Email" type="email" onChange={handleChange} required />
                    <input name="password" placeholder="Password" type="password" onChange={handleChange} required/>
                    <button type="submit" className="register-button">Register</button>
                </form>
                <div>
                    <button type="submit" className="register-button" onClick={() => navigate('/login')}>Back</button>
                </div>
                {error && <p className="error-text">{error}</p>}
            </div>
        </div>
    );
};

export default RegisterPage;
