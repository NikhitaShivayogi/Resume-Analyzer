import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { analysisAPI } from '../services/api';
import ScoreRing from '../components/ScoreRing';
import LoadingSpinner from '../components/LoadingSpinner';
import { SparklesIcon, ArrowRightIcon } from '@heroicons/react/24/outline';

const HistoryPage = () => {
  const [analyses, setAnalyses] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    analysisAPI.getAll()
      .then(res => setAnalyses(res.data.data || []))
      .catch(() => {})
      .finally(() => setLoading(false));
  }, []);

  const getProbabilityConfig = (prob) => {
    if (prob === 'HIGH') return 'text-green-600 bg-green-100 dark:bg-green-900/30 dark:text-green-400';
    if (prob === 'MEDIUM') return 'text-yellow-600 bg-yellow-100 dark:bg-yellow-900/30 dark:text-yellow-400';
    return 'text-red-600 bg-red-100 dark:bg-red-900/30 dark:text-red-400';
  };

  const formatDate = (dateStr) => {
    return new Date(dateStr).toLocaleDateString('en-US', {
      month: 'short', day: 'numeric', year: 'numeric'
    });
  };

  if (loading) {
    return (
      <div className="flex items-center justify-center h-64">
        <LoadingSpinner size="lg" text="Loading history..." />
      </div>
    );
  }

  return (
    <div className="space-y-6 animate-fade-in">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold text-gray-900 dark:text-white">Analysis History</h1>
          <p className="text-gray-500 dark:text-dark-muted mt-1">{analyses.length} total analyses</p>
        </div>
        <Link
          to="/analyze"
          className="inline-flex items-center gap-2 px-4 py-2.5 bg-gradient-to-r from-blue-600 to-purple-600 text-white font-medium rounded-xl hover:from-blue-700 hover:to-purple-700 transition-all shadow-lg shadow-blue-500/30"
        >
          <SparklesIcon className="w-4 h-4" />
          New Analysis
        </Link>
      </div>

      {analyses.length === 0 ? (
        <div className="bg-white dark:bg-dark-card rounded-2xl border border-gray-200 dark:border-dark-border p-16 text-center">
          <SparklesIcon className="w-16 h-16 text-gray-300 dark:text-dark-border mx-auto mb-4" />
          <h3 className="text-lg font-semibold text-gray-900 dark:text-white mb-2">No analyses yet</h3>
          <p className="text-gray-500 dark:text-dark-muted mb-6">Start by uploading your resume and a job description</p>
          <Link
            to="/analyze"
            className="inline-flex items-center gap-2 px-6 py-3 bg-gradient-to-r from-blue-600 to-purple-600 text-white font-medium rounded-xl hover:from-blue-700 hover:to-purple-700 transition-all"
          >
            <SparklesIcon className="w-5 h-5" />
            Start First Analysis
          </Link>
        </div>
      ) : (
        <div className="grid gap-4">
          {analyses.map((analysis) => (
            <Link
              key={analysis.id}
              to={`/analysis/${analysis.id}`}
              className="bg-white dark:bg-dark-card rounded-2xl border border-gray-200 dark:border-dark-border p-5 hover:shadow-lg hover:border-blue-200 dark:hover:border-blue-700 transition-all duration-200 group"
            >
              <div className="flex items-center gap-4">
                <ScoreRing score={analysis.overallScore} size={70} strokeWidth={6} />

                <div className="flex-1 min-w-0">
                  <div className="flex items-start justify-between gap-2">
                    <div>
                      <h3 className="font-semibold text-gray-900 dark:text-white">
                        {analysis.jobTitle || 'Untitled Position'}
                        {analysis.companyName && (
                          <span className="text-gray-500 dark:text-dark-muted font-normal"> @ {analysis.companyName}</span>
                        )}
                      </h3>
                      <p className="text-sm text-gray-500 dark:text-dark-muted mt-0.5">{analysis.resumeFileName}</p>
                    </div>
                    <span className={`text-xs px-2.5 py-1 rounded-full font-semibold flex-shrink-0 ${getProbabilityConfig(analysis.shortlistProbability)}`}>
                      {analysis.shortlistProbability}
                    </span>
                  </div>

                  <div className="flex items-center gap-4 mt-3">
                    <div className="flex items-center gap-1.5">
                      <div className="w-2 h-2 rounded-full bg-blue-500" />
                      <span className="text-xs text-gray-500 dark:text-dark-muted">
                        Match: <span className="font-medium text-gray-700 dark:text-gray-300">{Math.round(analysis.matchPercentage)}%</span>
                      </span>
                    </div>
                    <div className="flex items-center gap-1.5">
                      <div className="w-2 h-2 rounded-full bg-cyan-500" />
                      <span className="text-xs text-gray-500 dark:text-dark-muted">
                        ATS: <span className="font-medium text-gray-700 dark:text-gray-300">{Math.round(analysis.atsScore)}</span>
                      </span>
                    </div>
                    <div className="flex items-center gap-1.5">
                      <div className="w-2 h-2 rounded-full bg-red-400" />
                      <span className="text-xs text-gray-500 dark:text-dark-muted">
                        Missing: <span className="font-medium text-gray-700 dark:text-gray-300">{analysis.missingSkills?.length || 0} skills</span>
                      </span>
                    </div>
                    <span className="text-xs text-gray-400 dark:text-dark-muted ml-auto">
                      {formatDate(analysis.createdAt)}
                    </span>
                  </div>
                </div>

                <ArrowRightIcon className="w-5 h-5 text-gray-400 group-hover:text-blue-600 dark:group-hover:text-blue-400 transition-colors flex-shrink-0" />
              </div>
            </Link>
          ))}
        </div>
      )}
    </div>
  );
};

export default HistoryPage;
