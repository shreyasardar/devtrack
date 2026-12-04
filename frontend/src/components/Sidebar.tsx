import {
  LayoutDashboard,
  FolderKanban,
  ClipboardList,
  Bell,
  Settings,
  GitBranch,
  ChevronDown,
  LogOut,
} from "lucide-react";

import { NavLink, useNavigate } from "react-router-dom";
import { logout, getCurrentUser } from "../services/auth";

interface SidebarProps {
  isOpen: boolean;
  onClose: () => void;
}

const navigation = [
  { name: "Dashboard", path: "/", icon: LayoutDashboard },
  { name: "Projects", path: "/projects", icon: FolderKanban },
  { name: "Issues", path: "/issues", icon: ClipboardList },
  { name: "Notifications", path: "/notifications", icon: Bell },
];

function Sidebar({ isOpen, onClose }: SidebarProps) {
  const navigate = useNavigate();
  const user = getCurrentUser();

  const handleLogout = () => {
    logout();
    onClose();
    navigate("/login", { replace: true });
  };

  return (
    <aside className={`sidebar ${isOpen ? "sidebar-visible" : ""}`}>
      <div className="sidebar-brand">
        <div className="brand-icon">
          <GitBranch size={22} />
        </div>

        <span>DevTrack</span>
        <ChevronDown size={16} className="brand-chevron" />
      </div>

      <div className="workspace-label">WORKSPACE</div>

      <nav className="sidebar-nav">
        {navigation.map((item) => {
          const Icon = item.icon;

          return (
            <NavLink
              key={item.name}
              to={item.path}
              end={item.path === "/"}
              onClick={onClose}
              className={({ isActive }) =>
                `nav-item ${isActive ? "active" : ""}`
              }
            >
              <Icon size={18} />
              <span>{item.name}</span>
            </NavLink>
          );
        })}
      </nav>

      <div className="sidebar-bottom">
        <NavLink
          to="/settings"
          className="nav-item"
          onClick={onClose}
        >
          <Settings size={18} />
          <span>Settings</span>
        </NavLink>

        <div className="sidebar-profile">
          <div className="avatar">
            {user?.name?.charAt(0).toUpperCase() || "U"}
          </div>

          <div className="profile-info">
            <strong>{user?.name || "User"}</strong>
            <span>{user?.role || "Developer"}</span>
          </div>

          <button
            className="logout-button"
            onClick={handleLogout}
            title="Logout"
            aria-label="Logout"
          >
            <LogOut size={17} />
          </button>
        </div>
      </div>
    </aside>
  );
}

export default Sidebar;