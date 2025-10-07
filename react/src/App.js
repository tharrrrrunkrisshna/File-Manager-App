
import './App.css';
import { BrowserRouter, Routes, Route, Navigate } from "react-router-dom";
import LoginForm from './components/login/Loginform';
import Dashboard from './components/dashboard/Dashboard';
import RegisterPage from './components/login/RegisterPage';
import Homepage from './components/Homepage/Homepage';

function App() {
  const isLoggedIn = localStorage.getItem("isLoggedIn");
  return (
    <BrowserRouter basename="/fileupload-0.0.1-SNAPSHOT">
            <Routes>
                <Route path="/" element={<Homepage/>} />
                <Route path="/login" element={<LoginForm/>} />
                <Route path="/dashboard" element={isLoggedIn ? <Dashboard /> : <Navigate to="/dashboard" />} />
                <Route path="/register" element={<RegisterPage />} />
            </Routes>
        </BrowserRouter>
  )
}

export default App;
// import './App.css';
// import { HashRouter, Routes, Route, Navigate } from "react-router-dom";
// import LoginForm from './components/login/Loginform';
// import Dashboard from './components/dashboard/Dashboard';
// import RegisterPage from './components/login/RegisterPage';
// import Homepage from './components/Homepage/Homepage';

// function App() {
//   const isLoggedIn = localStorage.getItem("isLoggedIn");

//   return (
//     <HashRouter>
//       <Routes>
//         <Route path="/" element={<Homepage />} />
//         <Route path="/login" element={<LoginForm />} />
//         <Route path="/dashboard" element={isLoggedIn ? <Dashboard /> : <Navigate to="/login" />} />
//         <Route path="/register" element={<RegisterPage />} />
//       </Routes>
//     </HashRouter>
//   );
// }

// export default App;
