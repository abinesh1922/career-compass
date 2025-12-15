import { downloadResume, deleteResume } from '../api/users';
import ResumeUpload from '../components/profile/ResumeUpload';
import SkillsDisplay from '../components/profile/SkillsDisplay';
import { useState, useEffect } from 'react';
import { getProfile, updateProfile } from '../api/users';
import { useAuth } from '../context/AuthContext';
import Input from '../components/shared/Input';
import Button from '../components/shared/Button';
import Loading from '../components/shared/Loading';

const Profile = () => {
    const { user, updateUser } = useAuth();
    const [formData, setFormData] = useState({
        name: '',
        skills: '',
        experience: 0,
    });
    const [profileData, setProfileData] = useState(null);
    const [loading, setLoading] = useState(true);
    const [saving, setSaving] = useState(false);
    const [message, setMessage] = useState({ type: '', text: '' });

    useEffect(() => {
        loadProfile();
    }, []);

    const loadProfile = async () => {
        try {
            const response = await getProfile();
            if (response.success) {
                const userData = response.data;
                setProfileData(userData);
                setFormData({
                    name: userData.name || '',
                    skills: userData.skills || '',
                    experience: userData.experience || 0,
                });
            }
        } catch (err) {
            setMessage({ type: 'error', text: err.message || 'Failed to load profile' });
        } finally {
            setLoading(false);
        }
    };

    const handleChange = (e) => {
        const value = e.target.type === 'number' ? parseInt(e.target.value) : e.target.value;
        setFormData({ ...formData, [e.target.name]: value });
    };

    const handleSubmit = async (e) => {
        e.preventDefault();
        setSaving(true);
        setMessage({ type: '', text: '' });

        try {
            const response = await updateProfile(formData);
            if (response.success) {
                setMessage({ type: 'success', text: 'Profile updated successfully!' });
            }
        } catch (err) {
            setMessage({ type: 'error', text: err.message || 'Failed to update profile' });
        } finally {
            setSaving(false);
        }
    };

    if (loading) {
        return <Loading fullScreen />;
    }

    return (
        <div className="max-w-3xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
            <div className="bg-white rounded-lg shadow-md p-8">
                <h1 className="text-3xl font-bold text-gray-900 mb-6">My Profile</h1>

                {message.text && (
                    <div
                        className={`px-4 py-3 rounded-lg mb-6 ${message.type === 'success'
                            ? 'bg-green-50 border border-green-200 text-green-700'
                            : 'bg-red-50 border border-red-200 text-red-700'
                            }`}
                    >
                        {message.text}
                    </div>
                )}

                <form onSubmit={handleSubmit} className="space-y-6">
                    <Input
                        label="Full Name"
                        type="text"
                        name="name"
                        value={formData.name}
                        onChange={handleChange}
                        required
                    />

                    <div>
                        <label className="block text-sm font-medium text-gray-700 mb-1">Skills</label>
                        <textarea
                            name="skills"
                            value={formData.skills}
                            onChange={handleChange}
                            rows="3"
                            className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-primary-500"
                            placeholder="e.g. Java, Spring Boot, React, Python"
                        />
                        <p className="text-sm text-gray-500 mt-1">Enter skills separated by commas</p>
                    </div>

                    <Input
                        label="Years of Experience"
                        type="number"
                        name="experience"
                        value={formData.experience}
                        onChange={handleChange}
                        required
                    />

                    <div className="flex gap-4">
                        <Button type="submit" disabled={saving}>
                            {saving ? 'Saving...' : 'Save Changes'}
                        </Button>
                        <Button type="button" variant="secondary" onClick={loadProfile}>
                            Reset
                        </Button>
                    </div>
                </form>

                <div className="bg-white shadow-md rounded-lg p-6 mt-6">
                    <h2 className="text-xl font-semibold text-gray-900 mb-4">
                        Resume
                    </h2>

                    {user?.resumePath ? (
                        <div className="space-y-4">
                            <div className="bg-green-50 border border-green-200 rounded-lg p-4">
                                <div className="flex items-center justify-between">
                                    <div>
                                        <p className="text-sm font-medium text-green-800">
                                            Resume uploaded
                                        </p>
                                        <p className="text-xs text-green-600 mt-1">
                                            Your resume is being used for job matching
                                        </p>
                                    </div>
                                    <svg
                                        className="h-6 w-6 text-green-600"
                                        fill="none"
                                        viewBox="0 0 24 24"
                                        stroke="currentColor"
                                    >
                                        <path
                                            strokeLinecap="round"
                                            strokeLinejoin="round"
                                            strokeWidth={2}
                                            d="M5 13l4 4L19 7"
                                        />
                                    </svg>
                                </div>
                            </div>

                            <div className="flex gap-2">
                                <button
                                    onClick={async () => {
                                        try {
                                            await downloadResume();
                                        } catch (err) {
                                            alert('Failed to download resume');
                                        }
                                    }}
                                    className="flex-1 px-4 py-2 bg-primary-600 text-white rounded-lg hover:bg-primary-700"
                                >
                                    Download Resume
                                </button>

                                <button
                                    onClick={async () => {
                                        if (
                                            confirm(
                                                'Are you sure you want to delete your resume?'
                                            )
                                        ) {
                                            try {
                                                await deleteResume();
                                                // Update user context to remove resume path
                                                updateUser({ resumePath: null });
                                                // Reload profile data
                                                await loadProfile();
                                            } catch (err) {
                                                alert('Failed to delete resume');
                                            }
                                        }
                                    }}
                                    className="px-4 py-2 bg-red-600 text-white rounded-lg hover:bg-red-700"
                                >
                                    Delete
                                </button>
                            </div>
                        </div>
                    ) : (
                        <div className="space-y-4">
                            <p className="text-sm text-gray-600">
                                Upload your resume to get personalized job
                                recommendations and match scores.
                            </p>
                            <ResumeUpload
                                onUploadSuccess={async (resumePath) => {
                                    // Update user context with new resume path
                                    updateUser({ resumePath });
                                    // Reload profile data to get latest info
                                    await loadProfile();
                                }}
                            />
                        </div>
                    )}

                    {/* AI-Extracted Skills Section */}
                    {user?.resumePath && profileData?.extractedSkills && (
                        <div className="mt-6">
                            <h3 className="text-lg font-semibold text-gray-900 mb-3">
                                AI-Extracted Skills from Resume
                            </h3>
                            <SkillsDisplay
                                extractedSkills={profileData.extractedSkills}
                                categorizedSkills={profileData.categorizedSkills}
                            />
                        </div>
                    )}
                </div>

                <div className="mt-8 pt-8 border-t">
                    <h2 className="text-lg font-semibold text-gray-900 mb-2">Account Information</h2>
                    <p className="text-sm text-gray-600">
                        <strong>Email:</strong> {user?.email}
                    </p>
                    <p className="text-sm text-gray-600 mt-1">
                        <strong>Role:</strong> {user?.role}
                    </p>
                </div>
            </div>
        </div>
    );
};

export default Profile;
