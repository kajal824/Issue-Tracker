import { useState } from 'react';
import api, { errMsg } from '../api';

// Values match the backend enums; labels are what the user sees.
export const STATUSES = ['OPEN', 'IN_PROGRESS', 'RESOLVED'];
export const PRIORITIES = ['LOW', 'MEDIUM', 'HIGH'];
export const label = (v) => v.split('_').map((w) => w[0] + w.slice(1).toLowerCase()).join(' ');

export default function IssueForm({ issue, onSaved, onCancel }) {
  const [form, setForm] = useState({
    title: issue?.title || '',
    description: issue?.description || '',
    priority: issue?.priority || 'MEDIUM',
    status: issue?.status || 'OPEN',
  });
  const [error, setError] = useState('');

  const change = (e) => setForm({ ...form, [e.target.name]: e.target.value });

  const submit = async (e) => {
    e.preventDefault();
    setError('');
    try {
      if (issue?.id) await api.put(`/issues/${issue.id}`, form);
      else await api.post('/issues', form);
      onSaved();
    } catch (err) {
      setError(errMsg(err));
    }
  };

  return (
    <form className="issue-form" onSubmit={submit}>
      <h2>{issue?.id ? 'Edit issue' : 'New issue'}</h2>
      <input name="title" placeholder="Title" value={form.title} onChange={change} maxLength={100} required />
      <textarea name="description" placeholder="Description" rows={4} value={form.description} onChange={change} maxLength={1000} />
      <div className="row">
        <label>Priority
          <select name="priority" value={form.priority} onChange={change}>
            {PRIORITIES.map((p) => <option key={p} value={p}>{label(p)}</option>)}
          </select>
        </label>
        <label>Status
          <select name="status" value={form.status} onChange={change}>
            {STATUSES.map((s) => <option key={s} value={s}>{label(s)}</option>)}
          </select>
        </label>
      </div>
      {error && <p className="error">{error}</p>}
      <div className="row">
        <button>{issue?.id ? 'Save changes' : 'Create issue'}</button>
        <button type="button" className="ghost" onClick={onCancel}>Cancel</button>
      </div>
    </form>
  );
}
