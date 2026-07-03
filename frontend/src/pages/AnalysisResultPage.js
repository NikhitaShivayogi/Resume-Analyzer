import React, { useState, useEffect } from 'react';
import { useParams, Link } from 'react-router-dom';
import { analysisAPI } from '../services/api';
import ScoreRing from '../components/ScoreRing';
import LoadingSpinner from '../components/LoadingSpinner';
import { Radar } from 'react-chartjs-2';
import {
  Chart as ChartJS, RadialLinearScale, PointElement,
  LineElement, Filler, Tooltip, Legend
} from 'chart.js';
import {
  CheckCircleIcon, XCircleIcon, LightBulbIcon,
  AcademicCapIcon, ShieldCheckIcon, ArrowLeftIcon,
  BookOpenIcon, WrenchScrewdriverIcon
} from '@heroicons/react/24/outline';

ChartJS.register(RadialLinearScale, PointElement, LineElement, Filler, Tooltip, Legend);

const AnalysisResultPage = () => {
  const { id } = useParams();
  const [result, setResult] = useState(null);
  const [loading, setLoading] = useState(true);
  const [activeTab, setActiveTab] = useState('overview');

  useEffect(() => {
    analysisAPI.getById(id)
      .then(res => setResult(res.data.data))
      .catch(() => {})
      .finally(() => setLoading(false));
  }, [id]);

  if (loading) {
    return (
      <div className="flex items-center justify-center h-64">
        <LoadingSpinner size="lg" text="Loading analysis..." />
      </div>
    );
  }

  if (!result) {
    return (
      <div className="text-center py-16">
        <p className="text-gray-500 dark:text-dark-muted">Analysis not found</p>
        <Link to="/history" className="text-blue-600 dark:text-blue-400 hover:underline mt-2 block">
          Back to History
        </Link>
      </div>
    );
  }

  const getProbabilityConfig = (prob) => {
    if (prob === 'HIGH') return { color: 'text-green-600 dark:text-green-400', bg: 'bg-green-100 dark:bg-green-900/30', emoji: '🎯', label: 'High Chance' };
    if (prob === 'MEDIUM') return { color: 'text-yellow-600 dark:text-yellow-400', bg: 'bg-yellow-100 dark:bg-yellow-900/30', emoji: '📈', label: 'Medium Chance' };
    return { color: 'text-red-600 dark:text-red-400', bg: 'bg-red-100 dark:bg-red-900/30', emoji: '💪', label: 'Keep Improving' };
  };

  const probConfig = getProbabilityConfig(result.shortlistProbability);

  const radarData = {
    labels: ['Keyword Match', 'Skills', 'Experience', 'Structure', 'ATS', 'Grammar'],
    datasets: [{
      label: 'Your Score',
      data: [
        result.sectionScores?.keywordMatch || 0,
        result.sectionScores?.skillsSection || 0,
        result.sectionScores?.experience || 0,
        result.sectionScores?.structure || 0,
        result.sectionScores?.atsCompatibility || 0,
        result.sectionScores?.grammar || 0,
      ],
      backgroundColor: 'rgba(59, 130, 246, 0.2)',
      borderColor: 'rgba(59, 130, 246, 0.8)',
      pointBackgroundColor: 'rgba(59, 130, 246, 1)',
    }],
  };

  const tabs = [
    { id: 'overview', label: 'Overview' },
    { id: 'skills', label: 'Skills' },
    { id: 'improvements', label: 'Improvements' },
    { id: 'learning', label: 'Learning' },
    { id: 'ats', label: 'ATS' },
  ];

  return (
    <div className="max-w-5xl mx-auto space-y-6 animate-fade-in">
      {/* Header */}
      <div className="flex items-center gap-4">
        <Link to="/history" className="p-2 rounded-xl hover:bg-gray-100 dark:hover:bg-dark-border transition-colors">
          <ArrowLeftIcon className="w-5 h-5" />
        </Link>
        <div>
          <h1 className="text-2xl font-bold text-gray-900 dark:text-white">
            {result.jobTitle || 'Analysis Result'}
          </h1>
          <p className="text-gray-500 dark:text-dark-muted text-sm">
            {result.companyName && `${result.companyName} • `}
            {result.resumeFileName}
          </p>
        </div>
      </div>

      {/* Readiness Banner */}
      <div className={`${probConfig.bg} rounded-2xl p-5 border border-current/10`}>
        <div className="flex items-start gap-4">
          <span className="text-3xl">{probConfig.emoji}</span>
          <div>
            <div className="flex items-center gap-2 mb-1">
              <span className={`font-bold text-lg ${probConfig.color}`}>{probConfig.label}</span>
              <span className={`px-2 py-0.5 rounded-full text-xs font-semibold ${probConfig.bg} ${probConfig.color} border border-current/20`}>
                {result.shortlistProbability}
              </span>
            </div>
            <p className="text-gray-700 dark:text-gray-300 text-sm">{result.readinessMessage}</p>
          </div>
        </div>
      </div>

      {/* Score Cards */}
      <div className="grid grid-cols-3 gap-4">
        <div className="bg-white dark:bg-dark-card rounded-2xl p-6 border border-gray-200 dark:border-dark-border flex flex-col items-center">
          <ScoreRing score={result.overallScore} size={100} strokeWidth={8} />
          <p className="text-sm font-medium text-gray-600 dark:text-dark-muted mt-3">Overall Score</p>
        </div>
        <div className="bg-white dark:bg-dark-card rounded-2xl p-6 border border-gray-200 dark:border-dark-border flex flex-col items-center">
          <ScoreRing score={result.matchPercentage} size={100} strokeWidth={8} color="#8b5cf6" />
          <p className="text-sm font-medium text-gray-600 dark:text-dark-muted mt-3">Match %</p>
        </div>
        <div className="bg-white dark:bg-dark-card rounded-2xl p-6 border border-gray-200 dark:border-dark-border flex flex-col items-center">
          <ScoreRing score={result.atsScore} size={100} strokeWidth={8} color="#06b6d4" />
          <p className="text-sm font-medium text-gray-600 dark:text-dark-muted mt-3">ATS Score</p>
        </div>
      </div>

      {/* Tabs */}
      <div className="bg-white dark:bg-dark-card rounded-2xl border border-gray-200 dark:border-dark-border overflow-hidden">
        <div className="flex border-b border-gray-200 dark:border-dark-border overflow-x-auto">
          {tabs.map(tab => (
            <button
              key={tab.id}
              onClick={() => setActiveTab(tab.id)}
              className={`px-5 py-3.5 text-sm font-medium whitespace-nowrap transition-colors ${
                activeTab === tab.id
                  ? 'text-blue-600 dark:text-blue-400 border-b-2 border-blue-600 dark:border-blue-400'
                  : 'text-gray-500 dark:text-dark-muted hover:text-gray-700 dark:hover:text-white'
              }`}
            >
              {tab.label}
            </button>
          ))}
        </div>

        <div className="p-6">
          {/* Overview Tab */}
          {activeTab === 'overview' && (
            <div className="grid lg:grid-cols-2 gap-6">
              {/* Radar Chart */}
              <div>
                <h3 className="font-semibold text-gray-900 dark:text-white mb-4">Score Breakdown</h3>
                <Radar data={radarData} options={{
                  scales: { r: { beginAtZero: true, max: 100 } },
                  plugins: { legend: { display: false } },
                }} />
              </div>

              {/* Section Scores */}
              <div>
                <h3 className="font-semibold text-gray-900 dark:text-white mb-4">Section Scores</h3>
                <div className="space-y-3">
                  {[
                    { label: 'Keyword Match', score: result.sectionScores?.keywordMatch, weight: '30pts', color: 'bg-blue-500' },
                    { label: 'Skills Section', score: result.sectionScores?.skillsSection, weight: '15pts', color: 'bg-purple-500' },
                    { label: 'Experience/Projects', score: result.sectionScores?.experience, weight: '20pts', color: 'bg-indigo-500' },
                    { label: 'Resume Structure', score: result.sectionScores?.structure, weight: '15pts', color: 'bg-cyan-500' },
                    { label: 'ATS Compatibility', score: result.sectionScores?.atsCompatibility, weight: '10pts', color: 'bg-teal-500' },
                    { label: 'Grammar/Readability', score: result.sectionScores?.grammar, weight: '10pts', color: 'bg-green-500' },
                  ].map(item => (
                    <div key={item.label}>
                      <div className="flex justify-between text-sm mb-1">
                        <span className="text-gray-700 dark:text-dark-text">{item.label}</span>
                        <span className="text-gray-500 dark:text-dark-muted">{Math.round(item.score || 0)}/100 <span className="text-xs">({item.weight})</span></span>
                      </div>
                      <div className="h-2 bg-gray-100 dark:bg-dark-border rounded-full overflow-hidden">
                        <div
                          className={`h-full ${item.color} rounded-full transition-all duration-1000`}
                          style={{ width: `${item.score || 0}%` }}
                        />
                      </div>
                    </div>
                  ))}
                </div>
              </div>
            </div>
          )}

          {/* Skills Tab */}
          {activeTab === 'skills' && (
            <div className="grid md:grid-cols-2 gap-6">
              <div>
                <div className="flex items-center gap-2 mb-4">
                  <CheckCircleIcon className="w-5 h-5 text-green-500" />
                  <h3 className="font-semibold text-gray-900 dark:text-white">
                    Matched Skills ({result.matchedSkills?.length || 0})
                  </h3>
                </div>
                {result.matchedSkills?.length > 0 ? (
                  <div className="flex flex-wrap gap-2">
                    {result.matchedSkills.map(skill => (
                      <span key={skill} className="px-3 py-1.5 bg-green-100 dark:bg-green-900/30 text-green-700 dark:text-green-400 rounded-full text-sm font-medium">
                        ✓ {skill}
                      </span>
                    ))}
                  </div>
                ) : (
                  <p className="text-gray-500 dark:text-dark-muted text-sm">No matched skills found</p>
                )}
              </div>

              <div>
                <div className="flex items-center gap-2 mb-4">
                  <XCircleIcon className="w-5 h-5 text-red-500" />
                  <h3 className="font-semibold text-gray-900 dark:text-white">
                    Missing Skills ({result.missingSkills?.length || 0})
                  </h3>
                </div>
                {result.missingSkills?.length > 0 ? (
                  <div className="flex flex-wrap gap-2">
                    {result.missingSkills.map(skill => (
                      <span key={skill} className="px-3 py-1.5 bg-red-100 dark:bg-red-900/30 text-red-700 dark:text-red-400 rounded-full text-sm font-medium">
                        ✗ {skill}
                      </span>
                    ))}
                  </div>
                ) : (
                  <p className="text-green-600 dark:text-green-400 text-sm font-medium">🎉 You have all required skills!</p>
                )}
              </div>

              {/* Strengths */}
              {result.strengths?.length > 0 && (
                <div className="md:col-span-2">
                  <div className="flex items-center gap-2 mb-4">
                    <LightBulbIcon className="w-5 h-5 text-yellow-500" />
                    <h3 className="font-semibold text-gray-900 dark:text-white">Your Strengths</h3>
                  </div>
                  <div className="space-y-2">
                    {result.strengths.map((strength, i) => (
                      <div key={i} className="flex items-start gap-3 p-3 bg-yellow-50 dark:bg-yellow-900/10 rounded-xl">
                        <span className="text-yellow-500 mt-0.5">⭐</span>
                        <p className="text-sm text-gray-700 dark:text-gray-300">{strength}</p>
                      </div>
                    ))}
                  </div>
                </div>
              )}
            </div>
          )}

          {/* Improvements Tab */}
          {activeTab === 'improvements' && (
            <div>
              <div className="flex items-center gap-2 mb-4">
                <WrenchScrewdriverIcon className="w-5 h-5 text-blue-500" />
                <h3 className="font-semibold text-gray-900 dark:text-white">Improvement Suggestions</h3>
              </div>
              {result.improvementSuggestions?.length > 0 ? (
                <div className="space-y-3">
                  {result.improvementSuggestions.map((suggestion, i) => (
                    <div key={i} className="flex items-start gap-3 p-4 bg-blue-50 dark:bg-blue-900/10 rounded-xl border border-blue-100 dark:border-blue-900/30">
                      <span className="w-6 h-6 bg-blue-600 text-white rounded-full flex items-center justify-center text-xs font-bold flex-shrink-0 mt-0.5">
                        {i + 1}
                      </span>
                      <p className="text-sm text-gray-700 dark:text-gray-300">{suggestion}</p>
                    </div>
                  ))}
                </div>
              ) : (
                <p className="text-gray-500 dark:text-dark-muted text-sm">No specific improvements needed. Great job!</p>
              )}
            </div>
          )}

          {/* Learning Tab */}
          {activeTab === 'learning' && (
            <div>
              <div className="flex items-center gap-2 mb-4">
                <AcademicCapIcon className="w-5 h-5 text-purple-500" />
                <h3 className="font-semibold text-gray-900 dark:text-white">Learning Recommendations</h3>
              </div>
              {result.learningRecommendations?.length > 0 ? (
                <div className="space-y-3">
                  {result.learningRecommendations.map((rec, i) => (
                    <div key={i} className="flex items-start gap-3 p-4 bg-purple-50 dark:bg-purple-900/10 rounded-xl border border-purple-100 dark:border-purple-900/30">
                      <BookOpenIcon className="w-5 h-5 text-purple-500 flex-shrink-0 mt-0.5" />
                      <p className="text-sm text-gray-700 dark:text-gray-300">{rec}</p>
                    </div>
                  ))}
                </div>
              ) : (
                <p className="text-gray-500 dark:text-dark-muted text-sm">No learning recommendations at this time.</p>
              )}
            </div>
          )}

          {/* ATS Tab */}
          {activeTab === 'ats' && (
            <div>
              <div className="flex items-center gap-2 mb-2">
                <ShieldCheckIcon className="w-5 h-5 text-cyan-500" />
                <h3 className="font-semibold text-gray-900 dark:text-white">ATS Optimization</h3>
              </div>
              <div className="flex items-center gap-3 mb-5">
                <div className="text-3xl font-bold text-cyan-600 dark:text-cyan-400">{Math.round(result.atsScore)}</div>
                <div>
                  <div className="text-sm text-gray-500 dark:text-dark-muted">ATS Score</div>
                  <div className="h-2 w-32 bg-gray-100 dark:bg-dark-border rounded-full mt-1">
                    <div className="h-full bg-cyan-500 rounded-full" style={{ width: `${result.atsScore}%` }} />
                  </div>
                </div>
              </div>
              {result.atsSuggestions?.length > 0 ? (
                <div className="space-y-3">
                  {result.atsSuggestions.map((suggestion, i) => (
                    <div key={i} className="flex items-start gap-3 p-4 bg-cyan-50 dark:bg-cyan-900/10 rounded-xl border border-cyan-100 dark:border-cyan-900/30">
                      <span className="text-cyan-500 mt-0.5">→</span>
                      <p className="text-sm text-gray-700 dark:text-gray-300">{suggestion}</p>
                    </div>
                  ))}
                </div>
              ) : (
                <p className="text-gray-500 dark:text-dark-muted text-sm">Your resume is well-optimized for ATS!</p>
              )}
            </div>
          )}
        </div>
      </div>

      {/* Actions */}
      <div className="flex gap-3">
        <Link
          to="/analyze"
          className="flex-1 py-3 bg-gradient-to-r from-blue-600 to-purple-600 text-white font-medium rounded-xl text-center hover:from-blue-700 hover:to-purple-700 transition-all"
        >
          New Analysis
        </Link>
        <Link
          to="/history"
          className="flex-1 py-3 bg-gray-100 dark:bg-dark-border text-gray-700 dark:text-dark-text font-medium rounded-xl text-center hover:bg-gray-200 dark:hover:bg-gray-600 transition-colors"
        >
          View History
        </Link>
      </div>
    </div>
  );
};

export default AnalysisResultPage;
