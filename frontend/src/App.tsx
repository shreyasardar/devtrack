
import { BrowserRouter, Routes, Route } from "react-router-dom";

import Sidebar from "./components/Sidebar";
import Header from "./components/Header";
import Dashboard from "./pages/Dashboard";
import Login from "./pages/Login";
import Projects from "./pages/Projects";
import ProjectDetails from "./pages/ProjectDetails";
import ProtectedRoute from "./components/ProtectedRoute";

function App() {
  return (
    <BrowserRouter>
      <Routes>
        <Route path="/login" element={<Login />} />

        <Route element={<ProtectedRoute />}>
          <Route
            path="/"
            element={
              <div className="app-layout">
                <Sidebar />
                <main className="main-content">
                  <Header />
                  <Dashboard />
                </main>
              </div>
            }
          />

          <Route
            path="/projects"
            element={
              <div className="app-layout">
                <Sidebar />
                <main className="main-content">
                  <Header />
                  <Projects />
                </main>
              </div>
            }
          />

          <Route
            path="/projects/:projectId"
            element={
              <div className="app-layout">
                <Sidebar />
                <main className="main-content">
                  <Header />
                  <ProjectDetails />
                </main>
              </div>
            }
          />
        </Route>
      </Routes>
    </BrowserRouter>
  );
}

export default App;
