import React, { useCallback } from 'react';
import { useDropzone } from 'react-dropzone';
import { DocumentArrowUpIcon, XMarkIcon } from '@heroicons/react/24/outline';

const FileDropzone = ({ onFileSelect, accept, label, file, onRemove }) => {
  const onDrop = useCallback((acceptedFiles) => {
    if (acceptedFiles.length > 0) {
      onFileSelect(acceptedFiles[0]);
    }
  }, [onFileSelect]);

  const { getRootProps, getInputProps, isDragActive } = useDropzone({
    onDrop,
    accept: accept || {
      'application/pdf': ['.pdf'],
      'application/vnd.openxmlformats-officedocument.wordprocessingml.document': ['.docx'],
      'application/msword': ['.doc'],
    },
    maxFiles: 1,
    maxSize: 10 * 1024 * 1024, // 10MB
  });

  const formatFileSize = (bytes) => {
    if (bytes < 1024) return bytes + ' B';
    if (bytes < 1024 * 1024) return (bytes / 1024).toFixed(1) + ' KB';
    return (bytes / (1024 * 1024)).toFixed(1) + ' MB';
  };

  if (file) {
    return (
      <div className="flex items-center gap-3 p-4 bg-blue-50 dark:bg-blue-900/20 border-2 border-blue-200 dark:border-blue-700 rounded-xl">
        <div className="w-10 h-10 bg-blue-100 dark:bg-blue-800 rounded-lg flex items-center justify-center flex-shrink-0">
          <DocumentArrowUpIcon className="w-5 h-5 text-blue-600 dark:text-blue-400" />
        </div>
        <div className="flex-1 min-w-0">
          <p className="text-sm font-medium text-gray-900 dark:text-white truncate">{file.name}</p>
          <p className="text-xs text-gray-500 dark:text-dark-muted">{formatFileSize(file.size)}</p>
        </div>
        <button
          onClick={onRemove}
          className="p-1.5 rounded-lg hover:bg-blue-100 dark:hover:bg-blue-800 transition-colors"
        >
          <XMarkIcon className="w-4 h-4 text-gray-500 dark:text-dark-muted" />
        </button>
      </div>
    );
  }

  return (
    <div
      {...getRootProps()}
      className={`border-2 border-dashed rounded-xl p-8 text-center cursor-pointer transition-all duration-200 ${
        isDragActive
          ? 'border-blue-500 bg-blue-50 dark:bg-blue-900/20'
          : 'border-gray-300 dark:border-dark-border hover:border-blue-400 hover:bg-gray-50 dark:hover:bg-dark-border/50'
      }`}
    >
      <input {...getInputProps()} />
      <DocumentArrowUpIcon className={`w-12 h-12 mx-auto mb-3 ${
        isDragActive ? 'text-blue-500' : 'text-gray-400 dark:text-dark-muted'
      }`} />
      <p className="text-sm font-medium text-gray-700 dark:text-dark-text">
        {isDragActive ? 'Drop your file here' : label || 'Drag & drop or click to upload'}
      </p>
      <p className="text-xs text-gray-500 dark:text-dark-muted mt-1">
        PDF, DOCX up to 10MB
      </p>
    </div>
  );
};

export default FileDropzone;
