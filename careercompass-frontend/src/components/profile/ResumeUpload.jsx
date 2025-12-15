import { useState } from 'react';
import { uploadResume } from '../../api/users';
import Button from '../shared/Button';
const ResumeUpload = ({ onUploadSuccess }) => {
    const [file, setFile] = useState(null);
    const [uploading, setUploading] = useState(false);
    const [progress, setProgress] = useState(0);
    const [error, setError] = useState('');
    const [dragActive, setDragActive] = useState(false);
    const validateFile = (file) => {
        const validTypes = [
            'application/pdf',
            'application/msword',
            'application/vnd.openxmlformats-officedocument.wordprocessingml.document'
        ];

        if (!validTypes.includes(file.type)) {
            setError('Only PDF, DOC, and DOCX files are allowed');
            return false;
        }

        if (file.size > 10 * 1024 * 1024) { // 10MB
            setError('File size must be less than 10MB');
            return false;
        }

        return true;
    };
    const handleDrag = (e) => {
        e.preventDefault();
        e.stopPropagation();
        if (e.type === "dragenter" || e.type === "dragover") {
            setDragActive(true);
        } else if (e.type === "dragleave") {
            setDragActive(false);
        }
    };
    const handleDrop = (e) => {
        e.preventDefault();
        e.stopPropagation();
        setDragActive(false);

        if (e.dataTransfer.files && e.dataTransfer.files[0]) {
            handleFile(e.dataTransfer.files[0]);
        }
    };
    const handleChange = (e) => {
        if (e.target.files && e.target.files[0]) {
            handleFile(e.target.files[0]);
        }
    };
    const handleFile = (selectedFile) => {
        setError('');
        if (validateFile(selectedFile)) {
            setFile(selectedFile);
        }
    };
    const handleUpload = async () => {
        if (!file) return;

        try {
            setUploading(true);
            setError('');

            const result = await uploadResume(file, (percent) => {
                setProgress(percent);
            });

            console.log('Upload result:', result); // Debug log

            // Check if upload was successful
            if (result && result.success) {
                setFile(null);
                setProgress(0);
                // Call success callback with resume path from response
                setTimeout(() => {
                    if (onUploadSuccess) {
                        // Pass the resume path from the API response
                        const resumePath = result.data?.resumePath || result.data?.user?.resumePath;
                        onUploadSuccess(resumePath);
                    }
                }, 500);
            } else {
                setError(result?.message || 'Upload failed. Please try again.');
            }
        } catch (err) {
            console.error('Upload error:', err);
            setError(err.message || 'Failed to upload resume. Please try again.');
        } finally {
            setUploading(false);
        }
    };
    return (
        <div className="space-y-4">
            <div
                className={`border-2 border-dashed rounded-lg p-8 text-center transition-colors ${dragActive ? 'border-primary-500 bg-primary-50' : 'border-gray-300'
                    }`}
                onDragEnter={handleDrag}
                onDragLeave={handleDrag}
                onDragOver={handleDrag}
                onDrop={handleDrop}
            >
                <input
                    type="file"
                    id="resume-upload"
                    className="hidden"
                    accept=".pdf,.doc,.docx"
                    onChange={handleChange}
                    disabled={uploading}
                />

                <label htmlFor="resume-upload" className="cursor-pointer">
                    <div className="space-y-2">
                        <svg className="mx-auto h-12 w-12 text-gray-400" stroke="currentColor" fill="none" viewBox="0 0 48 48">
                            <path d="M28 8H12a4 4 0 00-4 4v20m32-12v8m0 0v8a4 4 0 01-4 4H12a4 4 0 01-4-4v-4m32-4l-3.172-3.172a4 4 0 00-5.656 0L28 28M8 32l9.172-9.172a4 4 0 015.656 0L28 28m0 0l4 4m4-24h8m-4-4v8m-12 4h.02" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" />
                        </svg>
                        <div className="text-sm text-gray-600">
                            <span className="font-medium text-primary-600 hover:text-primary-500">
                                Click to upload
                            </span> or drag and drop
                        </div>
                        <p className="text-xs text-gray-500">PDF, DOC, or DOCX up to 10MB</p>
                    </div>
                </label>
            </div>
            {file && (
                <div className="bg-gray-50 p-4 rounded-lg">
                    <div className="flex items-center justify-between mb-2">
                        <span className="text-sm font-medium text-gray-700">{file.name}</span>
                        <span className="text-xs text-gray-500">{(file.size / 1024 / 1024).toFixed(2)} MB</span>
                    </div>

                    {uploading && (
                        <div className="mb-2">
                            <div className="w-full bg-gray-200 rounded-full h-2">
                                <div
                                    className="bg-primary-600 h-2 rounded-full transition-all duration-300"
                                    style={{ width: `${progress}%` }}
                                />
                            </div>
                            <p className="text-xs text-gray-600 mt-1">{progress}% uploaded</p>
                        </div>
                    )}

                    <div className="flex gap-2">
                        <Button onClick={handleUpload} disabled={uploading} fullWidth>
                            {uploading ? 'Uploading...' : 'Upload Resume'}
                        </Button>
                        <Button variant="secondary" onClick={() => setFile(null)} disabled={uploading}>
                            Cancel
                        </Button>
                    </div>
                </div>
            )}
            {error && (
                <div className="bg-red-50 border border-red-200 text-red-700 px-4 py-3 rounded-lg text-sm">
                    {error}
                </div>
            )}
        </div>
    );
};
export default ResumeUpload;