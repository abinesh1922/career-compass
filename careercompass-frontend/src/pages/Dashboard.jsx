import { Link } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { BriefcaseIcon, SparklesIcon, UserIcon } from '@heroicons/react/24/outline';

const Dashboard = () => {
    const { user } = useAuth();

    const quickLinks = [
        {
            name: 'Browse Jobs',
            description: 'Explore available job opportunities',
            href: '/jobs',
            icon: BriefcaseIcon,
            color: 'bg-blue-500',
        },
        {
            name: 'AI Recommendations',
            description: 'Get personalized job matches',
            href: '/recommendations',
            icon: SparklesIcon,
            color: 'bg-purple-500',
        },
        {
            name: 'My Profile',
            description: 'Update your skills and experience',
            href: '/profile',
            icon: UserIcon,
            color: 'bg-green-500',
        },
    ];

    return (
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
            {/* Welcome Section */}
            <div className="mb-8">
                <h1 className="text-3xl font-bold text-gray-900">
                    Welcome back, {user?.name || 'User'}!
                </h1>
                <p className="mt-2 text-gray-600">Here's your career dashboard</p>
            </div>

            {/*Quick Links Grid */}
            <div className="grid grid-cols-1 md:grid-cols-3 gap-6 mb-8">
                {quickLinks.map((link) => (
                    <Link
                        key={link.name}
                        to={link.href}
                        className="block p-6 bg-white rounded-lg shadow-md hover:shadow-lg transition-shadow"
                    >
                        <div className={`${link.color} w-12 h-12 rounded-lg flex items-center justify-center mb-4`}>
                            <link.icon className="h-6 w-6 text-white" />
                        </div>
                        <h3 className="text-lg font-semibold text-gray-900">{link.name}</h3>
                        <p className="mt-2 text-sm text-gray-600">{link.description}</p>
                    </Link>
                ))}
            </div>

            {/* Stats Section */}
            <div className="bg-white rounded-lg shadow-md p-6">
                <h2 className="text-xl font-semibold text-gray-900 mb-4">Your Profile</h2>
                <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                    <div>
                        <p className="text-sm text-gray-600">Skills</p>
                        <p className="text-lg font-medium text-gray-900">{user?.skills || 'Not set'}</p>
                    </div>
                    <div>
                        <p className="text-sm text-gray-600">Experience</p>
                        <p className="text-lg font-medium text-gray-900">
                            {user?.experience || 0} {user?.experience === 1 ? 'year' : 'years'}
                        </p>
                    </div>
                </div>
            </div>
        </div>
    );
};

export default Dashboard;
