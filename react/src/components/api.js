import axios from "axios";

const api = axios.create({
  baseURL: "http://localhost:8081/fileupload-0.0.1-SNAPSHOT",
  withCredentials: true, // if you're using cookies or sessions
});

export default api;
