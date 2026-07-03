import React, { useState, useEffect } from 'react';
import { resumeAPI } from '../services/api';
import FileDropzone from '../components/FileDropzone';
import LoadingSpinner from '../components/LoadingSpinner';
import toast from 'react-hot-toast';
import { DocumentTextIcon, TrashIcon, CalendarIcon } from '@heroicons/react/24/outline';

const ResumesPage = () => {
  const [resumes, setResumes] = useState([]);
  const [loading, setLoading] = useState(true);
  const [file, setFile] = useState(null);
  const [uploading, setUploading] = useState(false);

  useEffect(() => {
    resumeAPI.getAll()
      .then(res => setResumes(res.data.data || []))
      .catch(() => {})
      .finally(() => setLoading(false));
  }, []);

  const handleUpload = async () => {
    if (!file) return;
    setUploading(true);
    try {
      const formData = new FormData();
      formData.append('file', file);
      const res = await resumeAPI.upload(formData);
      setResumes([res.data.data, ...resumes]);
      setFile(null);
      toast.success('Resume uploaded successfully!');
    } catch (err) {
      toast.error(err.response?.data?.message || 'Upload failed');
    } finally {
      setUploading(false);
    }
  };

  const handleDelete = async (id) => {
    if (!window.confirm('Delete this resume?')) return;
    try {
      await resumeAPI.delete(id);
      setResumes(resumes.filter(r => r.id !== id));
      toast.success('Resume deleted');
    } catch {
      toast.error('Failed to delete resume');
    }
  };

  const formatSize = (bytes) => {
    if (!bytes) return '—';
    if (bytes < 1024 * 1024) return (bytes / 1024).toFixed(1) + ' KB';
    return (bytes / (1024 * 1024)).toFixed(1) + ' MB';
  };

  const formatDate = (dateStr) => new Date(dateStr).toLocaleDateString('en-US', {
    month: 'short', day: 'numeric', year: 'numeric'
  });

  return (
    <div className="space-y-6 animate-fade-in">
      <div>
        <h1 className="text-2xl font-bold text-gray-900 dark:text-white">My Resumes</h1>
        <p className="text-gray-500 dark:text-dark-muted mt-1">Upload and manage your resumes</p>
      </div>

      {/* Upload Section */}
      <div className="bg-white dark:bg-dark-card rounded-2xl border border-gray-200 dark:border-dark-border p-6">
        <h2 className="font-semibold text-gray-900 dark:text-white mb-4">Upload New Resume</h2>
        <FileDropzone
          file={file}
          onFileSelect={setFile}
          onRemove={() => setFile(null)}
          label="Drop your resume here (PDF or DOCX)"
        />
        {file && (
          <button
            onClick={handleUpload}
            disabled={uploading}
            className="mt-4 w-full py-3 bg-blue-600 hover:bg-blue-700 text-white font-medium rounded-xl transition-colors disabled:opacity-60 flex items-center justify-center gap-2"
          >
            {uploading ? (
              <><div className="w-4 h-4 border-2 border-white/30 border-t-white rounded-full animate-spin" />Uploading & Extracting...</>
            ) : 'Upload Resume'}
          </button>
        )}
      </div>

      {/* Resumes List */}
      {loading ? (
        <div className="flex justify-center py-12">
          <LoadingSpinner size="lg" text="Loading resumes..." />
        </div>
      ) : resumes.length === 0 ? (
        <div className="bg-white dark:bg-dark-card rounded-2xl border border-gray-200 dark:border-dark-border p-12 text-center">
          <DocumentTextIcon className="w-16 h-16 text-gray-300 dark:text-dark-border mx-auto mb-4" />
          <h3 className="text-lg font-semibold text-gray-900 dark:text-white mb-2">No resumes yet</h3>
          <p className="text-gray-500 dark:text-dark-muted">Upload your first resume to get started</p>
        </div>
      ) : (
        <div className="grid gap-4">
          {resumes.map((resume) => (
            <div key={resume.id} className="bg-white dark:bg-dark-card rounded-2xl border border-gray-200 dark:border-dark-border p-5">
              <div className="flex items-start gap-4">
                <div className="w-12 h-12 bg-blue-100 dark:bg-blue-900/30 rounded-xl flex items-center justify-center flex-shrink-0">
                  <DocumentTextIcon className="w-6 h-6 text-blue-600 dark:text-blue-400" />
                </div>
                <div className="flex-1 min-w-0">
                  <h3 className="font-semibold text-gray-900 dark:text-white truncate">{resume.fileName}</h3>
                  <div className="flex items-center gap-3 mt-1 text-xs text-gray-500 dark:text-dark-muted">
                    <span>{formatSize(resume.fileSize)}</span>
                    <span>•</span>
                    <span className="flex items-center gap-1">
                      <CalendarIcon className="w-3.5 h-3.5" />
                      {formatDate(resume.createdAt)}
                    </span>
                  </div>
                  {resume.extractedSkills?.length > 0 && (
                    <div className="flex flex-wrap gap-1.5 mt-3">
                      {resume.extractedSkills.slice(0, 8).map(skill => (
                        <span key={skill} className="px-2 py-0.5 bg-blue-50 dark:bg-blue-900/20 text-blue-600 dark:text-blue-400 rounded-full text-xs">
                          {skill}
                        </span>
                      ))}
                      {resume.extractedSkills.length > 8 && (
                        <span className="px-2 py-0.5 bg-gray-100 dark:bg-dark-border text-gray-500 dark:text-dark-muted rounded-full text-xs">
                          +{resume.extractedSkills.length - 8} more
                        </span>
                      )}
                    </div>
                  )}
                  {resume.extractedTextPreview && (
                    <p className="text-xs text-gray-400 dark:text-dark-muted mt-2 line-clamp-2">
                      {resume.extractedTextPreview}
                    </p>
                  )}
                </div>
                <button
                  onClick={() => handleDelete(resume.id)}
                  className="p-2 rounded-lg text-gray-400 hover:text-red-500 hover:bg-red-50 dark:hover:bg-red-900/20 transition-colors flex-shrink-0"
                >
                  <TrashIcon className="w-5 h-5" />
                </button>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
};

export default ResumesPage;
