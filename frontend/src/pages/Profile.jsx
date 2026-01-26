import { useState, useEffect } from 'react';
import apiClient from '../api/apiClient';
import Loader from '../components/Loader';
import { useAuth } from '../context/AuthContext';
import { useTheme } from '../context/ThemeContext';
import { User, LogOut, Edit2, Save, X, Phone, Mail, Calendar, Bell, Moon, Sun } from 'lucide-react';

import ArticleCard from '../components/ArticleCard';

const Profile = () => {
    const { user, logout } = useAuth();
    const { theme, toggleTheme } = useTheme();

    const [profile, setProfile] = useState({
        name: '',
        email: '',
        phoneNumber: '',
        dateOfBirth: '',
        preferredCategories: []
    });
    const [history, setHistory] = useState([]);
    const [isEditing, setIsEditing] = useState(false);
    const [loading, setLoading] = useState(true);
    const [saving, setSaving] = useState(false);

    // Mock Static Settings
    const [notifications, setNotifications] = useState(true);

    useEffect(() => {
        const fetchProfile = async () => {
            if (!user) return;
            try {
                // Fetch latest user data
                const response = await apiClient.get(`/users/${user.id}`);
                const data = response.data;
                setProfile({
                    name: data.name || user.username || '',
                    email: data.email || user.email || '',
                    phoneNumber: data.phoneNumber || '',
                    dateOfBirth: data.dateOfBirth || '',
                    preferredCategories: data.preferredCategories || []
                });

                // Fetch History
                const historyRes = await apiClient.get(`/users/${user.id}/reading-history/articles`);
                setHistory(historyRes.data);

            } catch (e) {
                console.error("Failed to load profile", e);
                // Fallback to auth context data if API fails
                setProfile({
                    name: user.username || '',
                    email: user.email || '',
                    phoneNumber: '',
                    dateOfBirth: '',
                    preferredCategories: []
                });
            } finally {
                setLoading(false);
            }
        };
        fetchProfile();
    }, [user]);

    const handleSave = async () => {
        setSaving(true);
        try {
            await apiClient.put(`/users/${user.id}`, {
                name: profile.name,
                phoneNumber: profile.phoneNumber,
                dateOfBirth: profile.dateOfBirth,
                preferredCategories: profile.preferredCategories
            });
            setIsEditing(false);
        } catch (e) {
            console.error("Failed to save profile", e);
            alert("Failed to save changes. Please try again.");
        } finally {
            setSaving(false);
        }
    };

    if (loading) return <Loader />;
    if (!user) return <div className="p-10 text-center text-gray-500">Please log in.</div>;

    const initial = (profile.name || profile.email || 'U').charAt(0).toUpperCase();

    return (
        <div className="max-w-2xl mx-auto px-4 py-8 pb-20">
            <h1 className="text-3xl font-bold text-gray-900 dark:text-white mb-8">General Profile</h1>

            {/* Profile Card */}
            <div className="bg-white dark:bg-slate-900 border border-gray-200 dark:border-slate-800 rounded-2xl overflow-hidden shadow-xl">

                {/* Header / Avatar */}
                <div className="p-8 flex flex-col items-center border-b border-gray-200 dark:border-slate-800 bg-gray-50 dark:bg-slate-900/50">
                    <div className="w-24 h-24 bg-blue-600 rounded-full flex items-center justify-center text-4xl font-bold text-white shadow-lg mb-4">
                        {initial}
                    </div>
                    <h2 className="text-2xl font-bold text-gray-900 dark:text-white">{profile.name || 'User'}</h2>
                    <p className="text-gray-500 dark:text-slate-400">{profile.email}</p>
                </div>

                {/* Details Section */}
                <div className="p-8 space-y-6">
                    <div className="flex items-center justify-between mb-2">
                        <h3 className="text-lg font-semibold text-gray-900 dark:text-white">Personal Information</h3>
                        {!isEditing ? (
                            <button
                                onClick={() => setIsEditing(true)}
                                className="flex items-center text-sm text-blue-600 dark:text-blue-400 hover:text-blue-500 dark:hover:text-blue-300 transition"
                            >
                                <Edit2 size={16} className="mr-1" /> Edit
                            </button>
                        ) : (
                            <div className="flex items-center gap-2">
                                <button
                                    onClick={() => setIsEditing(false)}
                                    className="p-2 text-gray-500 dark:text-slate-400 hover:text-gray-700 dark:hover:text-white transition"
                                >
                                    <X size={20} />
                                </button>
                                <button
                                    onClick={handleSave}
                                    disabled={saving}
                                    className="flex items-center px-4 py-1.5 bg-blue-600 text-white rounded-lg text-sm font-medium hover:bg-blue-500 transition"
                                >
                                    <Save size={16} className="mr-1" /> {saving ? 'Saving...' : 'Save'}
                                </button>
                            </div>
                        )}
                    </div>

                    <div className="space-y-4">
                        {/* Name */}
                        <div>
                            <label className="block text-xs font-semibold text-gray-500 dark:text-slate-500 uppercase tracking-wider mb-1">Full Name</label>
                            {isEditing ? (
                                <input
                                    type="text"
                                    value={profile.name}
                                    onChange={e => setProfile({ ...profile, name: e.target.value })}
                                    className="w-full bg-gray-50 dark:bg-slate-800 border border-gray-300 dark:border-slate-700 text-gray-900 dark:text-white px-3 py-2 rounded-lg focus:outline-none focus:border-blue-500"
                                />
                            ) : (
                                <div className="text-gray-700 dark:text-slate-200 font-medium flex items-center">
                                    <User size={18} className="mr-3 text-gray-400 dark:text-slate-500" />
                                    {profile.name || 'Not set'}
                                </div>
                            )}
                        </div>

                        {/* Email (Read Only) */}
                        <div>
                            <label className="block text-xs font-semibold text-gray-500 dark:text-slate-500 uppercase tracking-wider mb-1">Email Address</label>
                            <div className="text-gray-700 dark:text-slate-200 font-medium flex items-center opacity-75">
                                <Mail size={18} className="mr-3 text-gray-400 dark:text-slate-500" />
                                {profile.email}
                            </div>
                        </div>

                        {/* Phone */}
                        <div>
                            <label className="block text-xs font-semibold text-gray-500 dark:text-slate-500 uppercase tracking-wider mb-1">Phone Number</label>
                            {isEditing ? (
                                <input
                                    type="tel"
                                    value={profile.phoneNumber}
                                    onChange={e => setProfile({ ...profile, phoneNumber: e.target.value })}
                                    placeholder="+1 (555) 000-0000"
                                    className="w-full bg-gray-50 dark:bg-slate-800 border border-gray-300 dark:border-slate-700 text-gray-900 dark:text-white px-3 py-2 rounded-lg focus:outline-none focus:border-blue-500"
                                />
                            ) : (
                                <div className="text-gray-700 dark:text-slate-200 font-medium flex items-center">
                                    <Phone size={18} className="mr-3 text-gray-400 dark:text-slate-500" />
                                    {profile.phoneNumber || 'Not set'}
                                </div>
                            )}
                        </div>

                        {/* DOB */}
                        <div>
                            <label className="block text-xs font-semibold text-gray-500 dark:text-slate-500 uppercase tracking-wider mb-1">Date of Birth</label>
                            {isEditing ? (
                                <input
                                    type="date"
                                    value={profile.dateOfBirth}
                                    onChange={e => setProfile({ ...profile, dateOfBirth: e.target.value })}
                                    className="w-full bg-gray-50 dark:bg-slate-800 border border-gray-300 dark:border-slate-700 text-gray-900 dark:text-white px-3 py-2 rounded-lg focus:outline-none focus:border-blue-500"
                                />
                            ) : (
                                <div className="text-gray-700 dark:text-slate-200 font-medium flex items-center">
                                    <Calendar size={18} className="mr-3 text-gray-400 dark:text-slate-500" />
                                    {profile.dateOfBirth ? new Date(profile.dateOfBirth).toLocaleDateString() : 'Not set'}
                                </div>
                            )}
                        </div>
                    </div>

                    {/* Interests / Categories */}
                    <div>
                        <label className="block text-xs font-semibold text-gray-500 dark:text-slate-500 uppercase tracking-wider mb-2">Your Interests</label>
                        {isEditing ? (
                            <div className="flex flex-wrap gap-2">
                                {['Technology', 'Business', 'Politics', 'Science', 'Health', 'Sports', 'Entertainment', 'Lifestyle'].map(cat => (
                                    <button
                                        key={cat}
                                        onClick={() => {
                                            const current = profile.preferredCategories || [];
                                            const newCats = current.includes(cat)
                                                ? current.filter(c => c !== cat)
                                                : [...current, cat];
                                            setProfile({ ...profile, preferredCategories: newCats });
                                        }}
                                        className={`px-3 py-1.5 rounded-full text-xs font-semibold border transition ${(profile.preferredCategories || []).includes(cat)
                                                ? 'bg-blue-100 dark:bg-blue-900 border-blue-200 dark:border-blue-700 text-blue-700 dark:text-blue-300'
                                                : 'bg-gray-50 dark:bg-slate-800 border-gray-200 dark:border-slate-700 text-gray-600 dark:text-slate-400 hover:bg-gray-100 dark:hover:bg-slate-700'
                                            }`}
                                    >
                                        {cat} {(profile.preferredCategories || []).includes(cat) && '✓'}
                                    </button>
                                ))}
                            </div>
                        ) : (
                            <div className="flex flex-wrap gap-2">
                                {(profile.preferredCategories && profile.preferredCategories.length > 0) ? (
                                    profile.preferredCategories.map(cat => (
                                        <span key={cat} className="px-3 py-1 bg-slate-100 dark:bg-slate-800 text-slate-700 dark:text-slate-300 rounded-full text-xs border border-slate-200 dark:border-slate-700">
                                            {cat}
                                        </span>
                                    ))
                                ) : (
                                    <span className="text-gray-400 dark:text-slate-600 text-sm">No specific interests set.</span>
                                )}
                            </div>
                        )}
                    </div>
                </div>

                {/* Settings Section */}
                <div className="p-8 border-t border-gray-200 dark:border-slate-800 space-y-6">
                    <h3 className="text-lg font-semibold text-gray-900 dark:text-white">App Settings</h3>

                    <div className="flex items-center justify-between">
                        <div className="flex items-center">
                            <div className="p-2 bg-gray-100 dark:bg-slate-800 rounded-lg mr-3">
                                {theme === 'dark' ? <Moon size={20} className="text-blue-500" /> : <Sun size={20} className="text-orange-500" />}
                            </div>
                            <div>
                                <div className="text-gray-900 dark:text-white font-medium">Display Preference</div>
                                <div className="text-xs text-gray-500 dark:text-slate-500">Theme</div>
                            </div>
                        </div>
                        <button
                            onClick={toggleTheme}
                            className="text-sm font-medium text-gray-600 dark:text-slate-400 bg-gray-100 dark:bg-slate-800 px-3 py-1 rounded-full hover:bg-gray-200 dark:hover:bg-slate-700 transition"
                        >
                            {theme === 'dark' ? 'Dark Mode' : 'Light Mode'}
                        </button>
                    </div>

                    <div className="flex items-center justify-between">
                        <div className="flex items-center">
                            <div className="p-2 bg-gray-100 dark:bg-slate-800 rounded-lg mr-3">
                                <Bell size={20} className="text-blue-600 dark:text-blue-400" />
                            </div>
                            <div>
                                <div className="text-gray-900 dark:text-white font-medium">Notifications</div>
                                <div className="text-xs text-gray-500 dark:text-slate-500">Receive alerts</div>
                            </div>
                        </div>
                        {/* Toggle Switch */}
                        <button
                            onClick={() => setNotifications(!notifications)}
                            className={`w - 12 h - 6 rounded - full transition - colors relative ${notifications ? 'bg-blue-600' : 'bg-gray-300 dark:bg-slate-700'} `}
                        >
                            <div className={`absolute top - 1 w - 4 h - 4 rounded - full bg - white transition - transform ${notifications ? 'left-7' : 'left-1'} `} />
                        </button>
                    </div>
                </div>

                {/* Logout */}
                <div className="p-4 bg-red-50 dark:bg-red-500/5 border-t border-gray-200 dark:border-slate-800">
                    <button
                        onClick={logout}
                        className="w-full py-3 flex items-center justify-center text-red-600 dark:text-red-500 font-medium hover:bg-red-100 dark:hover:bg-red-500/10 rounded-xl transition"
                    >
                        <LogOut size={20} className="mr-2" /> Log Out
                    </button>
                </div>
            </div>

            {/* Reading History Section */}
            <div className="mt-12">
                <h2 className="text-2xl font-bold text-gray-900 dark:text-white mb-6">Recently Read</h2>
                {history.length > 0 ? (
                    <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
                        {history.map((article) => (
                            <div key={article.id} className="h-64">
                                <ArticleCard article={article} />
                            </div>
                        ))}
                    </div>
                ) : (
                    <div className="text-center py-10 bg-gray-50 dark:bg-slate-900/50 rounded-xl border border-dashed border-gray-300 dark:border-slate-700">
                        <p className="text-gray-500 dark:text-slate-500">You haven't read any articles yet.</p>
                    </div>
                )}
            </div>
        </div>
    );
};

export default Profile;
