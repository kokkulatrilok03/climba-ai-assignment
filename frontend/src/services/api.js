import axios from 'axios'

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api'

const apiClient = axios.create({
  baseURL: API_BASE_URL,
  timeout: 300000, // 5 minutes for large file processing
  headers: {
    'Content-Type': 'multipart/form-data',
  },
})

/**
 * Uploads a document file and gets summaries.
 * 
 * @param {File} file - The file to upload (PDF or TXT)
 * @returns {Promise} Axios response with summary data
 */
export const uploadDocument = async (file) => {
  const formData = new FormData()
  formData.append('file', file)

  try {
    const response = await apiClient.post('/upload', formData, {
      onUploadProgress: (progressEvent) => {
        // Progress tracking can be added here if needed
        const percentCompleted = Math.round(
          (progressEvent.loaded * 100) / progressEvent.total
        )
        console.log(`Upload progress: ${percentCompleted}%`)
      },
    })

    return response
  } catch (error) {
    if (error.response) {
      // Server responded with error status
      const errorMessage = error.response.data?.message || 
                          error.response.data?.error || 
                          `Server error: ${error.response.status} ${error.response.statusText}`
      throw new Error(errorMessage)
    } else if (error.request) {
      // Request made but no response
      throw new Error('No response from server. Please check your connection and ensure the backend is running.')
    } else if (error.code === 'ECONNABORTED') {
      // Timeout error
      throw new Error('Request timed out. The file may be too large or the server is taking too long to process.')
    } else {
      // Error setting up request
      throw new Error(error.message || 'An error occurred while uploading the file.')
    }
  }
}



