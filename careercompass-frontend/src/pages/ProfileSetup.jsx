import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { uploadResume } from '../api/users';
import axios from '../api/axios';
import Button from '../components/shared/Button';
import Input from '../components/shared/Input';
import { CheckCircleIcon } from '@heroicons/react/24/solid';

const ProfileSetup = () => {
    const [currentStep, setCurrentStep] = useState(1);
    const [formData, setFormData] = useState({
        skills: '',
        experience: 0
    });
    const [resumeFile, setResumeFile] = useState(null);
    const [uploading, setUploading] = useState(false);
    const [error, setError] = useState('');
    const { updateUser } = useAuth();
    const navigate = useNavigate();

    const handleInputChange = (e) => {
        setFormData({
            ...formData,
            [e.target.name]: e.target.value
        });
    };

    const handleNext = () => {
        if (currentStep < 3) {
            setCurrentStep(currentStep + 1);
        }
    };

    const handleBack = () => {
        if (currentStep > 1) {
            setCurrentStep(currentStep - 1);
        }
    };

    const handleSkip = () => {
        if (currentStep === 3) {
            completeSetup();
        } else {
            handleNext();
        }
    };

    const handleResumeChange = (e) => {
        const file = e.target.files[0];
        if (file) {
            setResumeFile(file);
        }
    };

    const handleResumeUpload = async () => {
        if (!resumeFile) {
            handleSkip();
            return;
        }

        try {
            setUploading(true);
            setError('');

            // Upload resume first
            await uploadResume(resumeFile);

            // Then complete profile setup and refresh user context
            await completeSetup();
        } catch (err) {
            setError(err.message || 'Failed to upload resume');
            setUploading(false);
        }
    };

    const completeSetup = async () => {
        try {
            // Save skills and experience
            await axios.put('/users/me/complete-profile', {
                skills: formData.skills,
                experience: formData.experience
            });

            // Fetch fresh user data with resume and extracted skills
            const userResponse = await axios.get('/users/me');

            // Update user context with ALL the fresh data
            if (updateUser && userResponse.data.success) {
                updateUser(userResponse.data.data);
            }

            // Redirect to dashboard
            navigate('/dashboard');
        } catch (err) {
            setError(err.message || 'Failed to complete profile setup');
            setUploading(false);
        }
    };

    return (
        <div className="min-h-screen bg-gradient-to-br from-primary-50 to-blue-50 flex items-center justify-center py-12 px-4 sm:px-6 lg:px-8">
            <div className="max-w-2xl w-full">
                {/* Header */}
                <div className="text-center mb-8">
                    <h1 className="text-4xl font-bold text-gray-900 mb-2">
                        Complete Your Profile
                    </h1>
                    <p className="text-gray-600">
                        Help us personalize your job recommendations
                    </p>
                </div>

                {/* Step Indicator */}
                <div className="flex items-center justify-center mb-8">
                    {[1, 2, 3].map((step) => (
                        <div key={step} className="flex items-center">
                            <div className={`flex items-center justify-center w-10 h-10 rounded-full border-2 ${currentStep >= step
                                ? 'bg-primary-600 border-primary-600 text-white'
                                : 'bg-white border-gray-300 text-gray-500'
                                }`}>
                                {currentStep > step ? (
                                    <CheckCircleIcon className="w-6 h-6" />
                                ) : (
                                    <span className="font-semibold">{step}</span>
                                )}
                            </div>
                            {step < 3 && (
                                <div className={`w-24 h-1 mx-2 ${currentStep > step ? 'bg-primary-600' : 'bg-gray-300'
                                    }`} />
                            )}
                        </div>
                    ))}
                </div>

                {/* Step Labels */}
                <div className="flex justify-center gap-8 mb-8">
                    <span className={`text-sm ${currentStep === 1 ? 'text-primary-600 font-semibold' : 'text-gray-500'}`}>
                        Skills
                    </span>
                    <span className={`text-sm ${currentStep === 2 ? 'text-primary-600 font-semibold' : 'text-gray-500'}`}>
                        Experience
                    </span>
                    <span className={`text-sm ${currentStep === 3 ? 'text-primary-600 font-semibold' : 'text-gray-500'}`}>
                        Resume
                    </span>
                </div>

                {/* Error Display */}
                {error && (
                    <div className="bg-red-50 border border-red-200 text-red-700 px-4 py-3 rounded-lg mb-6">
                        {error}
                    </div>
                )}

                {/* Form Card */}
                <div className="bg-white rounded-lg shadow-lg p-8">
                    {/* Step 1: Skills */}
                    {currentStep === 1 && (
                        <div>
                            <h2 className="text-2xl font-bold text-gray-900 mb-4">
                                What are your technical skills?
                            </h2>
                            <p className="text-gray-600 mb-6">
                                Enter the technologies and tools you're proficient in
                            </p>
                            <Input
                                label="Skills"
                                type="text"
                                name="skills"
                                value={formData.skills}
                                onChange={handleInputChange}
                                placeholder="e.g. React, Node.js, Python, PostgreSQL"
                            />
                            <p className="text-sm text-gray-500 mt-2">
                                💡 Separate multiple skills with commas
                            </p>
                        </div>
                    )}

                    {/* Step 2: Experience */}
                    {currentStep === 2 && (
                        <div>
                            <h2 className="text-2xl font-bold text-gray-900 mb-4">
                                How many years of experience do you have?
                            </h2>
                            <p className="text-gray-600 mb-6">
                                This helps us recommend jobs at the right level
                            </p>
                            <Input
                                label="Years of Experience"
                                type="number"
                                name="experience"
                                value={formData.experience}
                                onChange={handleInputChange}
                                placeholder="0"
                                min="0"
                                max="50"
                            />
                        </div>
                    )}

                    {/* Step 3: Resume */}
                    {currentStep === 3 && (
                        <div>
                            <h2 className="text-2xl font-bold text-gray-900 mb-4">
                                Upload your resume
                            </h2>
                            <p className="text-gray-600 mb-6">
                                Our AI will extract your skills and experience automatically
                            </p>
                            <div className="border-2 border-dashed border-gray-300 rounded-lg p-8 text-center">
                                <input
                                    type="file"
                                    accept=".pdf,.doc,.docx"
                                    onChange={handleResumeChange}
                                    className="hidden"
                                    id="resume-upload"
                                />
                                <label
                                    htmlFor="resume-upload"
                                    className="cursor-pointer flex flex-col items-center"
                                >
                                    <svg
                                        className="w-12 h-12 text-gray-400 mb-4"
                                        fill="none"
                                        stroke="currentColor"
                                        viewBox="0 0 24 24"
                                    >
                                        <path
                                            strokeLinecap="round"
                                            strokeLinejoin="round"
                                            strokeWidth={2}
                                            d="M7 16a4 4 0 01-.88-7.903A5 5 0 1115.9 6L16 6a5 5 0 011 9.9M15 13l-3-3m0 0l-3 3m3-3v12"
                                        />
                                    </svg>
                                    <span className="text-primary-600 font-medium">
                                        Click to upload resume
                                    </span>
                                    <span className="text-sm text-gray-500 mt-1">
                                        PDF or DOCX (Max 10MB)
                                    </span>
                                </label>
                                {resumeFile && (
                                    <p className="mt-4 text-sm text-green-600 font-medium">
                                        ✓ {resumeFile.name}
                                    </p>
                                )}
                            </div>
                        </div>
                    )}

                    {/* Navigation Buttons */}
                    <div className="flex justify-between mt-8">
                        <div>
                            {currentStep > 1 && (
                                <button
                                    onClick={handleBack}
                                    className="text-gray-600 hover:text-gray-900 font-medium"
                                >
                                    ← Back
                                </button>
                            )}
                        </div>
                        <div className="flex gap-3">
                            <button
                                onClick={handleSkip}
                                className="text-gray-600 hover:text-gray-900 font-medium"
                                disabled={uploading}
                            >
                                Skip for now
                            </button>
                            {currentStep < 3 ? (
                                <Button onClick={handleNext}>
                                    Next Step →
                                </Button>
                            ) : (
                                <Button onClick={handleResumeUpload} disabled={uploading}>
                                    {uploading ? 'Uploading...' : 'Complete Setup'}
                                </Button>
                            )}
                        </div>
                    </div>
                </div>
            </div>
        </div>
    );
};

export default ProfileSetup;
