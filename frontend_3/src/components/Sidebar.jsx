import { NavLink, useNavigate } from 'react-router-dom';
import { LayoutDashboard, FolderOpen, LogOut, HardDrive } from 'lucide-react';
import { useAuthStore } from '../store/authStore';
import { useFileStore } from '../store/fileStore';
import { useEffect } from 'react';
import { getStorageStats } from '../api/files';

function formatBytes(bytes) {
  if (!bytes) return '0 B';
  if (bytes < 1024) return bytes + ' B';
  if (bytes < 1048576) return (bytes / 1024).toFixed(1) + ' KB';
  if (bytes < 1073741824) return (bytes / 1048576).toFixed(1) + ' MB';
  return (bytes / 1073741824).toFixed(1) + ' GB';
}

export default function Sidebar() {
  const { user, clearAuth } = useAuthStore();
  const { storageStats, setStorageStats } = useFileStore();
  const navigate = useNavigate();

  useEffect(() => {
    getStorageStats().then(r => setStorageStats(r.data)).catch(() => {});
  }, []);

  const handleLogout = () => { clearAuth(); navigate('/login'); };

  const QUOTA = 5 * 1024 * 1024 * 1024; // 5 GB display quota
  const used = storageStats?.usedBytes || 0;
  const pct = Math.min((used / QUOTA) * 100, 100).toFixed(1);

  return (
    <aside className="sidebar">
      <div className="sidebar-logo">
        <div className="sidebar-logo-icon">☁</div>
        <div className="sidebar-logo-text">Drive<span>Mini</span></div>
      </div>

      <NavLink to="/" end className={({ isActive }) => `nav-item${isActive ? ' active' : ''}`}>
        <LayoutDashboard size={18} /> Dashboard
      </NavLink>
      <NavLink to="/files" className={({ isActive }) => `nav-item${isActive ? ' active' : ''}`}>
        <FolderOpen size={18} /> My Files
      </NavLink>

      <div className="sidebar-bottom">
        <div className="storage-ring-wrap glass" style={{ borderRadius: 10, marginBottom: 12 }}>
          <div style={{ display: 'flex', alignItems: 'center', gap: 8, marginBottom: 4 }}>
            <HardDrive size={14} color="var(--text-2)" />
            <span style={{ fontSize: 12, color: 'var(--text-2)' }}>Storage</span>
          </div>
          <div className="progress-bar-wrap">
            <div className="progress-bar-fill" style={{ width: `${pct}%` }} />
          </div>
          <span style={{ fontSize: 11, color: 'var(--text-3)' }}>
            {formatBytes(used)} / 5 GB used
          </span>
        </div>

        <div className="user-card">
          <div className="user-avatar">{user?.username?.[0]?.toUpperCase() || 'U'}</div>
          <div className="user-info">
            <div className="user-name">{user?.username}</div>
            <div className="user-email">{user?.email}</div>
          </div>
          <button onClick={handleLogout} className="icon-btn" title="Logout">
            <LogOut size={14} />
          </button>
        </div>
      </div>
    </aside>
  );
}
