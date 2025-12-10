import { useState, useRef } from 'react'
import { uploadDocument } from '../services/api'
import './FileUpload.css'

const FileUpload = ({ onUploadSuccess, onUploadError, onLoadingChange, loading }) => {
  const [file, setFile] = useState(null)
  const [dragActive, setDragActive] = useState(false)
  const [progress, setProgress] = useState('idle') // idle, uploading, extracting, summarizing, finalizing
  const fileInputRef = useRef(null)

  const handleDrag = (e) => {
    e.preventDefault()
    e.stopPropagation()
    if (e.type === 'dragenter' || e.type === 'dragover') {
      setDragActive(true)
    } else if (e.type === 'dragleave') {
      setDragActive(false)
    }
  }

  const handleDrop = (e) => {
    e.preventDefault()
    e.stopPropagation()
    setDragActive(false)

    if (e.dataTransfer.files && e.dataTransfer.files[0]) {
      handleFile(e.dataTransfer.files[0])
    }
  }

  const handleFileSelect = (e) => {
    if (e.target.files && e.target.files[0]) {
      handleFile(e.target.files[0])
    }
  }

  const validateFile = (file) => {
    // Check file type
    const validTypes = ['application/pdf', 'text/plain']
    const validExtensions = ['.pdf', '.txt']
    const fileName = file.name.toLowerCase()

    const isValidType = validTypes.includes(file.type) ||
      validExtensions.some(ext => fileName.endsWith(ext))

    if (!isValidType) {
      throw new Error('Invalid file type. Only PDF and TXT files are supported.')
    }

    // Check file size (25MB)
    const maxSize = 25 * 1024 * 1024
    if (file.size > maxSize) {
      throw new Error(`File size (${(file.size / 1024 / 1024).toFixed(2)}MB) exceeds maximum allowed size of 25MB.`)
    }

    if (file.size === 0) {
      throw new Error('File is empty.')
    }
  }

  const handleFile = async (selectedFile) => {
    try {
      validateFile(selectedFile)
      setFile(selectedFile)
      setProgress('uploading')
      onLoadingChange(true)

      // Simulate progress stages
      setTimeout(() => setProgress('extracting'), 500)
      setTimeout(() => setProgress('summarizing'), 1500)

      const response = await uploadDocument(selectedFile)

      setProgress('finalizing')
      setTimeout(() => {
        onUploadSuccess(response.data)
        onLoadingChange(false)
        setProgress('idle')
      }, 500)

    } catch (error) {
      onLoadingChange(false)
      setProgress('idle')
      const errorMessage = error.response?.data?.message || 
                          error.message || 
                          'Failed to upload and process document. Please try again.'
      onUploadError(errorMessage)
      setFile(null)
    }
  }

  const getProgressText = () => {
    switch (progress) {
      case 'uploading':
        return 'Uploading file...'
      case 'extracting':
        return 'Extracting text content...'
      case 'summarizing':
        return 'Generating summaries with AI...'
      case 'finalizing':
        return 'Finalizing...'
      default:
        return 'Ready to upload'
    }
  }

  return (
    <div className="file-upload">
      <div
        className={`upload-area ${dragActive ? 'drag-active' : ''} ${loading ? 'loading' : ''}`}
        onDragEnter={handleDrag}
        onDragLeave={handleDrag}
        onDragOver={handleDrag}
        onDrop={handleDrop}
        onClick={() => !loading && fileInputRef.current?.click()}
      >
        <input
          ref={fileInputRef}
          type="file"
          accept=".pdf,.txt"
          onChange={handleFileSelect}
          disabled={loading}
          style={{ display: 'none' }}
        />

        {loading ? (
          <div className="upload-loading">
            <div className="spinner"></div>
            <p className="progress-text">{getProgressText()}</p>
          </div>
        ) : (
          <div className="upload-content">
            <div className="upload-icon">📄</div>
            <h3>Drag & Drop your document here</h3>
            <p>or click to browse</p>
            <p className="upload-hint">Supports PDF and TXT files (max 25MB)</p>
            {file && (
              <div className="selected-file">
                <span>Selected: {file.name}</span>
                <span className="file-size">
                  ({(file.size / 1024 / 1024).toFixed(2)} MB)
                </span>
              </div>
            )}
          </div>
        )}
      </div>
    </div>
  )
}

export default FileUpload



