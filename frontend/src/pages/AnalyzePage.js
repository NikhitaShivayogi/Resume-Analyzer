import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { resumeAPI, jdAPI, analysisAPI } from '../services/api';
import FileDropzone from '../components/FileDropzone';
import { AnalyzingLoader } from '../components/LoadingSpinner';
import toast from 'react-hot-toast';
import {
  DocumentTextIcon, BriefcaseIcon, SparklesIcon,
  PlusIcon, ChevronDownIcon
} from '@heroicons/react/24/outline';

const AnalyzePage = () => {
  const navigate = useNavigate();
  const [step, setStep] = useState(1);
  const [analyzing, setAnalyzing] = useState(false);

  // Resume state
  const [resumes, setResumes] = useState([]);
  const [selectedResumeId, setSelectedResumeId] = useState('');
  const [resumeFile, setResumeFile] = useState(null);
  const [uploadingResume, setUploadingResume] = useState(false);
  const [resumeMode, setResumeMode] = useState('existing'); // 'existing' | 'new'

  // JD state
  const [jds, setJds] = useState([]);
  const [selectedJdId, setSelectedJdId] = useState('');
  const [jdText, setJdText] = useState('');
  const [jdTitle, setJdTitle] = useState('');
  const [jdCompany, setJdCompany] = useState('');
  const [jdFile, setJdFile] = useState(null);
  const [jdMode, setJdMode] = useState('paste'); // 'paste' | 'upload' | 'existing'
  const [savingJd, setSavingJd] = useState(false);

  useEffect(() => {
    resumeAPI.getAll().then(res => setResumes(res.data.data || [])).catch(() => {});
    jdAPI.getAll().then(res => setJds(res.data.data || [])).catch(() => {});
  }, []);

  const handleUploadResume = async () => {
    if (!resumeFile) return;
    setUploadingResume(true);
    try {
      const formData = new FormData();
      formData.append('file', resumeFile);
      const res = await resumeAPI.upload(formData);
      const newResume = res.data.data;
      setResumes([newResume, ...resumes]);
      setSelectedResumeId(String(newResume.id));
      setResumeFile(null);
      setResumeMode('existing');
      toast.success('Resume uploaded successfully!');
    } catch (err) {
      toast.error(err.response?.data?.message || 'Upload failed');
    } finally {
      setUploadingResume(false);
    }
  };

  const handleSaveJd = async () => {
    if (jdMode === 'paste' && !jdText.trim()) {
      toast.error('Please enter job description text');
      return;
    }
    setSavingJd(true);
    try {
      let res;
      if (jdMode === 'upload' && jdFile) {
        const formData = new FormData();
        formData.append('file', jdFile);
        if (jdTitle) formData.append('jobTitle', jdTitle);
        if (jdCompany) formData.append('companyName', jdCompany);
        res = await jdAPI.upload(formData);
      } else {
        res = await jdAPI.save({ content: jdText, jobTitle: jdTitle, companyName: jdCompany });
      }
      const newJd = res.data.data;
      setJds([newJd, ...jds]);
      setSelectedJdId(String(newJd.id));
      setJdMode('existing');
      toast.success('Job description saved!');
    } catch (err) {
      toast.error(err.response?.data?.message || 'Failed to save JD');
    } finally {
      setSavingJd(false);
    }
  };

  const handleAnalyze = async () => {
    if (!selectedResumeId || !selectedJdId) {
      toast.error('Please select both a resume and a job description');
      return;
    }
    setAnalyzing(true);
    try {
      const res = await analysisAPI.analyze({
        resumeId: parseInt(selectedResumeId),
        jobDescriptionId: parseInt(selectedJdId),
      });
      toast.success('Analysis complete!');
      navigate(`/analysis/${res.data.data.id}`);
    } catch (err) {
      toast.error(err.response?.data?.message || 'Analysis failed');
      setAnalyzing(false);
    }
  };

  if (analyzing) {
    return (
      <div className="max-w-2xl mx-auto">
        <div className="bg-white dark:bg-dark-card rounded-2xl border border-gray-200 dark:border-dark-border p-8">
          <AnalyzingLoader />
        </div>
      </div>
    );
  }

  return (
    <div className="max-w-3xl mx-auto space-y-6 animate-fade-in">
      <div>
        <h1 className="text-2xl font-bold text-gray-900 dark:text-white">New Analysis</h1>
        <p className="text-gray-500 dark:text-dark-muted mt-1">Compare your resume against a job description</p>
      </div>

      {/* Step 1: Resume */}
      <div className="bg-white dark:bg-dark-card rounded-2xl border border-gray-200 dark:border-dark-border overflow-hidden">
        <div className="flex items-center gap-3 p-5 border-b border-gray-200 dark:border-dark-border">
          <div className="w-8 h-8 bg-blue-100 dark:bg-blue-900/30 rounded-lg flex items-center justify-center">
            <DocumentTextIcon className="w-5 h-5 text-blue-600 dark:text-blue-400" />
          </div>
          <div>
            <h2 className="font-semibold text-gray-900 dark:text-white">Step 1: Select Resume</h2>
            <p className="text-xs text-gray-500 dark:text-dark-muted">Choose an existing resume or upload a new one</p>
          </div>
        </div>

        <div className="p-5 space-y-4">
          {/* Mode Toggle */}
          <div className="flex gap-2">
            <button
              onClick={() => setResumeMode('existing')}
              className={`px-4 py-2 rounded-lg text-sm font-medium transition-colors ${
                resumeMode === 'existing'
                  ? 'bg-blue-600 text-white'
                  : 'bg-gray-100 dark:bg-dark-border text-gray-600 dark:text-dark-muted hover:bg-gray-200'
              }`}
            >
              Existing Resume
            </button>
            <button
              onClick={() => setResumeMode('new')}
              className={`px-4 py-2 rounded-lg text-sm font-medium transition-colors ${
                resumeMode === 'new'
                  ? 'bg-blue-600 text-white'
                  : 'bg-gray-100 dark:bg-dark-border text-gray-600 dark:text-dark-muted hover:bg-gray-200'
              }`}
            >
              Upload New
            </button>
          </div>

          {resumeMode === 'existing' ? (
            resumes.length === 0 ? (
              <div className="text-center py-6 text-gray-500 dark:text-dark-muted">
                <p className="text-sm">No resumes uploaded yet.</p>
                <button onClick={() => setResumeMode('new')} className="text-blue-600 dark:text-blue-400 text-sm hover:underline mt-1">
                  Upload your first resume
                </button>
              </div>
            ) : (
              <div className="relative">
                <select
                  value={selectedResumeId}
                  onChange={(e) => setSelectedResumeId(e.target.value)}
                  className="w-full px-4 py-3 pr-10 rounded-xl border border-gray-300 dark:border-dark-border bg-white dark:bg-dark-bg text-gray-900 dark:text-white appearance-none focus:outline-none focus:ring-2 focus:ring-blue-500"
                >
                  <option value="">Select a resume...</option>
                  {resumes.map(r => (
                    <option key={r.id} value={r.id}>
                      {r.fileName} — {r.extractedSkills?.length || 0} skills detected
                    </option>
                  ))}
                </select>
                <ChevronDownIcon className="absolute right-3 top-1/2 -translate-y-1/2 w-5 h-5 text-gray-400 pointer-events-none" />
              </div>
            )
          ) : (
            <div className="space-y-3">
              <FileDropzone
                file={resumeFile}
                onFileSelect={setResumeFile}
                onRemove={() => setResumeFile(null)}
                label="Drop your resume here (PDF or DOCX)"
              />
              {resumeFile && (
                <button
                  onClick={handleUploadResume}
                  disabled={uploadingResume}
                  className="w-full py-2.5 bg-blue-600 hover:bg-blue-700 text-white rounded-xl font-medium transition-colors disabled:opacity-60 flex items-center justify-center gap-2"
                >
                  {uploadingResume ? (
                    <><div className="w-4 h-4 border-2 border-white/30 border-t-white rounded-full animate-spin" />Uploading...</>
                  ) : (
                    <><PlusIcon className="w-4 h-4" />Upload Resume</>
                  )}
                </button>
              )}
            </div>
          )}

          {selectedResumeId && (
            <div className="flex items-center gap-2 text-sm text-green-600 dark:text-green-400">
              <span>✓</span> Resume selected
            </div>
          )}
        </div>
      </div>

      {/* Step 2: Job Description */}
      <div className="bg-white dark:bg-dark-card rounded-2xl border border-gray-200 dark:border-dark-border overflow-hidden">
        <div className="flex items-center gap-3 p-5 border-b border-gray-200 dark:border-dark-border">
          <div className="w-8 h-8 bg-purple-100 dark:bg-purple-900/30 rounded-lg flex items-center justify-center">
            <BriefcaseIcon className="w-5 h-5 text-purple-600 dark:text-purple-400" />
          </div>
          <div>
            <h2 className="font-semibold text-gray-900 dark:text-white">Step 2: Job Description</h2>
            <p className="text-xs text-gray-500 dark:text-dark-muted">Paste, upload, or select an existing JD</p>
          </div>
        </div>

        <div className="p-5 space-y-4">
          {/* Mode Toggle */}
          <div className="flex gap-2 flex-wrap">
            {['paste', 'upload', 'existing'].map(mode => (
              <button
                key={mode}
                onClick={() => setJdMode(mode)}
                className={`px-4 py-2 rounded-lg text-sm font-medium transition-colors capitalize ${
                  jdMode === mode
                    ? 'bg-purple-600 text-white'
                    : 'bg-gray-100 dark:bg-dark-border text-gray-600 dark:text-dark-muted hover:bg-gray-200'
                }`}
              >
                {mode === 'paste' ? 'Paste Text' : mode === 'upload' ? 'Upload File' : 'Existing JD'}
              </button>
            ))}
          </div>

          {/* JD Title & Company */}
          {(jdMode === 'paste' || jdMode === 'upload') && (
            <div className="grid grid-cols-2 gap-3">
              <input
                type="text"
                value={jdTitle}
                onChange={(e) => setJdTitle(e.target.value)}
                placeholder="Job Title (optional)"
                className="px-4 py-2.5 rounded-xl border border-gray-300 dark:border-dark-border bg-white dark:bg-dark-bg text-gray-900 dark:text-white focus:outline-none focus:ring-2 focus:ring-purple-500"
              />
              <input
                type="text"
                value={jdCompany}
                onChange={(e) => setJdCompany(e.target.value)}
                placeholder="Company (optional)"
                className="px-4 py-2.5 rounded-xl border border-gray-300 dark:border-dark-border bg-white dark:bg-dark-bg text-gray-900 dark:text-white focus:outline-none focus:ring-2 focus:ring-purple-500"
              />
            </div>
          )}

          {jdMode === 'paste' && (
            <textarea
              value={jdText}
              onChange={(e) => setJdText(e.target.value)}
              rows={8}
              placeholder="Paste the full job description here..."
              className="w-full px-4 py-3 rounded-xl border border-gray-300 dark:border-dark-border bg-white dark:bg-dark-bg text-gray-900 dark:text-white focus:outline-none focus:ring-2 focus:ring-purple-500 resize-none"
            />
          )}

          {jdMode === 'upload' && (
            <FileDropzone
              file={jdFile}
              onFileSelect={setJdFile}
              onRemove={() => setJdFile(null)}
              label="Drop job description file here"
            />
          )}

          {jdMode === 'existing' && (
            jds.length === 0 ? (
              <div className="text-center py-6 text-gray-500 dark:text-dark-muted">
                <p className="text-sm">No job descriptions saved yet.</p>
                <button onClick={() => setJdMode('paste')} className="text-purple-600 dark:text-purple-400 text-sm hover:underline mt-1">
                  Paste a job description
                </button>
              </div>
            ) : (
              <div className="relative">
                <select
                  value={selectedJdId}
                  onChange={(e) => setSelectedJdId(e.target.value)}
                  className="w-full px-4 py-3 pr-10 rounded-xl border border-gray-300 dark:border-dark-border bg-white dark:bg-dark-bg text-gray-900 dark:text-white appearance-none focus:outline-none focus:ring-2 focus:ring-purple-500"
                >
                  <option value="">Select a job description...</option>
                  {jds.map(jd => (
                    <option key={jd.id} value={jd.id}>
                      {jd.jobTitle || 'Untitled'} {jd.companyName ? `@ ${jd.companyName}` : ''}
                    </option>
                  ))}
                </select>
                <ChevronDownIcon className="absolute right-3 top-1/2 -translate-y-1/2 w-5 h-5 text-gray-400 pointer-events-none" />
              </div>
            )
          )}

          {(jdMode === 'paste' || jdMode === 'upload') && (
            <button
              onClick={handleSaveJd}
              disabled={savingJd}
              className="w-full py-2.5 bg-purple-600 hover:bg-purple-700 text-white rounded-xl font-medium transition-colors disabled:opacity-60 flex items-center justify-center gap-2"
            >
              {savingJd ? (
                <><div className="w-4 h-4 border-2 border-white/30 border-t-white rounded-full animate-spin" />Saving...</>
              ) : (
                <><PlusIcon className="w-4 h-4" />Save Job Description</>
              )}
            </button>
          )}

          {selectedJdId && (
            <div className="flex items-center gap-2 text-sm text-green-600 dark:text-green-400">
              <span>✓</span> Job description selected
            </div>
          )}
        </div>
      </div>

      {/* Analyze Button */}
      <button
        onClick={handleAnalyze}
        disabled={!selectedResumeId || !selectedJdId}
        className="w-full py-4 bg-gradient-to-r from-blue-600 to-purple-600 hover:from-blue-700 hover:to-purple-700 text-white font-bold text-lg rounded-2xl transition-all shadow-xl shadow-blue-500/30 disabled:opacity-50 disabled:cursor-not-allowed flex items-center justify-center gap-3"
      >
        <SparklesIcon className="w-6 h-6" />
        Analyze Resume
      </button>
    </div>
  );
};

export default AnalyzePage;
