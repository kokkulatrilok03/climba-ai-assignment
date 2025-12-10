import './SummaryDisplay.css'

const SummaryDisplay = ({ summaryData, onReset }) => {
  const { sections, finalSummary } = summaryData

  return (
    <div className="summary-display">
      <div className="summary-header">
        <h2>Document Summary</h2>
        <button onClick={onReset} className="btn-primary">
          Upload Another Document
        </button>
      </div>

      {sections && sections.length > 0 && (
        <div className="sections-container">
          <h3>Section-wise Summaries</h3>
          <div className="sections-grid">
            {sections.map((section) => (
              <div key={section.id} className="section-card">
                <div className="section-header">
                  <span className="section-number">Section {section.id}</span>
                </div>
                <div className="section-content">
                  {formatSummary(section.summary)}
                </div>
              </div>
            ))}
          </div>
        </div>
      )}

      {finalSummary && (
        <div className="final-summary-container">
          <h3>Overall Summary</h3>
          <div className="final-summary-card">
            {formatSummary(finalSummary)}
          </div>
        </div>
      )}
    </div>
  )
}

const formatSummary = (text) => {
  if (!text) return null

  // Split by newlines and format as paragraphs or lists
  const lines = text.split('\n').filter(line => line.trim())
  
  return (
    <div className="formatted-summary">
      {lines.map((line, index) => {
        const trimmedLine = line.trim()
        
        // Check if it's a bullet point
        if (trimmedLine.startsWith('-') || trimmedLine.startsWith('•') || trimmedLine.startsWith('*')) {
          return (
            <div key={index} className="summary-bullet">
              {trimmedLine}
            </div>
          )
        }
        
        // Check if it's a numbered list item
        if (/^\d+[\.\)]/.test(trimmedLine)) {
          return (
            <div key={index} className="summary-numbered">
              {trimmedLine}
            </div>
          )
        }
        
        // Regular paragraph
        return (
          <p key={index} className="summary-paragraph">
            {trimmedLine}
          </p>
        )
      })}
    </div>
  )
}

export default SummaryDisplay



