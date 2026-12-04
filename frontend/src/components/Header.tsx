import { Search, Plus, Bell, Menu } from "lucide-react";

interface HeaderProps {
  onMenuClick: () => void;
}

function Header({ onMenuClick }: HeaderProps) {
  return (
    <header className="header">
      <button
        className="mobile-menu-button"
        onClick={onMenuClick}
        aria-label="Open navigation menu"
      >
        <Menu size={22} />
      </button>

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
          <span>New Issue</span>
        </button>
      </div>
    </header>
  );
}

export default Header;