import { useEffect, useState } from 'react';
import api, { errMsg } from '../api';
import { useAuth } from '../AuthContext';
import IssueForm, { STATUSES, PRIORITIES, label } from '../components/IssueForm';

export default function Issues() {
  const { user, logout } = useAuth();
  const [issues, setIssues] = useState([]);
  const [filters, setFilters] = useState({ search: '', status: '', priority: '' });
  const [editing, setEditing] = useState(null); // null | {} (new) | issue object
  const [reloadKey, setReloadKey] = useState(0);
  const [error, setError] = useState('');

  // Debounced fetch: re-runs when filters change or after any create/update/delete.
  useEffect(() => {
    const timer = setTimeout(async () => {
      try {
        const { data } = await api.get('/issues', { params: filters });
        setIssues(data);
        setError('');
      } catch (err) {
        setError(errMsg(err, 'Failed to load issues'));
      }
    }, 300);
    return () => clearTimeout(timer);
  }, [filters, reloadKey]);

  const setFilter = (e) => setFilters({ ...filters, [e.target.name]: e.target.value });
  const reload = () => setReloadKey((k) => k + 1);

  const remove = async (issue) => {
    if (!window.confirm(`Delete "${issue.title}"? This cannot be undone.`)) return;
    try {
      await api.delete(`/issues/${issue.id}`);
      reload();
    } catch (err) {
      setError(errMsg(err));
    }
  };

  return (
    <main className="app">
      <header>
        <h1>Issues</h1>
        <div className="row">
          <span>{user.name}</span>
          <button className="ghost" onClick={logout}>Log out</button>
        </div>
      </header>

      <div className="toolbar">
        <input name="search" placeholder="Search by title" value={filters.search} onChange={setFilter} />
        <select name="status" value={filters.status} onChange={setFilter}>
          <option value="">All statuses</option>
          {STATUSES.map((s) => <option key={s} value={s}>{label(s)}</option>)}
        </select>
        <select name="priority" value={filters.priority} onChange={setFilter}>
          <option value="">All priorities</option>
          {PRIORITIES.map((p) => <option key={p} value={p}>{label(p)}</option>)}
        </select>
        <button onClick={() => setEditing({})}>New issue</button>
      </div>

      {error && <p className="error">{error}</p>}

      {editing && (
        <IssueForm
          key={editing.id || 'new'}
          issue={editing}
          onCancel={() => setEditing(null)}
          onSaved={() => { setEditing(null); reload(); }}
        />
      )}

      {issues.length === 0 ? (
        <p className="empty">No issues found. Create one or adjust your filters.</p>
      ) : (
        <ul className="list">
          {issues.map((i) => (
            <li key={i.id}>
              <div>
                <strong>{i.title}</strong>
                {i.description && <p>{i.description}</p>}
                <span className={`tag p-${i.priority}`}>{label(i.priority)}</span>
                <span className="tag">{label(i.status)}</span>
              </div>
              <div className="row">
                <button className="ghost" onClick={() => setEditing(i)}>Edit</button>
                <button className="danger" onClick={() => remove(i)}>Delete</button>
              </div>
            </li>
          ))}
        </ul>
      )}
    </main>
  );
}
