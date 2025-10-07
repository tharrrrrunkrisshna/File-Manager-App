import React, { useState, useEffect } from "react";
import axios from "axios";
import "./Dashboard.css";
import {  useNavigate } from "react-router-dom";
import api from "../api"; 

axios.defaults.withCredentials = true;

const Dashboard = () => {
  const [selectedFile, setSelectedFile] = useState(null);
  const [files, setFiles] = useState([]);
  const [searchQuery, setSearchQuery] = useState("");
  const [selectedFiles, setSelectedFiles] = useState([]);
  const navigate=useNavigate();
  const userId=localStorage.getItem("UserId");
  // const [sortBy, setSortBy] = useState("name");
//   const api = axios.create({
//   baseURL: "http://localhost:8081/fileupload-0.0.1-SNAPSHOT",
//   withCredentials: true, // if needed for cookies/auth
// });
 



  const fetchFiles = async () => {
    try {
      const response = await api.get("/file/list",{
        params:{ userId:userId}
      });
      setFiles(response.data);
    } catch (error) {
      console.error("Error fetching files:", error);
    }
  };
  
//   const sortFiles = (files, sortBy) => {
//   return [...files].sort((a, b) => {
//     switch (sortBy) {
//       case "name":
//         return a.fileName.localeCompare(b.fileName);
//       case "size":
//         return (a.fileSize || 0) - (b.fileSize || 0);
//       case "type":
//         return a.fileType.localeCompare(b.fileType);
//       case "date":
//         return new Date(b.modified) - new Date(a.modified);
//       default:
//         return 0;
//     }
//   });
// };
 
// const filteredFiles = sortFiles(
//   files.filter((file) =>
//     file.fileName.toLowerCase().includes(searchQuery.toLowerCase())
//   ),
//   sortBy
// );

 

  useEffect(() => {
    fetchFiles();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  const handleUpload = async () => {
    if (!selectedFile) return;
    const formData = new FormData();
    formData.append("file", selectedFile);
    formData.append("userId",userId)
  
    try {
      await api.post("/file/upload", formData);
      fetchFiles();
      setSelectedFile(null);
    } catch (error) {
      console.error("Upload failed:", error);
      alert("Upload failed. See console for details.");
    }
  };

  const downloadSelected = async () => {
    for (const file of selectedFiles) {
      try {
        const response = await api.get(`/file/download`, {
          params: { file: file.fileName },
          responseType: "blob",
          withCredentials: true,
        });

        const url = window.URL.createObjectURL(new Blob([response.data]));
        const link = document.createElement("a");
        link.href = url;
        link.setAttribute("download", file.fileName);
        document.body.appendChild(link);
        link.click();
        document.body.removeChild(link);
      } catch (error) {
        console.error("Download failed:", error);
        alert(`Download failed for ${file.fileName}`);
      }
    }
  };

  const deleteSelected = async () => {
    for (const file of selectedFiles) {
      try {
        await api.delete(`/file/delete/${file.fileId}`);
      } catch (error) {
        console.error("Delete failed:", error);
        alert(`Error deleting ${file.fileName}`);
      }
    }
    alert("Selected files deleted successfully!");
    fetchFiles();
    setSelectedFiles([]);
  };
   const deleteAll = async () => {
    try {
        await api.delete(`/file/deleteall`);
      } catch (error) {
        console.error("Delete failed:", error);
        alert(`Error deleting`);
      }
    alert("All files deleted  successfully!");
    fetchFiles();
    setSelectedFiles([]);
   };

  const handleCheckboxChange = (file) => {
    setSelectedFiles((prevSelected) =>
      prevSelected.some((f) => f.fileId === file.fileId)
        ? prevSelected.filter((f) => f.fileId !== file.fileId)
        : [...prevSelected, file]
    );
  };


  return (
    <div className="dashboard-root">
      <header className="dashboard-header">
        <h1 className="dashboard-title">File Manager</h1>
        <button
          className="logout-btn"
          onClick={() => {
            localStorage.clear();
            // window.location.href = "/fileupload-0.0.1-SNAPSHOT/";
            navigate("/");
          }}
        >
          <span className="logout-icon">&#x21B5;</span> Logout
        </button>
      </header>
      <div className="dashboard-content">
        <aside className="dashboard-sidebar">
          <div className="profile-card">
            
            <div className="profile-info">
              <h3>Profile</h3>
              <p className="profile-welcome">Welcome back!  <b> {localStorage.getItem('UserName')}</b></p>
              <div className="profile-stats">
                <div>Email: <b> {localStorage.getItem('UserEmail')}</b></div>
                <div>User Id: <b> {localStorage.getItem('UserId')}</b></div>
              </div>
            </div>
          </div>
        </aside>
        <main className="dashboard-main">
          <div className="top-controls">
            <input
              type="text"
              className="search-input"
              placeholder="Search files..."
              value={searchQuery}
              onChange={(e) => setSearchQuery(e.target.value)}
            />
            {/* <select
              className="sort-select"
              value={sortBy}
              onChange={(e) => setSortBy(e.target.value)}
            >
              <option value="name">Sort by Name</option>
              <option value="size">Sort by Size</option>
              <option value="type">Sort by Type</option>
              <option value="date">Sort by Date</option>
            </select> */}
           
            
          </div>
          <section className="upload-card">
            <h2><span className="upload-icon">&#8682;</span> Upload Files</h2>
            <div className="upload-section">
              <input
                id="file-upload"
                type="file"
                onChange={(e) => setSelectedFile(e.target.files[0])}
                style={{ display: "none" }}
              />
              <label htmlFor="file-upload" className="choose-file-btn">
                Choose Files</label> {selectedFile ? selectedFile.name : "No file chosen"}
              
              <button className="upload-btn" onClick={handleUpload}>
                <span className="upload-btn-icon">&#8682;</span> Upload File
              </button>
            </div>
          </section>
          <section className="files-card">
            <h2>Your Files</h2>
            {files.length === 0 ? (
              
              <div className="no-files">
                <div className="no-files-icon">&#8682;</div>
                <div className="no-files-title">No files uploaded yet</div>
                <div className="no-files-desc">Upload your first file to get started</div>
              </div>
            ) : (
              <>
                <div className="file-actions">
                  <button onClick={downloadSelected} disabled={!selectedFiles.length}>Download Selected</button>
                  <button onClick={deleteSelected} disabled={!selectedFiles.length}>Delete Selected</button>
                  <button onClick={deleteAll}>Delete All</button>
                  <button onClick={() => setSelectedFiles(files)}>Select All</button>
                  <button onClick={() => setSelectedFiles([])}>Clear Selection</button>
                </div>
                <table className="files-table">
                  <thead> 
                    <tr>
                      <th>Select</th>
                      <th>FileName</th>
                      <th>Type</th>
                      <th>Size</th>
                      <th>Last Modified</th>
                    </tr>
                  </thead>
                  <tbody>
                    {files
                      .filter((file) =>
                        file.fileName.toLowerCase().includes(searchQuery.toLowerCase())
                      )
                      .map((file) => (
 
                        <tr key={file.fileId}>
                          <td>
                            <input
                              type="checkbox"
                              onChange={() => handleCheckboxChange(file)}
                              checked={selectedFiles.some(f => f.fileId === file.fileId)}
                            />
                          </td>
                          <td>{file.fileName.replace(/\.[^/.]+$/, "")}</td>
                          <td>{file.fileType}</td>
                          <td>{file.formattedSize}</td>
                          <td>{new Date(file.modified).toLocaleString()}</td>
                        </tr>
                      ))}
                  </tbody>
                </table>
              </>
            )}
          </section>
        </main>
      </div>
    </div>
  );
};

export default Dashboard;
