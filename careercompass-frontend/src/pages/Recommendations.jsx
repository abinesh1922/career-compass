import { useState, useEffect } from 'react';
import { useAuth } from '../context/AuthContext';
import { getAllJobs } from '../api/jobs';
import { Link } from 'react-router-dom';
import Loading from '../components/shared/Loading';
import { SparklesIcon, BriefcaseIcon, MapPinIcon, CurrencyDollarIcon } from '@heroicons/react/24/outline';

const Recommendations = () => {
    const { user } = useAuth();
    const [recommendations, setRecommendations] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState('');

    useEffect(() => {
        fetchRecommendations();
    }, [user]);

    const calculateMatch = (job) => {
        if (!user?.extractedSkills) return 0;

        try {
            let allSkills = [];

            // Handle different formats of extractedSkills
            if (typeof user.extractedSkills === 'string') {
                try {
                    // Try parsing as JSON first
                    allSkills = JSON.parse(user.extractedSkills);
                } catch {
                    // If JSON parse fails, treat as comma-separated string
                    allSkills = user.extractedSkills.split(',');
                }
            } else if (Array.isArray(user.extractedSkills)) {
                allSkills = user.extractedSkills;
            }

            allSkills = allSkills.map(s => s.toLowerCase().trim());

            // Filter out category headers
            const categoryWords = ['databases', 'web technologies', 'programming languages', 'other', 'frameworks', 'tools'];
            const userSkills = allSkills.filter(skill => !categoryWords.includes(skill));

            const jobSkills = job.requiredSkills.split(',').map(s => s.trim().toLowerCase());

            const matchingSkills = userSkills.filter(skill =>
                jobSkills.some(jobSkill => jobSkill.includes(skill) || skill.includes(jobSkill))
            );

            const percentage = Math.round((matchingSkills.length / jobSkills.length) * 100);

            return percentage;
        } catch (e) {
            console.error('Match calculation error:', e);
            return 0;
        }
    };

    const fetchRecommendations = async () => {
        try {
            setLoading(true);
            setError('');

            // Check if user has uploaded resume and extracted skills
            if (!user?.extractedSkills) {
                setError('Please upload your resume on the Profile page to get AI recommendations');
                setLoading(false);
                return;
            }

            const response = await getAllJobs();
            if (response.success) {
                // Calculate match scores
                const jobsWithScores = response.data.map(job => ({
                    ...job,
                    matchScore: calculateMatch(job)
                }));

                // Filter jobs with at least 10% match (1+ matching skills) and sort by score
                const filtered = jobsWithScores
                    .filter(job => job.matchScore >= 10)
                    .sort((a, b) => b.matchScore - a.matchScore);

                setRecommendations(filtered);
            }
        } catch (err) {
            setError(err.message || 'Failed to load recommendations');
        } finally {
            setLoading(false);
        }
    };

    const getMatchColor = (score) => {
        if (score >= 75) return 'bg-green-100 text-green-800 border-green-300';
        if (score >= 50) return 'bg-yellow-100 text-yellow-800 border-yellow-300';
        return 'bg-orange-100 text-orange-800 border-orange-300';
    };

    return (
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
            <div className="mb-8">
                <div className="flex items-center gap-2 mb-2">
                    <SparklesIcon className="h-8 w-8 text-purple-600" />
                    <h1 className="text-3xl font-bold text-gray-900">AI-Powered Job Recommendations</h1>
                </div>
                <p className="text-gray-600">Jobs matched to your resume skills using AI analysis</p>
            </div>

            {error && (
                <div className="bg-yellow-50 border border-yellow-200 text-yellow-800 px-4 py-3 rounded-lg mb-6">
                    <p className="font-medium">{error}</p>
                    {!user?.extractedSkills && (
                        <Link to="/profile" className="text-yellow-900 underline font-medium mt-2 inline-block">
                            Go to Profile →
                        </Link>
                    )}
                </div>
            )}

            {loading ? (
                <Loading />
            ) : recommendations.length === 0 ? (
                <div className="text-center py-12 bg-white rounded-lg shadow-md">
                    <SparklesIcon className="h-16 w-16 text-gray-400 mx-auto mb-4" />
                    <p className="text-gray-600 text-lg mb-2">No matching jobs found</p>
                    <p className="text-gray-500 text-sm">
                        Try uploading your resume or updating your skills to get better recommendations
                    </p>
                </div>
            ) : (
                <>
                    <div className="mb-4 text-sm text-gray-600">
                        Found <span className="font-semibold text-gray-900">{recommendations.length}</span> jobs matching your skills
                    </div>
                    <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
                        {recommendations.map((job) => (
                            <div key={job.id} className="bg-white rounded-lg shadow-md p-6 hover:shadow-lg transition-shadow relative">
                                {/* Match Score Badge */}
                                <div className={`absolute top-4 right-4 px-3 py-1 rounded-full border-2 font-bold text-sm ${getMatchColor(job.matchScore)}`}>
                                    {job.matchScore}% Match
                                </div>

                                <div className="mb-4 pr-20">
                                    <h3 className="text-lg font-semibold text-gray-900 mb-1">{job.title}</h3>
                                    <p className="text-gray-600">{job.company}</p>
                                </div>

                                <div className="space-y-2 mb-4 text-sm">
                                    {job.location && (
                                        <div className="flex items-center text-gray-600">
                                            <MapPinIcon className="h-4 w-4 mr-2" />
                                            {job.location}
                                        </div>
                                    )}
                                    {job.salaryRange && (
                                        <div className="flex items-center text-gray-600">
                                            <CurrencyDollarIcon className="h-4 w-4 mr-2" />
                                            {job.salaryRange}
                                        </div>
                                    )}
                                    {job.jobType && (
                                        <div className="flex items-center text-gray-600">
                                            <BriefcaseIcon className="h-4 w-4 mr-2" />
                                            {job.jobType.replace('_', ' ')}
                                        </div>
                                    )}
                                </div>

                                <Link
                                    to={`/jobs/${job.id}`}
                                    className="block w-full text-center bg-primary-600 text-white px-4 py-2 rounded-lg hover:bg-primary-700 transition-colors"
                                >
                                    View Details
                                </Link>
                            </div>
                        ))}
                    </div>
                </>
            )}
        </div>
    );
};

export default Recommendations;
