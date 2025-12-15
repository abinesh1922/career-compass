import { useState, useEffect } from 'react';
import { getAllJobs, searchJobs } from '../api/jobs';
import JobCard from '../components/jobs/JobCard';
import Loading from '../components/shared/Loading';
import { MagnifyingGlassIcon } from '@heroicons/react/24/outline';

const Jobs = () => {
    const [jobs, setJobs] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState('');
    const [searchKeyword, setSearchKeyword] = useState('');

    const fetchJobs = async () => {
        try {
            setLoading(true);
            const response = await getAllJobs(false); // Don't include match scores on listing
            if (response.success) {
                setJobs(response.data || []);
            }
        } catch (err) {
            setError(err.message || 'Failed to load jobs');
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        fetchJobs();
    }, []);

    const handleSearch = async (e) => {
        e.preventDefault();
        if (!searchKeyword.trim()) {
            fetchJobs();
            return;
        }

        try {
            setLoading(true);
            const response = await searchJobs(searchKeyword);
            if (response.success) {
                setJobs(response.data);
            }
        } catch (err) {
            setError(err.message || 'Search failed');
        } finally {
            setLoading(false);
        }
    };

    return (
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
            <h1 className="text-3xl font-bold text-gray-900 mb-6">Browse Jobs</h1>

            {/* Search Bar */}
            <form onSubmit={handleSearch} className="mb-8">
                <div className="flex gap-2">
                    <div className="flex-1 relative">
                        <MagnifyingGlassIcon className="absolute left-3 top-1/2 transform -translate-y-1/2 h-5 w-5 text-gray-400" />
                        <input
                            type="text"
                            value={searchKeyword}
                            onChange={(e) => setSearchKeyword(e.target.value)}
                            placeholder="Search jobs by keyword..."
                            className="w-full pl-10 pr-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-primary-500"
                        />
                    </div>
                    <button
                        type="submit"
                        className="bg-primary-600 text-white px-6 py-2 rounded-lg hover:bg-primary-700"
                    >
                        Search
                    </button>
                </div>
            </form>

            {error && (
                <div className="bg-red-50 border border-red-200 text-red-700 px-4 py-3 rounded-lg mb-6">
                    {error}
                </div>
            )}

            {loading ? (
                <Loading />
            ) : jobs.length === 0 ? (
                <div className="text-center py-12">
                    <p className="text-gray-600 text-lg">No jobs found</p>
                </div>
            ) : (
                <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
                    {jobs.map((job) => (
                        <JobCard key={job.id} job={job} />
                    ))}
                </div>
            )}
        </div>
    );
};

export default Jobs;
