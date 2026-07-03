import React, { useState, useEffect } from 'react';
import { jdAPI } from '../services/api';
import LoadingSpinner from '../components/LoadingSpinner';
import FileDropzone from '../components/FileDropzone';
import toast from 'react-hot-toast';
import { BriefcaseIcon, TrashIcon, PlusIcon, XMarkIcon } from '@heroicons/react/24/outline';

const JobDescriptionsPage = () => {
  const [jds, setJds] = useState([]);
  const [loading, setLoading] = useState(true);
  const [showForm, setShowForm] = useState(false);
  const [formMode, setFormMode] = useState('paste');
  const [form, setForm] = useState({ jobTitle: '', companyName: '', content: '' });
  const [file, setFile] = useState(null);
  const [saving, setSaving] = useState(false);
  const [expandedId, setExpandedId] = useState(null);

  useEffect(() => {
    jdAPI.getAll()
      .then(res => setJds(res.data.data || []))
      .catch(() => {})
      .finally(() => setLoading(false));
  }, []);

  const handleSave = async () => {
    if (formMode === 'paste' && !form.content.trim()) {
      toast.error('Please enter job description content');
      return;
    }
    setSaving(true);
    try {
      let res;
      if (formMode === 'upload' && file) {
        const formData = new FormData();
        formData.append('file', file);
        if (form.jobTitle) formData.append('jobTitle', form.jobTitle);
        if (form.companyName) formData.append('companyName', form.companyName);
        res = await jdAPI.upload(formData);
      } else {
        res = await jdAPI.save(form);
      }
      setJds([res.data.data, ...jds]);
      setForm({ jobTitle: '', companyName: '', content: '' });
      setFile(null);
      setShowForm(false);
      toast.success('Job description saved!');
    } catch (err) {
      toast.error(err.response?.data?.message || 'Failed to save');
    } finally {
      setSaving(false);
    }
  };

  const handleDelete = async (id) => {
    if (!window.confirm('Delete this job description?')) return;
    try {
      await jdAPI.delete(id);
      setJds(jds.filter(j => j.id !== id));
      toast.success('Deleted successfully');
    } catch {
      toast.error('Failed to delete');
    }
  };

  const formatDate = (dateStr) => new Date(dateStr).toLocaleDateString('en-US', {
    month: 'short', day: 'numeric', year: 'numeric'
  });

  return (
    <div className="space-y-6 animate-fade-in">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold text-gray-900 dark:text-white">Job Descriptions</h1>
          <p className="text-gray-500 dark:text-dark-muted mt-1">Save and manage job descriptions for analysis</p>
        </div>
        <button
          onClick={() => setShowForm(!showForm)}
          className="inline-flex items-center gap-2 px-4 py-2.5 bg-gradient-to-r from-blue-600 to-purple-600 text-white font-medium rounded-xl hover:from-blue-700 hover:to-purple-700 transition-all shadow-lg shadow-blue-500/30"
        >
          {showForm ? <XMarkIcon className="w-4 h-4" /> : <PlusIcon className="w-4 h-4" />}
          {showForm ? 'Cancel' : 'Add JD'}
        </button>
      </div>

      {/* Add Form */}
      {showForm && (
        <div className="bg-white dark:bg-dark-card rounded-2xl border border-gray-200 dark:border-dark-border p-6 animate-slide-up">
          <h2 className="font-semibold text-gray-900 dark:text-white mb-4">Add Job Description</h2>

          <div className="grid grid-cols-2 gap-3 mb-4">
            <input
              type="text"
              value={form.jobTitle}
              onChange={(e) => setForm({ ...form, jobTitle: e.target.value })}
              placeholder="Job Title"
              className="px-4 py-2.5 rounded-xl border border-gray-300 dark:border-dark-border bg-white dark:bg-dark-bg text-gray-900 dark:text-white focus:outline-none focus:ring-2 focus:ring-blue-500"
            />
            <input
              type="text"
              value={form.companyName}
              onChange={(e) => setForm({ ...form, companyName: e.target.value })}
              placeholder="Company Name"
              className="px-4 py-2.5 rounded-xl border border-gray-300 dark:border-dark-border bg-white dark:bg-dark-bg text-gray-900 dark:text-white focus:outline-none focus:ring-2 focus:ring-blue-500"
            />
          </div>

          <div className="flex gap-2 mb-4">
            {['paste', 'upload'].map(mode => (
              <button
                key={mode}
                onClick={() => setFormMode(mode)}
                className={`px-4 py-2 rounded-lg text-sm font-medium transition-colors capitalize ${
                  formMode === mode ? 'bg-blue-600 text-white' : 'bg-gray-100 dark:bg-dark-border text-gray-600 dark:text-dark-muted'
                }`}
              >
                {mode === 'paste' ? 'Paste Text' : 'Upload File'}
              </button>
            ))}
          </div>

          {formMode === 'paste' ? (
            <textarea
              value={form.content}
              onChange={(e) => setForm({ ...form, content: e.target.value })}
              rows={8}
              placeholder="Paste the full job description here..."
              className="w-full px-4 py-3 rounded-xl border border-gray-300 dark:border-dark-border bg-white dark:bg-dark-bg text-gray-900 dark:text-white focus:outline-none focus:ring-2 focus:ring-blue-500 resize-none"
            />
          ) : (
            <FileDropzone file={file} onFileSelect={setFile} onRemove={() => setFile(null)} />
          )}

          <button
            onClick={handleSave}
            disabled={saving}
            className="mt-4 w-full py-3 bg-blue-600 hover:bg-blue-700 text-white font-medium rounded-xl transition-colors disabled:opacity-60 flex items-center justify-center gap-2"
          >
            {saving ? (
              <><div className="w-4 h-4 border-2 border-white/30 border-t-white rounded-full animate-spin" />Saving...</>
            ) : 'Save Job Description'}
          </button>
        </div>
      )}

      {/* JD List */}
      {loading ? (
        <div className="flex justify-center py-12">
          <LoadingSpinner size="lg" text="Loading job descriptions..." />
        </div>
      ) : jds.length === 0 ? (
        <div className="bg-white dark:bg-dark-card rounded-2xl border border-gray-200 dark:border-dark-border p-12 text-center">
          <BriefcaseIcon className="w-16 h-16 text-gray-300 dark:text-dark-border mx-auto mb-4" />
          <h3 className="text-lg font-semibold text-gray-900 dark:text-white mb-2">No job descriptions yet</h3>
          <p className="text-gray-500 dark:text-dark-muted">Add your first job description to start analyzing</p>
        </div>
      ) : (
        <div className="grid gap-4">
          {jds.map((jd) => (
            <div key={jd.id} className="bg-white dark:bg-dark-card rounded-2xl border border-gray-200 dark:border-dark-border overflow-hidden">
              <div className="flex items-start gap-4 p-5">
                <div className="w-12 h-12 bg-purple-100 dark:bg-purple-900/30 rounded-xl flex items-center justify-center flex-shrink-0">
                  <BriefcaseIcon className="w-6 h-6 text-purple-600 dark:text-purple-400" />
                </div>
                <div className="flex-1 min-w-0">
                  <h3 className="font-semibold text-gray-900 dark:text-white">
                    {jd.jobTitle || 'Untitled Position'}
                    {jd.companyName && <span className="text-gray-500 dark:text-dark-muted font-normal"> @ {jd.companyName}</span>}
                  </h3>
                  <div className="flex items-center gap-3 mt-1 text-xs text-gray-500 dark:text-dark-muted">
                    {jd.experienceLevel && <span className="px-2 py-0.5 bg-gray-100 dark:bg-dark-border rounded-full">{jd.experienceLevel}</span>}
                    <span>{formatDate(jd.createdAt)}</span>
                  </div>
                  {jd.requiredSkills?.length > 0 && (
                    <div className="flex flex-wrap gap-1.5 mt-3">
                      {jd.requiredSkills.slice(0, 8).map(skill => (
                        <span key={skill} className="px-2 py-0.5 bg-purple-50 dark:bg-purple-900/20 text-purple-600 dark:text-purple-400 rounded-full text-xs">
                          {skill}
                        </span>
                      ))}
                      {jd.requiredSkills.length > 8 && (
                        <span className="px-2 py-0.5 bg-gray-100 dark:bg-dark-border text-gray-500 rounded-full text-xs">
                          +{jd.requiredSkills.length - 8} more
                        </span>
                      )}
                    </div>
                  )}
                </div>
                <div className="flex items-center gap-2 flex-shrink-0">
                  <button
                    onClick={() => setExpandedId(expandedId === jd.id ? null : jd.id)}
                    className="px-3 py-1.5 text-xs text-blue-600 dark:text-blue-400 hover:bg-blue-50 dark:hover:bg-blue-900/20 rounded-lg transition-colors"
                  >
                    {expandedId === jd.id ? 'Hide' : 'View'}
                  </button>
                  <button
                    onClick={() => handleDelete(jd.id)}
                    className="p-2 rounded-lg text-gray-400 hover:text-red-500 hover:bg-red-50 dark:hover:bg-red-900/20 transition-colors"
                  >
                    <TrashIcon className="w-4 h-4" />
                  </button>
                </div>
              </div>
              {expandedId === jd.id && (
                <div className="px-5 pb-5 border-t border-gray-100 dark:border-dark-border pt-4">
                  <p className="text-sm text-gray-600 dark:text-gray-400 whitespace-pre-wrap line-clamp-10">
                    {jd.content}
                  </p>
                </div>
              )}
            </div>
          ))}
        </div>
      )}
    </div>
  );
};

export default JobDescriptionsPage;
