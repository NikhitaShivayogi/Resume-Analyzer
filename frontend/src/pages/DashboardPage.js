import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { analysisAPI } from '../services/api';
import { useAuth } from '../context/AuthContext';
import ScoreRing from '../components/ScoreRing';
import LoadingSpinner from '../components/LoadingSpinner';
import {
  DocumentTextIcon, BriefcaseIcon, ChartBarIcon,
  SparklesIcon, ArrowRightIcon, TrophyIcon
} from '@heroicons/react/24/outline';
import { Bar } from 'react-chartjs-2';
import { Chart as ChartJS, CategoryScale, LinearScale, BarElement, Title, Tooltip, Legend } from 'chart.js';

ChartJS.register(CategoryScale, LinearScale, BarElement, Title, Tooltip, Legend);

const DashboardPage = () => {
  const { user } = useAuth();
  const [stats, setStats] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    analysisAPI.getDashboard()
      .then(res => setStats(res.data.data))
      .catch(() => {})
      .finally(() => setLoading(false));
  }, []);

  const getProbabilityColor = (prob) => {
    if (prob === 'HIGH') return 'text-green-600 bg-green-100 dark:bg-green-900/30 dark:text-green-400';
    if (prob === 'MEDIUM') return 'text-yellow-600 bg-yellow-100 dark:bg-yellow-900/30 dark:text-yellow-400';
    return 'text-red-600 bg-red-100 dark:bg-red-900/30 dark:text-red-400';
  };

  const chartData = stats?.recentAnalyses?.length > 0 ? {
    labels: stats.recentAnalyses.map((a, i) => a.jobTitle || `Analysis ${i + 1}`).reverse(),
    datasets: [
      {
        label: 'Overall Score',
        data: stats.recentAnalyses.map(a => a.overallScore).reverse(),
        backgroundColor: 'rgba(59, 130, 246, 0.8)',
        borderRadius: 8,
      },
      {
        label: 'Match %',
        data: stats.recentAnalyses.map(a => a.matchPercentage).reverse(),
        backgroundColor: 'rgba(139, 92, 246, 0.8)',
        borderRadius: 8,
      },
    ],
  } : null;

  if (loading) {
    return (
      <div className="flex items-center justify-center h-64">
        <LoadingSpinner size="lg" text="Loading dashboard..." />
      </div>
    );
  }

  return (
    <div className="space-y-6 animate-fade-in">
      {/* Header */}
      <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
        <div>
          <h1 className="text-2xl font-bold text-gray-900 dark:text-white">Dashboard</h1>
          <p className="text-gray-500 dark:text-dark-muted mt-1">
            {user?.preferredJobRole ? `Targeting: ${user.preferredJobRole}` : 'Track your job application progress'}
          </p>
        </div>
        <Link
          to="/analyze"
          className="inline-flex items-center gap-2 px-5 py-2.5 bg-gradient-to-r from-blue-600 to-purple-600 text-white font-medium rounded-xl hover:from-blue-700 hover:to-purple-700 transition-all shadow-lg shadow-blue-500/30"
        >
          <SparklesIcon className="w-5 h-5" />
          New Analysis
        </Link>
      </div>

      {/* Stats Cards */}
      <div className="grid grid-cols-2 lg:grid-cols-4 gap-4">
        {[
          { label: 'Total Analyses', value: stats?.totalAnalyses || 0, icon: ChartBarIcon, color: 'blue' },
          { label: 'Resumes', value: stats?.totalResumes || 0, icon: DocumentTextIcon, color: 'purple' },
          { label: 'Job Descriptions', value: stats?.totalJobDescriptions || 0, icon: BriefcaseIcon, color: 'indigo' },
          { label: 'Avg Score', value: stats?.averageScore ? `${stats.averageScore}` : '—', icon: TrophyIcon, color: 'green' },
        ].map((stat) => (
          <div key={stat.label} className="bg-white dark:bg-dark-card rounded-2xl p-5 border border-gray-200 dark:border-dark-border card-hover">
            <div className={`w-10 h-10 rounded-xl flex items-center justify-center mb-3 ${
              stat.color === 'blue' ? 'bg-blue-100 dark:bg-blue-900/30' :
              stat.color === 'purple' ? 'bg-purple-100 dark:bg-purple-900/30' :
              stat.color === 'indigo' ? 'bg-indigo-100 dark:bg-indigo-900/30' :
              'bg-green-100 dark:bg-green-900/30'
            }`}>
              <stat.icon className={`w-5 h-5 ${
                stat.color === 'blue' ? 'text-blue-600 dark:text-blue-400' :
                stat.color === 'purple' ? 'text-purple-600 dark:text-purple-400' :
                stat.color === 'indigo' ? 'text-indigo-600 dark:text-indigo-400' :
                'text-green-600 dark:text-green-400'
              }`} />
            </div>
            <p className="text-2xl font-bold text-gray-900 dark:text-white">{stat.value}</p>
            <p className="text-sm text-gray-500 dark:text-dark-muted mt-0.5">{stat.label}</p>
          </div>
        ))}
      </div>

      <div className="grid lg:grid-cols-3 gap-6">
        {/* Chart */}
        {chartData && (
          <div className="lg:col-span-2 bg-white dark:bg-dark-card rounded-2xl p-6 border border-gray-200 dark:border-dark-border">
            <h2 className="text-lg font-semibold text-gray-900 dark:text-white mb-4">Score Trends</h2>
            <Bar
              data={chartData}
              options={{
                responsive: true,
                plugins: { legend: { position: 'top' } },
                scales: {
                  y: { beginAtZero: true, max: 100 },
                },
              }}
            />
          </div>
        )}

        {/* Recent Analyses */}
        <div className="bg-white dark:bg-dark-card rounded-2xl p-6 border border-gray-200 dark:border-dark-border">
          <div className="flex items-center justify-between mb-4">
            <h2 className="text-lg font-semibold text-gray-900 dark:text-white">Recent Analyses</h2>
            <Link to="/history" className="text-sm text-blue-600 dark:text-blue-400 hover:underline flex items-center gap-1">
              View all <ArrowRightIcon className="w-3.5 h-3.5" />
            </Link>
          </div>

          {!stats?.recentAnalyses?.length ? (
            <div className="text-center py-8">
              <SparklesIcon className="w-12 h-12 text-gray-300 dark:text-dark-border mx-auto mb-3" />
              <p className="text-sm text-gray-500 dark:text-dark-muted">No analyses yet</p>
              <Link to="/analyze" className="text-sm text-blue-600 dark:text-blue-400 hover:underline mt-1 block">
                Start your first analysis
              </Link>
            </div>
          ) : (
            <div className="space-y-3">
              {stats.recentAnalyses.map((analysis) => (
                <Link
                  key={analysis.id}
                  to={`/analysis/${analysis.id}`}
                  className="flex items-center gap-3 p-3 rounded-xl hover:bg-gray-50 dark:hover:bg-dark-border transition-colors"
                >
                  <ScoreRing score={analysis.overallScore} size={50} strokeWidth={5} />
                  <div className="flex-1 min-w-0">
                    <p className="text-sm font-medium text-gray-900 dark:text-white truncate">
                      {analysis.jobTitle || 'Untitled Job'}
                    </p>
                    <p className="text-xs text-gray-500 dark:text-dark-muted truncate">
                      {analysis.resumeFileName}
                    </p>
                  </div>
                  <span className={`text-xs px-2 py-1 rounded-full font-medium ${getProbabilityColor(analysis.shortlistProbability)}`}>
                    {analysis.shortlistProbability}
                  </span>
                </Link>
              ))}
            </div>
          )}
        </div>
      </div>

      {/* Quick Actions */}
      {!stats?.totalAnalyses && (
        <div className="bg-gradient-to-r from-blue-600 to-purple-700 rounded-2xl p-6 text-white">
          <h2 className="text-xl font-bold mb-2">Get Started 🚀</h2>
          <p className="text-blue-100 mb-4">Upload your resume and paste a job description to get your first AI-powered analysis.</p>
          <div className="flex flex-wrap gap-3">
            <Link to="/resumes" className="px-4 py-2 bg-white/20 hover:bg-white/30 rounded-xl text-sm font-medium transition-colors">
              Upload Resume
            </Link>
            <Link to="/analyze" className="px-4 py-2 bg-white text-blue-600 hover:bg-blue-50 rounded-xl text-sm font-medium transition-colors">
              Start Analysis
            </Link>
          </div>
        </div>
      )}
    </div>
  );
};

export default DashboardPage;
