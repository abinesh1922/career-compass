import { MapPinIcon, CurrencyDollarIcon, BriefcaseIcon } from '@heroicons/react/24/outline';
import { Link } from 'react-router-dom';

const JobCard = ({ job }) => {
    return (
        <div className="bg-white rounded-lg shadow-md p-6 hover:shadow-lg transition-shadow">
            <div className="flex justify-between items-start mb-4">
                <div className="flex-1">
                    <h3 className="text-xl font-semibold text-gray-900">{job.title}</h3>
                    <p className="text-gray-600 mt-1">{job.company}</p>
                </div>
            </div>

            <p className="text-gray-700 mb-4 line-clamp-2">{job.description}</p>

            <div className="space-y-2 mb-4">
                {job.location && (
                    <div className="flex items-center text-gray-600 text-sm">
                        <MapPinIcon className="h-5 w-5 mr-2" />
                        {job.location}
                    </div>
                )}
                {job.salaryRange && (
                    <div className="flex items-center text-gray-600 text-sm">
                        <CurrencyDollarIcon className="h-5 w-5 mr-2" />
                        {job.salaryRange}
                    </div>
                )}
                {job.jobType && (
                    <div className="flex items-center text-gray-600 text-sm">
                        <BriefcaseIcon className="h-5 w-5 mr-2" />
                        {job.jobType.replace('_', ' ')}
                    </div>
                )}
            </div>

            <div className="flex flex-wrap gap-2 mb-4">
                {job.requiredSkills && job.requiredSkills.split(',').slice(0, 4).map((skill, index) => (
                    <span key={index} className="bg-primary-100 text-primary-800 px-3 py-1 rounded-full text-xs">
                        {skill.trim()}
                    </span>
                ))}
            </div>

            <Link
                to={`/jobs/${job.id}`}
                className="block w-full text-center bg-primary-600 text-white px-4 py-2 rounded-lg hover:bg-primary-700 transition-colors"
            >
                View Details
            </Link>
        </div>
    );
};

export default JobCard;
