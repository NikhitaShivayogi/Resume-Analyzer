import React, { useState, useEffect } from 'react';
import { userAPI } from '../services/api';
import { useAuth } from '../context/AuthContext';
import toast from 'react-hot-toast';
import LoadingSpinner from '../components/LoadingSpinner';
import { PlusIcon, XMarkIcon, PencilIcon, CheckIcon } from '@heroicons/react/24/outline';

const ProfilePage = () => {
  const { user, updateUser } = useAuth();
  const [profile, setProfile] = useState(null);
  const [loading, setLoading] = useState(true);
  const [editing, setEditing] = useState(false);
  const [saving, setSaving] = useState(false);
  const [form, setForm] = useState({});
  const [skillInput, setSkillInput] = useState('');

  useEffect(() => {
    userAPI.getProfile()
      .then(res => {
        setProfile(res.data.data);
        setForm(res.data.data);
      })
      .catch(() => {})
      .finally(() => setLoading(false));
  }, []);

  const handleSave = async () => {
    setSaving(true);
    try {
      const res = await userAPI.updateProfile({
        name: form.name,
        preferredJobRole: form.preferredJobRole,
        skills: form.skills,
        profileSummary: form.profileSummary,
        linkedinUrl: form.linkedinUrl,
        githubUrl: form.githubUrl,
      });
      setProfile(res.data.data);
      setForm(res.data.data);
      updateUser({ name: form.name, preferredJobRole: form.preferredJobRole });
      setEditing(false);
      toast.success('Profile updated!');
    } catch {
      toast.error('Failed to update profile');
    } finally {
      setSaving(false);
    }
  };

  const addSkill = () => {
    const trimmed = skillInput.trim();
    if (trimmed && !form.skills?.includes(trimmed)) {
      setForm({ ...form, skills: [...(form.skills || []), trimmed] });
      setSkillInput('');
    }
  };

  const removeSkill = (skill) => {
    setForm({ ...form, skills: form.skills.filter(s => s !== skill) });
  };

  if (loading) {
    return (
      <div className="flex items-center justify-center h-64">
        <LoadingSpinner size="lg" text="Loading profile..." />
      </div>
    );
  }

  return (
    <div className="max-w-2xl mx-auto space-y-6 animate-fade-in">
      <div className="flex items-center justify-between">
        <h1 className="text-2xl font-bold text-gray-900 dark:text-white">Profile</h1>
        {!editing ? (
          <button
            onClick={() => setEditing(true)}
            className="inline-flex items-center gap-2 px-4 py-2 bg-gray-100 dark:bg-dark-border text-gray-700 dark:text-dark-text rounded-xl hover:bg-gray-200 dark:hover:bg-gray-600 transition-colors"
          >
            <PencilIcon className="w-4 h-4" />
            Edit Profile
          </button>
        ) : (
          <div className="flex gap-2">
            <button
              onClick={() => { setEditing(false); setForm(profile); }}
              className="px-4 py-2 bg-gray-100 dark:bg-dark-border text-gray-700 dark:text-dark-text rounded-xl hover:bg-gray-200 transition-colors"
            >
              Cancel
            </button>
            <button
              onClick={handleSave}
              disabled={saving}
              className="inline-flex items-center gap-2 px-4 py-2 bg-blue-600 text-white rounded-xl hover:bg-blue-700 transition-colors disabled:opacity-60"
            >
              {saving ? <div className="w-4 h-4 border-2 border-white/30 border-t-white rounded-full animate-spin" /> : <CheckIcon className="w-4 h-4" />}
              Save
            </button>
          </div>
        )}
      </div>

      {/* Avatar & Stats */}
      <div className="bg-white dark:bg-dark-card rounded-2xl border border-gray-200 dark:border-dark-border p-6">
        <div className="flex items-center gap-5">
          <div className="w-20 h-20 bg-gradient-to-br from-blue-500 to-purple-600 rounded-2xl flex items-center justify-center text-white text-3xl font-bold">
            {profile?.name?.charAt(0)?.toUpperCase()}
          </div>
          <div>
            <h2 className="text-xl font-bold text-gray-900 dark:text-white">{profile?.name}</h2>
            <p className="text-gray-500 dark:text-dark-muted">{profile?.email}</p>
            {profile?.preferredJobRole && (
              <span className="inline-block mt-1 px-3 py-1 bg-blue-100 dark:bg-blue-900/30 text-blue-600 dark:text-blue-400 rounded-full text-sm">
                {profile.preferredJobRole}
              </span>
            )}
          </div>
          <div className="ml-auto flex gap-6 text-center">
            <div>
              <p className="text-2xl font-bold text-gray-900 dark:text-white">{profile?.totalAnalyses || 0}</p>
              <p className="text-xs text-gray-500 dark:text-dark-muted">Analyses</p>
            </div>
            <div>
              <p className="text-2xl font-bold text-gray-900 dark:text-white">{profile?.totalResumes || 0}</p>
              <p className="text-xs text-gray-500 dark:text-dark-muted">Resumes</p>
            </div>
          </div>
        </div>
      </div>

      {/* Edit Form */}
      <div className="bg-white dark:bg-dark-card rounded-2xl border border-gray-200 dark:border-dark-border p-6 space-y-4">
        <h3 className="font-semibold text-gray-900 dark:text-white">Personal Information</h3>

        <div className="grid grid-cols-2 gap-4">
          <div>
            <label className="block text-sm font-medium text-gray-700 dark:text-dark-text mb-1.5">Full Name</label>
            <input
              type="text"
              value={form.name || ''}
              onChange={(e) => setForm({ ...form, name: e.target.value })}
              disabled={!editing}
              className="w-full px-4 py-2.5 rounded-xl border border-gray-300 dark:border-dark-border bg-white dark:bg-dark-bg text-gray-900 dark:text-white focus:outline-none focus:ring-2 focus:ring-blue-500 disabled:bg-gray-50 dark:disabled:bg-dark-card disabled:cursor-not-allowed"
            />
          </div>
          <div>
            <label className="block text-sm font-medium text-gray-700 dark:text-dark-text mb-1.5">Preferred Job Role</label>
            <input
              type="text"
              value={form.preferredJobRole || ''}
              onChange={(e) => setForm({ ...form, preferredJobRole: e.target.value })}
              disabled={!editing}
              placeholder="e.g. Backend Developer"
              className="w-full px-4 py-2.5 rounded-xl border border-gray-300 dark:border-dark-border bg-white dark:bg-dark-bg text-gray-900 dark:text-white focus:outline-none focus:ring-2 focus:ring-blue-500 disabled:bg-gray-50 dark:disabled:bg-dark-card disabled:cursor-not-allowed"
            />
          </div>
        </div>

        <div>
          <label className="block text-sm font-medium text-gray-700 dark:text-dark-text mb-1.5">Profile Summary</label>
          <textarea
            value={form.profileSummary || ''}
            onChange={(e) => setForm({ ...form, profileSummary: e.target.value })}
            disabled={!editing}
            rows={3}
            placeholder="Brief professional summary..."
            className="w-full px-4 py-2.5 rounded-xl border border-gray-300 dark:border-dark-border bg-white dark:bg-dark-bg text-gray-900 dark:text-white focus:outline-none focus:ring-2 focus:ring-blue-500 disabled:bg-gray-50 dark:disabled:bg-dark-card disabled:cursor-not-allowed resize-none"
          />
        </div>

        <div className="grid grid-cols-2 gap-4">
          <div>
            <label className="block text-sm font-medium text-gray-700 dark:text-dark-text mb-1.5">LinkedIn URL</label>
            <input
              type="url"
              value={form.linkedinUrl || ''}
              onChange={(e) => setForm({ ...form, linkedinUrl: e.target.value })}
              disabled={!editing}
              placeholder="https://linkedin.com/in/..."
              className="w-full px-4 py-2.5 rounded-xl border border-gray-300 dark:border-dark-border bg-white dark:bg-dark-bg text-gray-900 dark:text-white focus:outline-none focus:ring-2 focus:ring-blue-500 disabled:bg-gray-50 dark:disabled:bg-dark-card disabled:cursor-not-allowed"
            />
          </div>
          <div>
            <label className="block text-sm font-medium text-gray-700 dark:text-dark-text mb-1.5">GitHub URL</label>
            <input
              type="url"
              value={form.githubUrl || ''}
              onChange={(e) => setForm({ ...form, githubUrl: e.target.value })}
              disabled={!editing}
              placeholder="https://github.com/..."
              className="w-full px-4 py-2.5 rounded-xl border border-gray-300 dark:border-dark-border bg-white dark:bg-dark-bg text-gray-900 dark:text-white focus:outline-none focus:ring-2 focus:ring-blue-500 disabled:bg-gray-50 dark:disabled:bg-dark-card disabled:cursor-not-allowed"
            />
          </div>
        </div>

        {/* Skills */}
        <div>
          <label className="block text-sm font-medium text-gray-700 dark:text-dark-text mb-1.5">Skills</label>
          {editing && (
            <div className="flex gap-2 mb-2">
              <input
                type="text"
                value={skillInput}
                onChange={(e) => setSkillInput(e.target.value)}
                onKeyDown={(e) => e.key === 'Enter' && (e.preventDefault(), addSkill())}
                placeholder="Add a skill..."
                className="flex-1 px-4 py-2.5 rounded-xl border border-gray-300 dark:border-dark-border bg-white dark:bg-dark-bg text-gray-900 dark:text-white focus:outline-none focus:ring-2 focus:ring-blue-500"
              />
              <button onClick={addSkill} className="px-4 py-2.5 bg-blue-600 text-white rounded-xl hover:bg-blue-700 transition-colors">
                <PlusIcon className="w-5 h-5" />
              </button>
            </div>
          )}
          <div className="flex flex-wrap gap-2">
            {(form.skills || []).map(skill => (
              <span key={skill} className="inline-flex items-center gap-1 px-3 py-1.5 bg-blue-100 dark:bg-blue-900/30 text-blue-700 dark:text-blue-300 rounded-full text-sm">
                {skill}
                {editing && (
                  <button onClick={() => removeSkill(skill)} className="hover:text-blue-900 dark:hover:text-blue-100">
                    <XMarkIcon className="w-3.5 h-3.5" />
                  </button>
                )}
              </span>
            ))}
            {(!form.skills || form.skills.length === 0) && (
              <p className="text-sm text-gray-400 dark:text-dark-muted">No skills added yet</p>
            )}
          </div>
        </div>
      </div>
    </div>
  );
};

export default ProfilePage;
