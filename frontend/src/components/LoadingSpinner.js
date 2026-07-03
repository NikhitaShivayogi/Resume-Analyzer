import React from 'react';

const LoadingSpinner = ({ size = 'md', text }) => {
  const sizes = {
    sm: 'w-5 h-5',
    md: 'w-8 h-8',
    lg: 'w-12 h-12',
  };

  return (
    <div className="flex flex-col items-center justify-center gap-3">
      <div className={`${sizes[size]} border-4 border-blue-200 dark:border-blue-900 border-t-blue-600 rounded-full animate-spin`} />
      {text && <p className="text-sm text-gray-500 dark:text-dark-muted animate-pulse">{text}</p>}
    </div>
  );
};

export const AnalyzingLoader = () => (
  <div className="flex flex-col items-center justify-center py-16 gap-6">
    <div className="relative">
      <div className="w-20 h-20 border-4 border-blue-200 dark:border-blue-900 border-t-blue-600 rounded-full animate-spin" />
      <div className="absolute inset-0 flex items-center justify-center">
        <span className="text-2xl">🤖</span>
      </div>
    </div>
    <div className="text-center">
      <h3 className="text-lg font-semibold text-gray-900 dark:text-white mb-2">Analyzing Your Resume</h3>
      <p className="text-sm text-gray-500 dark:text-dark-muted">AI is comparing your resume with the job description...</p>
    </div>
    <div className="flex gap-2">
      {['Extracting skills', 'Matching keywords', 'Calculating scores', 'Generating insights'].map((step, i) => (
        <div
          key={step}
          className="px-3 py-1.5 bg-blue-50 dark:bg-blue-900/20 text-blue-600 dark:text-blue-400 text-xs rounded-full animate-pulse"
          style={{ animationDelay: `${i * 0.3}s` }}
        >
          {step}
        </div>
      ))}
    </div>
  </div>
);

export default LoadingSpinner;
