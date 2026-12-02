
import { Search, Plus, Bell } from "lucide-react";

function Header() {
  return (
    <header className="header">
      <div className="header-title">
        <h2>Workspace</h2>
        <p>Manage your projects and track progress.</p>
      </div>

      <div className="header-actions">
        <button className="search-button">
          <Search size={17} />
          <span>Search issues...</span>
          <kbd>Ctrl K</kbd>
        </button>

        <button className="icon-button" aria-label="Notifications">
          <Bell size={19} />
          <span className="notification-dot" />
        </button>

        <button className="create-button">
          <Plus size={18} />
          New Issue
        </button>
      </div>
    </header>
  );
}

export default Header;
