import { Link } from 'react-router-dom';
import { SparklesIcon, BriefcaseIcon, ChartBarIcon } from '@heroicons/react/24/outline';

const Home = () => {
    const features = [
        {
            name: 'AI-Powered Matching',
            description: 'Get personalized job recommendations based on your skills and experience',
            icon: SparklesIcon,
        },
        {
            name: 'Extensive Job Listings',
            description: 'Browse through thousands of job opportunities across various industries',
            icon: BriefcaseIcon,
        },
        {
            name: 'Career Analytics',
            description: 'Track your progress and get insights into your career growth',
            icon: ChartBarIcon,
        },
    ];

    return (
        <div>
            {/* Hero Section */}
            <div className="bg-gradient-to-r from-primary-600 to-primary-800 text-white">
                <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-24">
                    <div className="text-center">
                        <h1 className="text-5xl font-bold mb-6">Find Your Dream Career</h1>
                        <p className="text-xl mb-8 text-primary-100">
                            AI-powered job recommendations tailored to your skills and experience
                        </p>
                        <div className="flex gap-4 justify-center">
                            <Link
                                to="/register"
                                className="bg-white text-primary-600 px-8 py-3 rounded-lg font-semibold hover:bg-primary-50 transition-colors"
                            >
                                Get Started
                            </Link>
                            <Link
                                to="/login"
                                className="bg-primary-700 text-white px-8 py-3 rounded-lg font-semibold hover:bg-primary-600 border-2 border-white transition-colors"
                            >
                                Sign In
                            </Link>
                        </div>
                    </div>
                </div>
            </div>

            {/* Features Section */}
            <div className="py-24 bg-gray-50">
                <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
                    <div className="text-center mb-16">
                        <h2 className="text-3xl font-bold text-gray-900 mb-4">Why Choose CareerCompass?</h2>
                        <p className="text-lg text-gray-600">
                            We use advanced AI to match you with the perfect job opportunities
                        </p>
                    </div>

                    <div className="grid grid-cols-1 md:grid-cols-3 gap-12">
                        {features.map((feature) => (
                            <div key={feature.name} className="text-center">
                                <div className="bg-primary-100 w-16 h-16 rounded-full flex items-center justify-center mx-auto mb-4">
                                    <feature.icon className="h-8 w-8 text-primary-600" />
                                </div>
                                <h3 className="text-xl font-semibold text-gray-900 mb-2">{feature.name}</h3>
                                <p className="text-gray-600">{feature.description}</p>
                            </div>
                        ))}
                    </div>
                </div>
            </div>

            {/* CTA Section */}
            <div className="bg-white py-16">
                <div className="max-w-4xl mx-auto text-center px-4 sm:px-6 lg:px-8">
                    <h2 className="text-3xl font-bold text-gray-900 mb-4">Ready to Start Your Journey?</h2>
                    <p className="text-lg text-gray-600 mb-8">
                        Join thousands of professionals who have found their dream jobs with CareerCompass
                    </p>
                    <Link
                        to="/register"
                        className="inline-block bg-primary-600 text-white px-8 py-3 rounded-lg font-semibold hover:bg-primary-700 transition-colors"
                    >
                        Create Free Account
                    </Link>
                </div>
            </div>
        </div>
    );
};

export default Home;
