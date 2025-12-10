import { useState } from 'react'
import FileUpload from './components/FileUpload'
import SummaryDisplay from './components/SummaryDisplay'
import './App.css'

function App() {
  const [summaryData, setSummaryData] = useState(null)
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState(null)

  const handleUploadSuccess = (data) => {
    setSummaryData(data)
    setError(null)
  }

  const handleUploadError = (errorMessage) => {
    setError(errorMessage)
    setSummaryData(null)
  }

  const handleLoadingChange = (isLoading) => {
    setLoading(isLoading)
  }

  const handleReset = () => {
    setSummaryData(null)
    setError(null)
  }

  return (
    <div className="app">
      <div className="app-container">
        <header className="app-header">
          <h1>AI Document Summarizer</h1>
          <p>Upload PDF or TXT files to get intelligent summaries</p>
        </header>

        <main className="app-main">
          {!summaryData && (
            <FileUpload
              onUploadSuccess={handleUploadSuccess}
              onUploadError={handleUploadError}
              onLoadingChange={handleLoadingChange}
              loading={loading}
            />
          )}

          {error && (
            <div className="error-container">
              <div className="error-message">
                <h3>Error</h3>
                <p>{error}</p>
                <button onClick={handleReset} className="btn-secondary">
                  Try Again
                </button>
              </div>
            </div>
          )}

          {summaryData && (
            <SummaryDisplay
              summaryData={summaryData}
              onReset={handleReset}
            />
          )}
        </main>
      </div>
    </div>
  )
}

export default App



