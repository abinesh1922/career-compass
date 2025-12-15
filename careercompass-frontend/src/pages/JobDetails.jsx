import { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { getJobById } from '../api/jobs';
import { analyzeJobMatch } from '../api/skillAnalysis';
import { MapPinIcon, CurrencyDollarIcon, BriefcaseIcon, ArrowLeftIcon } from '@heroicons/react/24/outline';
import Loading from '../components/shared/Loading';
import Button from '../components/shared/Button';
import SkillGapModal from '../components/jobs/SkillGapModal';

const JobDetails = () => {
    const { id } = useParams();
    const navigate = useNavigate();
    const [job, setJob] = useState(null);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState('');
    const [skillAnalysis, setSkillAnalysis] = useState(null);
    const [analyzingJob, setAnalyzingJob] = useState(false);
    const [showSkillGapModal, setShowSkillGapModal] = useState(false);

    useEffect(() => {
        loadJobDetails();
    }, [id]);

    const loadJobDetails = async () => {
        try {
            setLoading(true);
            const response = await getJobById(id);
            if (response.success) {
                setJob(response.data);
            }
        } catch (err) {
            setError(err.message || 'Failed to load job details');
        } finally {
            setLoading(false);
        }
    };

    const handleAnalyzeMatch = async () => {
        setShowSkillGapModal(true);
        setAnalyzingJob(true);
        setSkillAnalysis(null);
        setError('');

        try {
            const response = await analyzeJobMatch(id);
            if (response.success) {
                setSkillAnalysis(response.data);
            } else {
                setError(response.message || 'Failed to analyze job match');
                setShowSkillGapModal(false);
            }
        } catch (err) {
            const errorMsg = err.response?.data?.message ||
                err.message ||
                'Failed to analyze job match. Please make sure you have uploaded your resume.';
            console.error('Job match analysis error:', err);
            setError(errorMsg);
            setShowSkillGapModal(false);
            window.scrollTo({ top: 0, behavior: 'smooth' });
        } finally {
            setAnalyzingJob(false);
        }
    };

    if (loading) {
        return <Loading fullScreen />;
    }

    if (error && !job) {
        return (
            <div className="max-w-4xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
                <div className="bg-red-50 border border-red-200 text-red-700 px-4 py-3 rounded-lg">
                    {error}
                </div>
            </div>
        );
    }

    return (
        <div className="max-w-4xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
            {/* Back Button */}
            <button
                onClick={() => navigate('/jobs')}
                className="flex items-center text-gray-600 hover:text-gray-900 mb-6"
            >
                <ArrowLeftIcon className="h-5 w-5 mr-2" />
                Back to Jobs
            </button>

            {/* Error Display */}
            {error && (
                <div className="bg-red-50 border border-red-200 text-red-700 px-4 py-3 rounded-lg mb-  6">
                    {error}
                </div>
            )}

            {/* Job Header */}
            <div className="bg-white rounded-lg shadow-md p-8 mb-6">
                <h1 className="text-3xl font-bold text-gray-900 mb-2">{job.title}</h1>
                <p className="text-xl text-gray-600 mb-6">{job.company}</p>

                <div className="grid grid-cols-1 md:grid-cols-3 gap-4 mb-6">
                    {job.location && (
                        <div className="flex items-center text-gray-600">
                            <MapPinIcon className="h-5 w-5 mr-2" />
                            {job.location}
                        </div>
                    )}
                    {job.salaryRange && (
                        <div className="flex items-center text-gray-600">
                            <CurrencyDollarIcon className="h-5 w-5 mr-2" />
                            {job.salaryRange}
                        </div>
                    )}
                    {job.jobType && (
                        <div className="flex items-center text-gray-600">
                            <BriefcaseIcon className="h-5 w-5 mr-2" />
                            {job.jobType.replace('_', ' ')}
                        </div>
                    )}
                </div>
            </div>

            {/* AI Skill Match Analysis Section */}
            <div className="bg-gradient-to-r from-purple-50 to-blue-50 rounded-lg shadow-md p-8 mb-6 border-2 border-purple-200">
                <h2 className="text-2xl font-bold text-gray-900 mb-3">🤖 AI-Powered Skill Match Analysis</h2>
                <p className="text-gray-700 mb-4">
                    Get instant AI-powered insights on how well your skills match this position.
                    Our system analyzes your resume and provides personalized recommendations.
                </p>
                <Button
                    onClick={handleAnalyzeMatch}
                    disabled={analyzingJob}
                    className="bg-purple-600 hover:bg-purple-700"
                >
                    {analyzingJob ? 'Analyzing Your Match...' : '🎯 Analyze My Skill Match'}
                </Button>
                <p className="text-sm text-gray-500 mt-2">
                    💡 Make sure you've uploaded your resume on the Profile page first
                </p>
            </div>

            {/* Job Description */}
            <div className="bg-white rounded-lg shadow-md p-8 mb-6">
                <h2 className="text-2xl font-bold text-gray-900 mb-4">Job Description</h2>
                <p className="text-gray-700 whitespace-pre-line">{job.description}</p>
            </div>

            {/* Required Skills */}
            {job.requiredSkills && (
                <div className="bg-white rounded-lg shadow-md p-8 mb-6">
                    <h2 className="text-2xl font-bold text-gray-900 mb-4">Required Skills</h2>
                    <div className="flex flex-wrap gap-2">
                        {job.requiredSkills.split(',').map((skill, index) => (
                            <span
                                key={index}
                                className="bg-primary-100 text-primary-800 px-4 py-2 rounded-full text-sm font-medium"
                            >
                                {skill.trim()}
                            </span>
                        ))}
                    </div>
                </div>
            )}

            {/* Experience Required */}
            {job.experienceRequired !== undefined && (
                <div className="bg-white rounded-lg shadow-md p-8 mb-6">
                    <h2 className="text-2xl font-bold text-gray-900 mb-4">Experience Required</h2>
                    <p className="text-gray-700">
                        {job.experienceRequired > 0
                            ? `${job.experienceRequired} years of professional experience`
                            : 'Entry level position - No prior experience required'}
                    </p>
                </div>
            )}

            {/* Apply Button */}
            <div className="bg-white rounded-lg shadow-md p-8">
                <Button className="w-full" size="lg">
                    Apply for this Position
                </Button>
                <p className="text-sm text-gray-500 text-center mt-3">
                    You will be redirected to the company's application page
                </p>
            </div>

            {/* Skill Gap Analysis Modal */}
            <SkillGapModal
                isOpen={showSkillGapModal}
                onClose={() => {
                    setShowSkillGapModal(false);
                    setSkillAnalysis(null);
                }}
                jobTitle={job?.title}
                analysis={skillAnalysis}
                loading={analyzingJob}
            />
        </div>
    );
};

export default JobDetails;
